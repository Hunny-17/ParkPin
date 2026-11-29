package com.tranquochuy.parkpin.ui;

import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.tranquochuy.parkpin.MainActivity;
import com.tranquochuy.parkpin.R;
import com.tranquochuy.parkpin.data.ParkingRepository;
import com.tranquochuy.parkpin.data.ParkingSpot;
import com.tranquochuy.parkpin.navigation.MapsNavigation;
import com.tranquochuy.parkpin.photos.PhotoViews;

/** G2: latest real local parking spot, no seeded/demo record. */
public class HomeFragment extends Fragment {
    private long activeId = -1L;
    @Nullable private ParkingSpot activeSpot;
    private AlertDialog endDialog;

    public HomeFragment() { super(R.layout.screen_home); }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        super.onViewCreated(view, state);
        MaterialButton save = view.findViewById(R.id.btn_save_parking_mock);
        save.setOnClickListener(v -> ((MainActivity) requireActivity()).navigateTo(R.id.nav_save));
        MaterialCardView history = view.findViewById(R.id.card_open_history);
        history.setOnClickListener(v -> ((MainActivity) requireActivity()).navigateTo(R.id.nav_history));
        MaterialCardView current = view.findViewById(R.id.card_current_parking);
        current.setOnClickListener(v -> {
            MainActivity activity = (MainActivity) requireActivity();
            if (activeId > 0) activity.editParking(activeId);
            else activity.navigateTo(R.id.nav_save);
        });
        MaterialCardView findCar = view.findViewById(R.id.card_find_car);
        findCar.setOnClickListener(v -> {
            if (activeSpot == null) {
                ParkingFeedback.toast(requireContext(), R.string.u7_feedback_no_spot, Toast.LENGTH_SHORT);
            } else if (!activeSpot.hasCoordinates()) {
                ParkingFeedback.toast(requireContext(), R.string.u7_feedback_no_gps, Toast.LENGTH_LONG);
            } else if (!MapsNavigation.open(requireContext(), activeSpot.latitude, activeSpot.longitude)) {
                ParkingFeedback.toast(requireContext(), R.string.u7_feedback_no_maps, Toast.LENGTH_LONG);
            }
        });
        ParkingLifecycleController controller =
                ParkingLifecycleController.create(ParkingRepository.get(requireContext()));
        view.findViewById(R.id.btn_retry_parking_session).setOnClickListener(v -> controller.retryRead());
        getViewLifecycleOwner().getLifecycle().addObserver(new DefaultLifecycleObserver() {
            @Override public void onResume(@NonNull LifecycleOwner owner) {
                controller.start(state -> renderSession(view, controller, state));
            }
            @Override public void onPause(@NonNull LifecycleOwner owner) { controller.stop(); }
            @Override public void onDestroy(@NonNull LifecycleOwner owner) {
                controller.dispose();
                if (endDialog != null) endDialog.dismiss();
            }
        });
    }

    private void renderSession(View view, ParkingLifecycleController controller,
                               ParkingLifecycleController.State state) {
        if (getView() != view) return;
        boolean loading = state.phase == ParkingLifecycleController.Phase.LOADING;
        boolean ending = state.phase == ParkingLifecycleController.Phase.ENDING_SESSION;
        ParkingSpot spot = state.active == null ? null : state.active.spot;
        boolean changed = activeSpot != spot;
        if (changed || spot == null) renderSpot(view, spot, state);
        view.findViewById(R.id.card_current_parking).setEnabled(!loading && !ending);
        view.findViewById(R.id.home_parking_session).setVisibility(spot == null ? View.GONE : View.VISIBLE);

        TextView notice = view.findViewById(R.id.home_lifecycle_notice);
        String message = loading ? null : state.message;
        if (message != null && !message.contentEquals(notice.getText())) {
            boolean error = state.phase == ParkingLifecycleController.Phase.ERROR;
            notice.setBackgroundResource(error ? R.drawable.u7_badge_error : R.drawable.u7_badge_success);
            notice.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    error ? R.drawable.u7_ic_warning : R.drawable.u7_ic_check, 0, 0, 0);
            notice.setText(message);
        }
        notice.setVisibility(message == null ? View.GONE : View.VISIBLE);
        view.findViewById(R.id.btn_retry_parking_session).setVisibility(
                state.phase == ParkingLifecycleController.Phase.ERROR && spot == null
                        ? View.VISIBLE : View.GONE);
        MaterialButton end = view.findViewById(R.id.btn_end_parking_session);
        end.setEnabled(state.active != null && !loading && !ending);
        if (state.active == null) return;

        updateLabel(end, ending ? R.string.u7_home_session_ending : R.string.u7_home_session_end);
        updateLabel(view.findViewById(R.id.home_session_hint),
                ending ? R.string.u7_home_session_ending_hint : R.string.u7_home_session_end_hint);
        if (!loading && !ending) {
            TextView duration = view.findViewById(R.id.home_session_duration);
            View units = view.findViewById(R.id.home_session_units);
            boolean known = state.duration != null;
            if (known != (units.getVisibility() == View.VISIBLE)) {
                duration.setTextAppearance(known ? R.style.TextAppearance_ParkPin_U7_Timer
                        : R.style.TextAppearance_ParkPin_U7_TimerUnknown);
                units.setVisibility(known ? View.VISIBLE : View.GONE);
            }
            String label = known ? ParkingSessionText.duration(state.duration)
                    : getString(R.string.u7_home_session_duration_unknown);
            if (!label.contentEquals(duration.getText())) duration.setText(label);
        }
        if (changed) {
            Long startedAt = state.active.session.startedAt;
            ((TextView) view.findViewById(R.id.home_session_start)).setText(
                    startedAt == null ? getText(R.string.u7_home_session_legacy)
                            : getString(R.string.u7_home_session_started_at, ParkingSessionText.time(startedAt)));
            long expectedId = state.active.session.id;
            end.setOnClickListener(v -> confirmEnd(controller, expectedId, spot.placeName));
        }
    }

    private void confirmEnd(ParkingLifecycleController controller, long expectedId, String name) {
        if (endDialog != null && endDialog.isShowing()) return;
        endDialog = ParkingDialogs.confirmEnd(requireContext(), name, () -> controller.end(expectedId));
        endDialog.setOnDismissListener(dialog -> endDialog = null);
    }

    private void renderSpot(View view, @Nullable ParkingSpot spot, ParkingLifecycleController.State state) {
        activeId = spot == null ? -1L : spot.id;
        activeSpot = spot;
        String photoPath = spot == null ? null : spot.photoPath;
        TextView photoStatus = view.findViewById(R.id.home_photo_status);
        PhotoViews.bind(view.findViewById(R.id.home_photo), photoStatus, photoPath,
                getString(R.string.u7_home_photo));
        if (photoPath == null) photoStatus.setVisibility(View.GONE);
        view.findViewById(R.id.home_photo_panel).setVisibility(photoPath == null ? View.GONE : View.VISIBLE);

        MaterialCardView card = view.findViewById(R.id.card_current_parking);
        TextView name = view.findViewById(R.id.home_spot_name);
        TextView details = view.findViewById(R.id.home_spot_details);
        TextView time = view.findViewById(R.id.home_spot_time);
        TextView gps = view.findViewById(R.id.home_spot_gps);
        boolean readError = spot == null && state.phase == ParkingLifecycleController.Phase.ERROR;
        boolean reading = spot == null && state.phase == ParkingLifecycleController.Phase.LOADING;
        card.setCardBackgroundColor(requireContext().getColor(readError ? R.color.u7_urban_orange
                : R.color.u7_traffic_yellow));
        if (reading) {
            gps.setBackgroundResource(R.drawable.u7_badge_loading);
            gps.setTextColor(requireContext().getColor(R.color.u7_white));
        } else {
            gps.setBackgroundResource(0);
            gps.setTextColor(requireContext().getColor(R.color.u7_navy));
        }
        int markerColor = R.color.u7_urban_orange;
        if (spot != null) {
            name.setText(spot.placeName);
            details.setText(getString(R.string.u7_home_spot_details,
                    dash(spot.floor), dash(spot.zone), dash(spot.columnLabel)));
            Long startedAt = state.active == null ? null : state.active.session.startedAt;
            time.setText(startedAt == null ? getText(R.string.u7_home_spot_legacy)
                    : getString(R.string.u7_home_session_started_at, ParkingSessionText.time(startedAt)));
            time.setVisibility(View.VISIBLE);
            boolean hasGps = spot.hasCoordinates();
            gps.setText(hasGps ? R.string.u7_home_gps_saved : R.string.u7_home_gps_manual);
            if (hasGps) markerColor = R.color.u7_brand_green;
        } else if (state.phase == ParkingLifecycleController.Phase.LOADING) {
            name.setText(R.string.u7_home_reading);
            details.setText(R.string.u7_home_reading_details);
            time.setVisibility(View.GONE);
            gps.setText(R.string.u7_home_reading_gps);
            markerColor = R.color.u7_urban_blue;
        } else if (readError) {
            name.setText(R.string.u7_home_read_error);
            details.setText(R.string.u7_home_read_error_details);
            time.setVisibility(View.GONE);
            gps.setText(R.string.u7_home_gps_unknown);
        } else {
            name.setText(R.string.u7_home_empty);
            details.setText(R.string.u7_home_empty_details);
            time.setText(R.string.u7_home_local_data);
            time.setVisibility(View.VISIBLE);
            gps.setText(R.string.u7_home_gps_none);
        }
        GradientDrawable marker = (GradientDrawable) view.findViewById(R.id.home_spot_marker)
                .getBackground().mutate();
        marker.setColor(requireContext().getColor(markerColor));
    }

    private void updateLabel(TextView view, int stringId) {
        String label = getString(stringId);
        if (!label.contentEquals(view.getText())) view.setText(label);
    }

    private static String dash(String value) {
        return value == null || value.isEmpty() ? "—" : value;
    }
}
