package com.tranquochuy.parkpin.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ImageView;
import android.graphics.Rect;
import android.view.ViewTreeObserver;
import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.tranquochuy.parkpin.MainActivity;
import com.tranquochuy.parkpin.R;
import com.tranquochuy.parkpin.data.ActiveParking;
import com.tranquochuy.parkpin.data.ParkingDuration;
import com.tranquochuy.parkpin.data.ParkingHistoryEntry;
import com.tranquochuy.parkpin.data.ParkingSession;
import com.tranquochuy.parkpin.data.ParkingSessionDao;
import com.tranquochuy.parkpin.data.ParkingRepository;
import com.tranquochuy.parkpin.data.ParkingSpot;
import com.tranquochuy.parkpin.navigation.MapsNavigation;
import com.tranquochuy.parkpin.photos.PhotoViews;
import java.text.DateFormat;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;

/** G2: Room-backed list, edit, restore and delete with confirmation. */
public class HistoryFragment extends Fragment {
    private static final class PhotoSlot {
        final ImageView image;final TextView status;final String path,description;
        PhotoSlot(ImageView i,TextView s,String p,String d){image=i;status=s;path=p;description=d;}
    }
    private final List<PhotoSlot> photos=new ArrayList<>();
    private final ViewTreeObserver.OnScrollChangedListener photoScroll=this::updateVisiblePhotos;
    private final ViewTreeObserver.OnGlobalLayoutListener photoLayout=this::updateVisiblePhotos;
    private ParkingLifecycleController lifecycle;
    private AlertDialog actionDialog;
    private Snackbar successFeedback;
    private int originalBottomPadding;

