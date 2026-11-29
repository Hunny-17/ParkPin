package com.tranquochuy.parkpin.ui;

import android.os.Handler;
import android.os.Looper;
import androidx.annotation.Nullable;
import com.tranquochuy.parkpin.data.ActiveParking;
import com.tranquochuy.parkpin.data.ParkingDuration;
import com.tranquochuy.parkpin.data.ParkingRepository;
import java.util.function.Consumer;
import java.util.function.LongSupplier;

/** Main-thread coordinator. The current session is always read from the repository. */
final class ParkingLifecycleController {
    enum Phase { LOADING, NO_ACTIVE_SESSION, ACTIVE_SESSION, LEGACY_SESSION,
        ENDING_SESSION, SWITCHING_SESSION, ERROR }

    static final class State {
        final Phase phase;
        @Nullable final ActiveParking active;
        @Nullable final Long duration;
        @Nullable final String message;

        State(Phase phase, ActiveParking active, Long duration, String message) {
            this.phase = phase;
            this.active = active;
            this.duration = duration;
            this.message = message;
        }
    }

    interface Store {
        void load(ParkingRepository.Callback<ActiveParking> callback);
        void end(long expectedId, ParkingRepository.Callback<Boolean> callback);
    }

    interface Ticker {
        void schedule(Runnable tick);
        void cancel(Runnable tick);
    }

    interface SwitchListener {
        void confirm(ActiveParking previous);
        void write();
        void cancelled();
        void failed(String message);
    }

    private final Store store;
    private final LongSupplier now;
    private final Ticker ticker;
    private final Runnable tick = this::publish;
    private Consumer<State> observer;
    private Phase phase = Phase.LOADING;
    private ActiveParking snapshot;
    private String message;
    private boolean ending;
    private boolean disposed;
    private int readGeneration;
    private SwitchListener switchListener;
    private Long expectedSwitchId;
    private boolean checkingSwitch;
    private boolean writingSwitch;

    static ParkingLifecycleController create(ParkingRepository repository) {
        Handler handler = new Handler(Looper.getMainLooper());
        return new ParkingLifecycleController(new Store() {
            @Override public void load(ParkingRepository.Callback<ActiveParking> callback) {
                repository.getActiveParking(callback);
            }
            @Override public void end(long id, ParkingRepository.Callback<Boolean> callback) {
                repository.endSession(id, callback);
            }
        }, System::currentTimeMillis, new Ticker() {
            @Override public void schedule(Runnable action) { handler.postDelayed(action, 1_000); }
            @Override public void cancel(Runnable action) { handler.removeCallbacks(action); }
        });
    }

    ParkingLifecycleController(Store store, LongSupplier now, Ticker ticker) {
        this.store = store;
        this.now = now;
        this.ticker = ticker;
    }

    void start(Consumer<State> observer) {
        if (disposed) return;
        this.observer = observer;
        if (ending) publish();
        else refresh(message, phase == Phase.ERROR);
    }

    void stop() {
        observer = null;
        readGeneration++;
        ticker.cancel(tick);
    }

    void dispose() {
        stop();
        disposed = true;
        clearSwitch();
    }

    private void refresh(String feedback, boolean error) {
        if (disposed || observer == null) return;
        int generation = ++readGeneration;
        phase = Phase.LOADING;
        publish();
        store.load(new ParkingRepository.Callback<ActiveParking>() {
            @Override public void onResult(ActiveParking active) {
                if (generation != readGeneration) return;
                snapshot = active;
                message = feedback;
                if (error) phase = Phase.ERROR;
                else if (active == null) phase = Phase.NO_ACTIVE_SESSION;
                else phase = active.session.startedAt == null ? Phase.LEGACY_SESSION : Phase.ACTIVE_SESSION;
                publish();
            }
            @Override public void onError(Exception cause) {
                if (generation != readGeneration) return;
                phase = Phase.ERROR;
                message = "Không tải được phiên đỗ. Hãy thử lại.";
                publish();
            }
        });
    }

