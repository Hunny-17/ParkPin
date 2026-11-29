package com.tranquochuy.parkpin;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.tranquochuy.parkpin.ui.HomeFragment;
import com.tranquochuy.parkpin.ui.SaveParkingFragment;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class NavigationRapidSwitchTest {
    @Test public void queuedTabChangesShowMostRecentlySelectedFragment() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(activity -> {
                activity.navigateTo(R.id.nav_save);
                activity.getSupportFragmentManager().executePendingTransactions();
                assertTrue(activity.getSupportFragmentManager()
                        .findFragmentById(R.id.fragment_container) instanceof SaveParkingFragment);

                // Keep both navigations within one main-thread dispatch so neither has committed.
                activity.navigateTo(R.id.nav_history);
                activity.navigateTo(R.id.nav_save);
                activity.getSupportFragmentManager().executePendingTransactions();
                BottomNavigationView nav = activity.findViewById(R.id.bottom_nav);
                assertEquals(R.id.nav_save, nav.getSelectedItemId());
                assertTrue("The selected Save tab must show the Save fragment",
                        activity.getSupportFragmentManager()
                                .findFragmentById(R.id.fragment_container) instanceof SaveParkingFragment);

                activity.navigateTo(R.id.nav_home);
                activity.navigateTo(R.id.nav_history);
                activity.navigateTo(R.id.nav_home);
                activity.getSupportFragmentManager().executePendingTransactions();
                assertEquals(R.id.nav_home, nav.getSelectedItemId());
                assertTrue(activity.getSupportFragmentManager()
                        .findFragmentById(R.id.fragment_container) instanceof HomeFragment);
            });
        }
    }
}