    public HistoryFragment() { super(R.layout.screen_history); }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        super.onViewCreated(view, state);
        originalBottomPadding = view.getPaddingBottom();
        lifecycle = ParkingLifecycleController.create(ParkingRepository.get(requireContext()));
        view.getViewTreeObserver().addOnScrollChangedListener(photoScroll);
        view.getViewTreeObserver().addOnGlobalLayoutListener(photoLayout);
        view.findViewById(R.id.history_empty_save).setOnClickListener(
                v -> ((MainActivity) requireActivity()).navigateTo(R.id.nav_save));
        load(view);
    }

    private void load(View root) {
        TextView count = root.findViewById(R.id.history_count);
        TextView caption = root.findViewById(R.id.history_count_caption);
        LinearLayout list = root.findViewById(R.id.history_list);
        showHistoryPanel(root, R.id.history_loading_panel);
        count.setText(R.string.u7_history_count_loading);
        caption.setText(R.string.u7_history_count_loading_caption);
        ParkingRepository repository = ParkingRepository.get(requireContext());
        repository.getHistoryEntries(new ParkingRepository.Callback<List<ParkingHistoryEntry>>() {
            @Override public void onResult(List<ParkingHistoryEntry> items) {
                if (!isAdded() || getView() != root) return;
                clearPhotos();
                list.removeAllViews();
                count.setText(getString(R.string.u7_history_count, items.size()));
                caption.setText(R.string.u7_history_count_caption);
                for (ParkingHistoryEntry item : items) addItem(root, list, item);
                showHistoryPanel(root, items.isEmpty() ? R.id.history_empty_panel : R.id.history_content);
                root.post(() -> {
                    if (getView() == root) updateVisiblePhotos();
                });
            }
            @Override public void onError(@NonNull Exception error) {
                if (getView() != root) return;
                clearPhotos();
                list.removeAllViews();
                count.setText(R.string.u7_history_count_error);
                caption.setText(R.string.u7_history_count_error_caption);
                showHistoryPanel(root, R.id.history_error_panel);
            }
        });
    }

    private void showHistoryPanel(View root, @IdRes int visiblePanel) {
        int[] panels = {R.id.history_loading_panel, R.id.history_error_panel,
                R.id.history_empty_panel, R.id.history_content};
        for (int panel : panels) {
            root.findViewById(panel).setVisibility(panel == visiblePanel ? View.VISIBLE : View.GONE);
        }
    }

    private void addItem(View root, LinearLayout list, ParkingHistoryEntry entry) {
        ParkingSpot spot = entry.spot;
        View row = LayoutInflater.from(requireContext()).inflate(R.layout.item_parking_spot, list, false);
        bindSession(row, entry);
        row.findViewById(R.id.item_history_header).setActivated(spot.active);
        ((TextView) row.findViewById(R.id.item_name)).setText(spot.placeName);
        ((TextView) row.findViewById(R.id.item_status)).setText(
                spot.active ? R.string.u7_history_active : R.string.u7_history_saved);
        ((TextView) row.findViewById(R.id.item_details)).setText(dash(spot.floor));
        ((TextView) row.findViewById(R.id.item_zone_value)).setText(dash(spot.zone));
        ((TextView) row.findViewById(R.id.item_column_value)).setText(dash(spot.columnLabel));
        TextView note = row.findViewById(R.id.item_note);
        note.setText(spot.note);
        note.setVisibility(spot.note.isEmpty() ? View.GONE : View.VISIBLE);
        if (spot.photoPath != null) {
            row.findViewById(R.id.item_history_photo_box).setVisibility(View.VISIBLE);
            ImageView image = row.findViewById(R.id.item_photo);
            image.setVisibility(View.VISIBLE);
            photos.add(new PhotoSlot(image, row.findViewById(R.id.item_photo_status),
                    spot.photoPath, getString(R.string.u7_history_photo_description, spot.placeName)));
        }
        ((TextView) row.findViewById(R.id.item_time)).setText(
                DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
                        .format(new Date(spot.createdAt)));
        row.<MaterialButton>findViewById(R.id.item_edit).setOnClickListener(
                v -> ((MainActivity) requireActivity()).editParking(spot.id));
        MaterialButton map = row.findViewById(R.id.item_map);
        map.setVisibility(spot.hasCoordinates() ? View.VISIBLE : View.GONE);
        map.setOnClickListener(v -> {
            if (spot.hasCoordinates() &&
                    !MapsNavigation.open(requireContext(), spot.latitude, spot.longitude)) {
                ParkingFeedback.toast(requireContext(), R.string.u7_feedback_history_maps, Toast.LENGTH_LONG);
            }
        });
        MaterialButton activate = row.findViewById(R.id.item_activate);
        activate.setVisibility(spot.active ? View.GONE : View.VISIBLE);
        activate.setOnClickListener(v -> activate(root, spot));
        row.<MaterialButton>findViewById(R.id.item_delete).setOnClickListener(v -> {
            if (lifecycle.switchInProgress() || actionDialog != null) return;
            actionDialog = ParkingDialogs.confirmDelete(requireContext(), spot.placeName,
                    () -> ParkingRepository.get(requireContext()).delete(spot.id,
                            new ParkingRepository.Callback<Boolean>() {
                                @Override public void onResult(Boolean ok) {
                                    if (!isAdded() || getView() != root) return;
                                    if (Boolean.TRUE.equals(ok)) {
                                        load(root);
                                        showSuccess(root, R.string.u7_feedback_deleted);
                                    } else {
                                        ParkingFeedback.toast(requireContext(), R.string.u7_feedback_missing,
                                                Toast.LENGTH_SHORT);
                                    }
                                }
                                @Override public void onError(@NonNull Exception error) { showError(root); }
                            }));
            actionDialog.setOnDismissListener(dialog -> actionDialog = null);
        });
        list.addView(row);
    }

    private void activate(View root, ParkingSpot spot) {
        ParkingLifecycleController controller = lifecycle;
        if (controller == null || controller.switchInProgress() || actionDialog != null) return;
        ParkingRepository repository = ParkingRepository.get(requireContext());
        controller.prepareSwitch(spot.id, new ParkingLifecycleController.SwitchListener() {
            @Override public void confirm(ActiveParking previous) {
                if (getView() != root) return;
                actionDialog = ParkingDialogs.confirmSwitch(
                        requireContext(), previous, spot.placeName, controller);
                actionDialog.setOnDismissListener(dialog -> actionDialog = null);
            }
            @Override public void write() {
                repository.activate(spot.id, new ParkingRepository.Callback<Boolean>() {
                    @Override public void onResult(Boolean ok) {
                        controller.switchFinished();
                        if (getView() != root) return;
                        if (Boolean.TRUE.equals(ok)) {
                            load(root);
                            showSuccess(root, R.string.u7_feedback_activated);
                        } else {
                            ParkingFeedback.toast(requireContext(), R.string.u7_feedback_missing,
                                    Toast.LENGTH_LONG);
                        }
                    }
                    @Override public void onError(@NonNull Exception error) {
                        controller.switchFinished();
                        showError(root);
                    }
                });
            }
            @Override public void cancelled() {}
            @Override public void failed(String message) {
                if (getView() == root) {
                    ParkingFeedback.toast(requireContext(), message, Toast.LENGTH_LONG);
                }
            }
        });
    }

    private void bindSession(View row, ParkingHistoryEntry entry) {
        TextView title = row.findViewById(R.id.item_session_title);
        TextView count = row.findViewById(R.id.item_session_count);
        TextView durationText = row.findViewById(R.id.item_session_duration);
        TextView details = row.findViewById(R.id.item_session_summary);
        ParkingSession session = entry.latestSession;
        boolean open = session != null && Integer.valueOf(1).equals(session.openSlot);
        boolean legacy = session == null || session.startedAt == null;
        int headerColor = open ? R.color.u7_brand_green
                : legacy ? R.color.u7_urban_orange : R.color.u7_traffic_yellow;
        row.findViewById(R.id.item_session_header).setBackgroundColor(
                ContextCompat.getColor(row.getContext(), headerColor));
        title.setText(session == null ? R.string.u7_history_session_legacy
                : open ? R.string.u7_history_session_open : R.string.u7_history_session_latest);
        count.setText(getString(R.string.u7_history_session_count, entry.sessionCount));
        if (session == null) {
            durationText.setText(R.string.u7_history_session_unknown_duration);
            details.setText(R.string.u7_history_session_no_record);
            return;
        }

        Long duration = ParkingDuration.elapsedMillis(
                session.startedAt, session.endedAt, open, System.currentTimeMillis());
        durationText.setText(duration == null ? getText(R.string.u7_history_session_unknown_duration)
                : ParkingSessionText.duration(duration));
        CharSequence start = legacy ? getText(R.string.u7_history_session_legacy_start)
                : ParkingSessionText.time(session.startedAt);
        CharSequence end = open ? getText(R.string.u7_history_session_no_end)
                : ParkingSessionText.time(session.endedAt);
        details.setText(getString(R.string.u7_history_session_dates, start, end));
        if (!open) {
            int reason = ParkingSessionDao.SWITCHED.equals(session.endReason) ? R.string.u7_history_session_switched
                    : ParkingSessionDao.USER_ENDED.equals(session.endReason) ? R.string.u7_history_session_collected
                    : R.string.u7_history_session_unknown_reason;
            TextView reasonText = row.findViewById(R.id.item_session_reason);
            reasonText.setText(getString(R.string.u7_history_session_reason, getText(reason)));
            reasonText.setVisibility(View.VISIBLE);
        }
    }

    private void showError(View root) {
        if (isAdded() && getView() == root) {
            ParkingFeedback.toast(requireContext(), R.string.u7_feedback_data_error, Toast.LENGTH_LONG);
        }
    }

    private void showSuccess(View root, @StringRes int message) {
        if (successFeedback != null) successFeedback.dismiss();
        Snackbar bar = ParkingFeedback.historySuccess(root, message);
        successFeedback = bar;
        bar.getView().addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop,
                                                  oldRight, oldBottom) -> {
            if (successFeedback != bar || getView() != root) return;
            int[] rootPosition = new int[2];
            int[] barPosition = new int[2];
            root.getLocationInWindow(rootPosition);
            view.getLocationInWindow(barPosition);
            int barTop = barPosition[1] - Math.round(view.getTranslationY());
            int overlap = Math.max(0, rootPosition[1] + root.getHeight() - barTop);
            setFeedbackPadding(root, originalBottomPadding + overlap);
        });
        bar.addCallback(new Snackbar.Callback() {
            @Override public void onDismissed(Snackbar dismissed, int event) {
                if (successFeedback != dismissed) return;
                successFeedback = null;
                if (getView() == root) setFeedbackPadding(root, originalBottomPadding);
            }
        });
        bar.show();
    }

    private void setFeedbackPadding(View root, int bottom) {
        if (root.getPaddingBottom() != bottom) {
            root.setPadding(root.getPaddingLeft(), root.getPaddingTop(), root.getPaddingRight(), bottom);
        }
    }

    private void updateVisiblePhotos(){
        if(getView()==null)return;
        Rect visible=new Rect();
        for(PhotoSlot slot:photos){
            if(slot.image.getGlobalVisibleRect(visible)&&!visible.isEmpty())
                PhotoViews.bind(slot.image,slot.status,slot.path,slot.description,320);
            else PhotoViews.clear(slot.image);
        }
    }
    private void clearPhotos(){for(PhotoSlot slot:photos)PhotoViews.clear(slot.image);photos.clear();}
    @Override public void onDestroyView(){
        if (successFeedback != null) {
            successFeedback.dismiss();
            successFeedback = null;
        }
        if (lifecycle != null) {
            lifecycle.dispose();
            lifecycle = null;
        }
        if (actionDialog != null) actionDialog.dismiss();
        View root=getView();
        if(root!=null&&root.getViewTreeObserver().isAlive()){
            root.getViewTreeObserver().removeOnScrollChangedListener(photoScroll);
            root.getViewTreeObserver().removeOnGlobalLayoutListener(photoLayout);
        }
        clearPhotos();super.onDestroyView();
    }

    private static String dash(String value) {
        return value == null || value.isEmpty() ? "—" : value;
    }
}
