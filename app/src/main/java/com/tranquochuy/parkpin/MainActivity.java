package com.tranquochuy.parkpin;

import android.os.Build;
import android.os.Bundle;
import android.view.View;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.IdRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.tranquochuy.parkpin.ui.HomeFragment;
import com.tranquochuy.parkpin.ui.SaveParkingFragment;
import com.tranquochuy.parkpin.ui.HistoryFragment;

/** G1: navigation between static Fragments; GPS and persistence are deferred. */
public class MainActivity extends AppCompatActivity {
    private static final String KEY_SELECTED_TAB = "selected_tab";
    private BottomNavigationView bottomNav;
    private Class<? extends Fragment> requestedFragmentType;

    @Override protected void onCreate(Bundle savedInstanceState) {
        // The starting theme belongs to the system window, not the Activity content.
        setTheme(R.style.Theme_ParkPin);
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat systemBars = WindowCompat.getInsetsController(
                getWindow(), getWindow().getDecorView());
        systemBars.setAppearanceLightStatusBars(true);
        systemBars.setAppearanceLightNavigationBars(false);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            getWindow().setNavigationBarContrastEnforced(false);
        }
        setContentView(R.layout.activity_main);
        bottomNav = findViewById(R.id.bottom_nav);
        applyContentInsets();

        bottomNav.setOnItemSelectedListener(item -> showTab(item.getItemId()));
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new HomeFragment()).commitNow();
        }
        Fragment restored = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
        if (restored != null) requestedFragmentType = restored.getClass();
        int selected = savedInstanceState == null ? R.id.nav_home
                : savedInstanceState.getInt(KEY_SELECTED_TAB, R.id.nav_home);
        bottomNav.setSelectedItemId(selected);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() {
                if (bottomNav.getSelectedItemId() != R.id.nav_home) {
                    bottomNav.setSelectedItemId(R.id.nav_home);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    private void applyContentInsets() {
        View root = findViewById(R.id.root_container);
        View content = findViewById(R.id.fragment_container);
        int navLeft = bottomNav.getPaddingLeft();
        int navTop = bottomNav.getPaddingTop();
        int navRight = bottomNav.getPaddingRight();
        int navBottom = bottomNav.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets safe = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            Insets navigation = insets.getInsets(WindowInsetsCompat.Type.navigationBars());
            int keyboardBottom = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom;
            boolean keyboardOverlaps = keyboardBottom > safe.bottom;

            // Side navigation in landscape draws on the navy root.
            view.setPadding(navigation.left, 0, navigation.right, keyboardOverlaps ? keyboardBottom : 0);
            int left = safe.left - navigation.left;
            int right = safe.right - navigation.right;
            content.setPadding(left, safe.top, right, 0);
            bottomNav.setPadding(navLeft + left, navTop, navRight + right,
                    navBottom + (keyboardOverlaps ? 0 : safe.bottom));
            return WindowInsetsCompat.CONSUMED;
        });
        ViewCompat.requestApplyInsets(root);
    }

    public void navigateTo(@IdRes int itemId) {
        bottomNav.setSelectedItemId(itemId);
    }

    /** Navigate to the existing manual form with an item id; no extra screen or branch. */
    public void editParking(long id) {
        bottomNav.getMenu().findItem(R.id.nav_save).setChecked(true);
        showFragment(SaveParkingFragment.forEdit(id));
    }

    private boolean showTab(@IdRes int id) {
        Fragment target;
        if (id == R.id.nav_home) target = new HomeFragment();
        else if (id == R.id.nav_save) target = new SaveParkingFragment();
        else if (id == R.id.nav_history) target = new HistoryFragment();
        else return false;

        // A prior tab request may still be queued while the old fragment remains visible.
        if (requestedFragmentType != target.getClass()) showFragment(target);
        return true;
    }

    private void showFragment(Fragment target) {
        getSupportFragmentManager().beginTransaction().setReorderingAllowed(true)
                .replace(R.id.fragment_container, target).commit();
        requestedFragmentType = target.getClass();
    }

    @Override protected void onSaveInstanceState(Bundle outState) {
        outState.putInt(KEY_SELECTED_TAB, bottomNav.getSelectedItemId());
        super.onSaveInstanceState(outState);
    }
}
