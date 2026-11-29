package com.tranquochuy.parkpin.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.os.SystemClock;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.TextView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.tranquochuy.parkpin.MainActivity;
import com.tranquochuy.parkpin.R;
import com.tranquochuy.parkpin.data.ParkingRepository;
import com.tranquochuy.parkpin.data.ParkingSpot;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class ParkingTickerLifecycleTest {
    @Test public void realHomeTickerStopsOnPauseAndAfterViewDestruction() throws InterruptedException {
        ParkingRepository repository = ParkingRepository.get(ApplicationProvider.getApplicationContext());
        List<ParkingSpot> existing = await(repository::getAll);
        assertTrue("Run this fixture on a fresh QA application", existing.isEmpty());
        Long fixtureId = await(callback -> repository.saveActive(
                "G5P5_QA_TICKER", "", "", "", "", callback));
        assertNotNull(fixtureId);
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            AtomicInteger firstViewUpdates = attachWatcher(scenario);
            awaitTick(firstViewUpdates, 0);
            scenario.moveToState(androidx.lifecycle.Lifecycle.State.STARTED);
            assertStops(firstViewUpdates);

            int beforeResume = firstViewUpdates.get();
            scenario.moveToState(androidx.lifecycle.Lifecycle.State.RESUMED);
            awaitTick(firstViewUpdates, beforeResume);

            scenario.onActivity(activity -> {
                activity.navigateTo(R.id.nav_history);
                activity.getSupportFragmentManager().executePendingTransactions();
            });
            assertStops(firstViewUpdates);
            scenario.onActivity(activity -> activity.navigateTo(R.id.nav_home));
            AtomicInteger secondViewUpdates = attachWatcher(scenario);
            awaitTick(secondViewUpdates, 0);

            scenario.recreate();
            AtomicInteger recreatedViewUpdates = attachWatcher(scenario);
            int destroyedCount = secondViewUpdates.get();
            awaitTick(recreatedViewUpdates, 0);
            SystemClock.sleep(1_400);
            assertEquals("A destroyed Home View received a timer update",
                    destroyedCount, secondViewUpdates.get());
        } finally {
            Boolean deleted = await(callback -> repository.delete(fixtureId, callback));
            assertEquals(Boolean.TRUE, deleted);
        }
    }

    private static AtomicInteger attachWatcher(ActivityScenario<MainActivity> scenario) {
        AtomicReference<TextView> timer = new AtomicReference<>();
        for (int i = 0; i < 40 && timer.get() == null; i++) {
            scenario.onActivity(activity -> {
                TextView candidate = activity.findViewById(R.id.home_session_duration);
                if (candidate != null && candidate.isShown() && candidate.getText().length() > 0) {
                    timer.set(candidate);
                }
            });
            if (timer.get() == null) SystemClock.sleep(100);
        }
        assertNotNull("Active session timer was not rendered", timer.get());
        AtomicInteger updates = new AtomicInteger();
        scenario.onActivity(activity -> timer.get().addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence text, int start, int before, int count) {
                updates.incrementAndGet();
            }
            @Override public void afterTextChanged(Editable text) {}
        }));
        return updates;
    }

    private static void awaitTick(AtomicInteger updates, int previous) {
        for (int i = 0; i < 40; i++) {
            if (updates.get() > previous) return;
            SystemClock.sleep(100);
        }
        fail("The foreground Home timer did not update");
    }

    private static void assertStops(AtomicInteger updates) {
        int stable = updates.get();
        SystemClock.sleep(1_600);
        assertEquals("Inactive Home timer updated", stable, updates.get());
    }

    private static <T> T await(Consumer<ParkingRepository.Callback<T>> operation)
            throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<T> value = new AtomicReference<>();
        AtomicReference<Exception> failure = new AtomicReference<>();
        operation.accept(new ParkingRepository.Callback<T>() {
            @Override public void onResult(T result) {
                value.set(result);
                latch.countDown();
            }
            @Override public void onError(Exception error) {
                failure.set(error);
                latch.countDown();
            }
        });
        assertTrue("Repository callback timed out", latch.await(10, TimeUnit.SECONDS));
        if (failure.get() != null) throw new AssertionError(failure.get());
        return value.get();
    }
}
