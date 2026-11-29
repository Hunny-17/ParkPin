package com.tranquochuy.parkpin.ui;

import static com.tranquochuy.parkpin.ui.ParkingLifecycleController.Phase.*;
import static org.junit.Assert.*;

import com.tranquochuy.parkpin.data.ActiveParking;
import com.tranquochuy.parkpin.data.ParkingRepository.Callback;
import com.tranquochuy.parkpin.data.ParkingSession;
import com.tranquochuy.parkpin.data.ParkingSpot;
import java.util.ArrayDeque;
import java.util.Queue;
import org.junit.Test;

public class ParkingLifecycleControllerTest {
    private final TestStore store = new TestStore();
    private final TestTicker ticker = new TestTicker();
    private long now = 10_000;
    private final ParkingLifecycleController controller =
            new ParkingLifecycleController(store, () -> now, ticker);
    private ParkingLifecycleController.State state;
    private int renders;

    @Test public void emptyAndLegacyDoNotScheduleTicks() {
        show(null);
        assertEquals(NO_ACTIVE_SESSION, state.phase);
        assertNull(ticker.pending);

        show(active(7, null));
        assertEquals(LEGACY_SESSION, state.phase);
        assertNull(state.duration);
        assertNull(ticker.pending);
    }

    @Test public void tickUsesWallClockIncludingLongAndUnknownDurations() {
        show(active(7, 10_000L));
        assertEquals(Long.valueOf(0), state.duration);
        now += 90_061_000;
        ticker.fire();
        assertEquals("25:01:01", ParkingSessionText.duration(state.duration));
        now = 9_999;
        ticker.fire();
        assertNull(state.duration);
        assertEquals(ACTIVE_SESSION, state.phase);
    }

    @Test public void pauseAndRecreateLeaveOnlyOneForegroundTick() {
        ActiveParking active = active(7, 10_000L);
        show(active);
        Runnable posted = ticker.pending;
        controller.stop();
        assertNull(ticker.pending);
        int pausedRenders = renders;
        posted.run();
        assertEquals(pausedRenders, renders);

        now += 5_000;
        show(active);
        assertEquals(Long.valueOf(5_000), state.duration);
        ticker.fire();
        assertNotNull(ticker.pending);
        controller.dispose();
        assertNull(ticker.pending);

        ParkingLifecycleController replacement =
                new ParkingLifecycleController(store, () -> now, ticker);
        replacement.start(this::render);
        store.loaded(active);
        assertEquals(Long.valueOf(5_000), state.duration);
        assertNotNull(ticker.pending);
    }

    @Test public void delayedReadsNeverRenderOnStoppedOrDiscardedView() {
        controller.start(this::render);
        controller.stop();
        int stoppedRenders = renders;
        store.loaded(active(7, 10_000L));
        assertEquals(stoppedRenders, renders);

        controller.start(this::render);
        controller.dispose();
        int disposedRenders = renders;
        store.loaded(active(8, 10_000L));
        assertEquals(disposedRenders, renders);
        assertNull(ticker.pending);
    }

    @Test public void endingWaitsForCommitAndRejectsRepeatedClicks() {
        show(active(7, 10_000L));
        controller.end(7);
        controller.end(7);
        assertEquals(1, store.endCalls);
        assertEquals(ENDING_SESSION, state.phase);
        assertNull(state.message);
        assertNull(ticker.pending);

        store.ended.onResult(true);
        assertEquals(LOADING, state.phase);
        store.loaded(null);
        assertEquals(NO_ACTIVE_SESSION, state.phase);
        assertEquals("Đã kết thúc phiên đỗ", state.message);
        assertNull(ticker.pending);
    }

    @Test public void failedEndRereadsRoomAndKeepsTheSessionRetryable() {
        ActiveParking current = active(7, 10_000L);
        show(current);
        controller.end(7);
        store.ended.onError(new IllegalStateException("QA transaction failure"));
        store.loaded(current);
        assertEquals(ERROR, state.phase);
        assertSame(current, state.active);
        assertTrue(state.message.contains("Hãy thử lại"));
        controller.end(7);
        assertEquals(2, store.endCalls);
        store.ended.onResult(true);
        store.loaded(null);
        assertEquals(NO_ACTIVE_SESSION, state.phase);
    }