    void retryRead() {
        if (!ending && !switchInProgress()) refresh(null, false);
    }

    void end(long expectedId) {
        if (disposed || ending || phase == Phase.LOADING || snapshot == null
                || snapshot.session.id != expectedId) return;
        readGeneration++;
        ending = true;
        phase = Phase.ENDING_SESSION;
        message = null;
        publish();
        store.end(expectedId, new ParkingRepository.Callback<Boolean>() {
            @Override public void onResult(Boolean ended) {
                if (Boolean.TRUE.equals(ended)) {
                    snapshot = null;
                    endFinished("Đã kết thúc phiên đỗ", false);
                } else {
                    snapshot = null;
                    endFinished("Phiên đỗ đã thay đổi. Hãy kiểm tra lại.", true);
                }
            }
            @Override public void onError(Exception error) {
                endFinished("Không thể kết thúc phiên đỗ. Hãy thử lại.", true);
            }
        });
    }

    private void endFinished(String feedback, boolean error) {
        if (disposed) return;
        ending = false;
        message = feedback;
        phase = error ? Phase.ERROR : Phase.NO_ACTIVE_SESSION;
        refresh(feedback, error);
    }

    boolean switchInProgress() { return switchListener != null; }

    void prepareSwitch(@Nullable Long targetId, SwitchListener listener) {
        if (disposed || switchInProgress()) return;
        switchListener = listener;
        checkingSwitch = true;
        phase = Phase.SWITCHING_SESSION;
        store.load(new ParkingRepository.Callback<ActiveParking>() {
            @Override public void onResult(ActiveParking previous) {
                if (switchListener != listener) return;
                checkingSwitch = false;
                if (previous == null || Long.valueOf(previous.spot.id).equals(targetId)) {
                    writeSwitch();
                } else {
                    expectedSwitchId = previous.session.id;
                    listener.confirm(previous);
                }
            }
            @Override public void onError(Exception error) {
                if (switchListener == listener) failSwitch("Không kiểm tra được phiên đỗ. Hãy thử lại.");
            }
        });
    }

    void approveSwitch() {
        if (expectedSwitchId == null || checkingSwitch || writingSwitch) return;
        SwitchListener listener = switchListener;
        checkingSwitch = true;
        // A dialog may have been open while the active session changed.
        store.load(new ParkingRepository.Callback<ActiveParking>() {
            @Override public void onResult(ActiveParking active) {
                if (switchListener != listener) return;
                checkingSwitch = false;
                if (active != null && active.session.id != expectedSwitchId) {
                    failSwitch("Phiên đỗ đã thay đổi. Hãy kiểm tra lại.");
                } else {
                    writeSwitch();
                }
            }
            @Override public void onError(Exception error) {
                if (switchListener == listener) failSwitch("Không kiểm tra được phiên đỗ. Hãy thử lại.");
            }
        });
    }

    void cancelSwitch() {
        if (!writingSwitch && switchListener != null) {
            SwitchListener listener = switchListener;
            clearSwitch();
            listener.cancelled();
        }
    }

    void switchFinished() { clearSwitch(); }

    private void writeSwitch() {
        writingSwitch = true;
        switchListener.write();
    }

    private void failSwitch(String text) {
        SwitchListener listener = switchListener;
        clearSwitch();
        phase = Phase.ERROR;
        listener.failed(text);
    }

    private void clearSwitch() {
        switchListener = null;
        expectedSwitchId = null;
        checkingSwitch = false;
        writingSwitch = false;
    }

    private void publish() {
        ticker.cancel(tick);
        if (observer == null) return;
        boolean ticking = snapshot != null && snapshot.session.startedAt != null
                && (phase == Phase.ACTIVE_SESSION || phase == Phase.ERROR);
        Long elapsed = ticking
                ? ParkingDuration.elapsedMillis(snapshot.session.startedAt, null, true, now.getAsLong())
                : null;
        observer.accept(new State(phase, snapshot, elapsed, message));
        if (observer != null && ticking) ticker.schedule(tick);
    }
}