    @Test public void staleEndDoesNotEndNewSession() {
        show(active(7, 10_000L));
        controller.end(7);
        assertEquals(7, store.lastExpectedId);
        store.ended.onResult(false);
        ActiveParking replacement = active(8, 10_000L);
        store.loaded(replacement);
        assertEquals(ERROR, state.phase);
        assertSame(replacement, state.active);
        controller.end(7);
        assertEquals(1, store.endCalls);
    }

    @Test public void delayedEndNeverRendersOnDisposedView() {
        show(active(7, 10_000L));
        controller.end(7);
        controller.dispose();
        int disposedRenders = renders;
        store.ended.onResult(true);
        assertEquals(disposedRenders, renders);
        assertTrue(store.reads.isEmpty());
    }

    @Test public void cancelledSwitchNeverWritesAndCanBeRetried() {
        TestSwitch first = new TestSwitch();
        controller.prepareSwitch(null, first);
        store.loaded(active(7, 10_000L));
        assertNotNull(first.previous);
        controller.cancelSwitch();
        assertEquals(1, first.cancellations);
        assertEquals(0, first.writes);
        assertFalse(controller.switchInProgress());

        TestSwitch retry = new TestSwitch();
        controller.prepareSwitch(null, retry);
        store.loaded(active(7, 10_000L));
        controller.approveSwitch();
        controller.approveSwitch();
        store.loaded(active(7, 10_000L));
        assertEquals(1, retry.writes);
        assertTrue(store.reads.isEmpty());
        controller.switchFinished();
        assertFalse(controller.switchInProgress());
    }

    @Test public void obsoleteSwitchAndDestroyedViewDoNotWrite() {
        TestSwitch obsolete = new TestSwitch();
        controller.prepareSwitch(null, obsolete);
        store.loaded(active(7, 10_000L));
        controller.approveSwitch();
        store.loaded(active(8, 10_000L));
        assertNotNull(obsolete.error);
        assertEquals(0, obsolete.writes);

        TestSwitch detached = new TestSwitch();
        controller.prepareSwitch(null, detached);
        controller.dispose();
        store.loaded(active(8, 10_000L));
        assertNull(detached.previous);
        assertEquals(0, detached.writes);
    }

    private void show(ActiveParking active) {
        controller.start(this::render);
        store.loaded(active);
    }

    private void render(ParkingLifecycleController.State value) {
        state = value;
        renders++;
    }

    private static ActiveParking active(long sessionId, Long startedAt) {
        ParkingSpot spot = ParkingSpot.create("QA", "", "", "", "", 10_000);
        spot.id = 2;
        return new ActiveParking(spot, new ParkingSession(sessionId, spot.id, startedAt, null, null, 1));
    }

    private static final class TestStore implements ParkingLifecycleController.Store {
        final Queue<Callback<ActiveParking>> reads = new ArrayDeque<>();
        Callback<Boolean> ended;
        int endCalls;
        long lastExpectedId;

        @Override public void load(Callback<ActiveParking> callback) { reads.add(callback); }

        @Override public void end(long expectedId, Callback<Boolean> callback) {
            endCalls++;
            lastExpectedId = expectedId;
            ended = callback;
        }

        void loaded(ActiveParking value) { reads.remove().onResult(value); }
    }

    private static final class TestTicker implements ParkingLifecycleController.Ticker {
        Runnable pending;

        @Override public void schedule(Runnable action) {
            assertNull("A tick was already scheduled", pending);
            pending = action;
        }

        @Override public void cancel(Runnable action) {
            if (pending == action) pending = null;
        }

        void fire() {
            Runnable action = pending;
            assertNotNull(action);
            pending = null;
            action.run();
        }
    }

    private static final class TestSwitch implements ParkingLifecycleController.SwitchListener {
        ActiveParking previous;
        int writes;
        int cancellations;
        String error;

        @Override public void confirm(ActiveParking value) { previous = value; }
        @Override public void write() { writes++; }
        @Override public void cancelled() { cancellations++; }
        @Override public void failed(String message) { error = message; }
    }
}
