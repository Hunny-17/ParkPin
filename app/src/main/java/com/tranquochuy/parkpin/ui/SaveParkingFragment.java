package com.tranquochuy.parkpin.ui;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.pm.PackageManager;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.lifecycle.ViewModelProvider;
import com.tranquochuy.parkpin.photos.PhotoDraftViewModel;
import com.tranquochuy.parkpin.photos.PhotoViews;
import androidx.core.content.ContextCompat;
import com.google.android.gms.location.CurrentLocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;
import com.tranquochuy.parkpin.data.GpsFix;
import java.util.Locale;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;
import com.tranquochuy.parkpin.data.ActiveParking;
import androidx.fragment.app.Fragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.tranquochuy.parkpin.MainActivity;
import com.tranquochuy.parkpin.R;
import com.tranquochuy.parkpin.data.ParkingRepository;
import com.tranquochuy.parkpin.data.ParkingSpot;

/** G3: manual-first parking form with optional, explicitly requested GPS capture. */
public class SaveParkingFragment extends Fragment {
    private static final String ARG_EDIT_ID = "edit_id";
    private static final String FIX_LAT = "fix_lat";
    private static final String FIX_LNG = "fix_lng";
    private static final String FIX_ACC = "fix_acc";
    private static final String FIX_TIME = "fix_time";
    private static final String FIX_NEW = "fix_new";
    private long editId = -1L;
    @Nullable private GpsFix currentFix;
    private boolean newGpsFix;
    @Nullable private CancellationTokenSource pendingRequest;
    private PhotoDraftViewModel photoDraft;
    private boolean loadingRecord;
    private ParkingLifecycleController lifecycle;
    private AlertDialog switchDialog;
    private final ActivityResultLauncher<PickVisualMediaRequest> photoPicker =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if(uri!=null) {
                    if(photoDraft==null)photoDraft=new ViewModelProvider(this).get(PhotoDraftViewModel.class);
                    photoDraft.select(uri);
                }
            });

    private final ActivityResultLauncher<String[]> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                if (!isAdded() || getView() == null) return;
                if (hasLocationPermission()) requestCurrentLocation(getView());
                else showGpsStatus(requireView(),
                        "Không được cấp quyền vị trí. Bạn vẫn có thể lưu thủ công.",
                        R.color.u7_error_red, R.string.u7_save_gps_retry);
            });

    private final ActivityResultLauncher<Uri> camera =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), taken ->
                    new ViewModelProvider(this).get(PhotoDraftViewModel.class).finishCapture(taken));

    public SaveParkingFragment() { super(R.layout.screen_save_parking); }

    public static SaveParkingFragment forEdit(long id) {
        SaveParkingFragment fragment = new SaveParkingFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_EDIT_ID, id);
        fragment.setArguments(args);
        return fragment;
    }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        super.onViewCreated(view, state);
        editId = getArguments() == null ? -1L : getArguments().getLong(ARG_EDIT_ID, -1L);
        TextInputEditText name = view.findViewById(R.id.input_place_name);
        TextInputEditText floor = view.findViewById(R.id.input_floor);
        TextInputEditText zone = view.findViewById(R.id.input_zone);
        TextInputEditText column = view.findViewById(R.id.input_column);
        TextInputEditText note = view.findViewById(R.id.input_note);
        TextInputLayout nameLayout = view.findViewById(R.id.layout_place_name);
        MaterialButton save = view.findViewById(R.id.btn_save_parking);
        TextView status = view.findViewById(R.id.save_status);
        ParkingRepository repository = ParkingRepository.get(requireContext());
        ParkingLifecycleController controller = ParkingLifecycleController.create(repository);
        lifecycle = controller;
        photoDraft=new ViewModelProvider(this).get(PhotoDraftViewModel.class);
        loadingRecord=editId>0&&!photoDraft.initialized();
        if(editId<=0)photoDraft.initialize(null);
        int saveLabel = editId > 0 ? R.string.u7_save_update : R.string.u7_save_title;
        if (editId > 0) {
            ((TextView) view.findViewById(R.id.save_screen_label)).setText(R.string.u7_save_edit_title);
            ((TextView) view.findViewById(R.id.save_screen_heading)).setText(R.string.u7_save_edit_heading);
            if (!loadingRecord) {
                showSaveStatus(status, "Đang sửa vị trí đã lưu trên thiết bị", R.drawable.u7_badge_empty);
            }
        }
        if (photoDraft.current().saving) {
            showSaveStatus(status, "Đang lưu trên thiết bị...", R.drawable.u7_badge_loading);
        }
        view.findViewById(R.id.btn_pick_photo).setOnClickListener(v -> {
            if (!photoDraft.current().canChange() || loadingRecord) return;
            try {photoPicker.launch(new PickVisualMediaRequest.Builder()
                    .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE).build());}
            catch (RuntimeException e) {
                ParkingFeedback.toast(requireContext(), R.string.u7_feedback_picker, Toast.LENGTH_LONG);
            }
        });
        view.findViewById(R.id.btn_take_photo).setOnClickListener(v -> {
            if (loadingRecord) return;
            Uri output = photoDraft.beginCapture();
            if (output == null) return;
            try {
                camera.launch(output);
            } catch (ActivityNotFoundException | SecurityException failure) {
                photoDraft.captureFailed();
            }
        });
        view.findViewById(R.id.btn_remove_photo).setOnClickListener(v -> photoDraft.remove());
        photoDraft.state().observe(getViewLifecycleOwner(),draft->{
            if(draft.saved){
                photoDraft.consumeSaved();
                ParkingFeedback.toast(requireContext(),
                        editId > 0 ? R.string.u7_feedback_updated : R.string.u7_feedback_saved,
                        Toast.LENGTH_SHORT);
                ((MainActivity)requireActivity()).navigateTo(R.id.nav_home);return;
            }
            TextView photoStatus = view.findViewById(R.id.photo_status);
            PhotoViews.bind(view.findViewById(R.id.photo_preview), photoStatus, draft.path,
                    getString(R.string.u7_save_photo_description));
            boolean showPhotoPlaceholder = draft.path == null && !draft.busy;
            int placeholderVisibility = showPhotoPlaceholder ? View.VISIBLE : View.GONE;
            view.findViewById(R.id.save_photo_box).setActivated(draft.path != null);
            view.findViewById(R.id.save_photo_empty_icon).setVisibility(placeholderVisibility);
            view.findViewById(R.id.save_photo_hint).setVisibility(placeholderVisibility);
            view.findViewById(R.id.save_photo_pending).setVisibility(draft.busy ? View.VISIBLE : View.GONE);
            if (draft.path == null) photoStatus.setVisibility(placeholderVisibility);

            TextView photoError = view.findViewById(R.id.photo_error);
            photoError.setVisibility(draft.error != null ? View.VISIBLE : View.GONE);
            photoError.setText(draft.error);
            MaterialButton pick = view.findViewById(R.id.btn_pick_photo);
            int pickLabel = draft.path == null ? R.string.u7_save_photo_pick : R.string.u7_save_photo_replace;
            pick.setText(draft.busy ? R.string.u7_save_photo_processing : pickLabel);
            boolean canChangePhotoOrSave = draft.canChange() && !loadingRecord;
            pick.setEnabled(canChangePhotoOrSave);
            view.findViewById(R.id.btn_take_photo).setEnabled(canChangePhotoOrSave);
            View remove = view.findViewById(R.id.btn_remove_photo);
            remove.setVisibility(draft.path == null ? View.GONE : View.VISIBLE);
            remove.setEnabled(canChangePhotoOrSave);
            int actionLabel = loadingRecord ? R.string.u7_save_loading : saveLabel;
            save.setText(draft.saving ? R.string.u7_save_saving : actionLabel);
            save.setEnabled(canChangePhotoOrSave);
        });
        MaterialButton gpsButton = view.findViewById(R.id.btn_capture_gps);
        gpsButton.setOnClickListener(v -> {
            if (hasLocationPermission()) requestCurrentLocation(view);
            else permissionLauncher.launch(new String[] {
                    Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION
            });
        });

        if (state != null && state.containsKey(FIX_LAT)) {
            try {
                currentFix = new GpsFix(state.getDouble(FIX_LAT), state.getDouble(FIX_LNG),
                        state.containsKey(FIX_ACC) ? state.getFloat(FIX_ACC) : null,
                        state.getLong(FIX_TIME));
                newGpsFix = state.getBoolean(FIX_NEW, false);
                updateGpsLabel(view);
            } catch (IllegalArgumentException ignored) {
                currentFix = null;
                newGpsFix = false;
            }
        }

        name.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable text) {
                if (!text.toString().trim().isEmpty()) nameLayout.setError(null);
            }
        });

        if (editId > 0) {
            if (loadingRecord) {
                save.setText(R.string.u7_save_loading);
                save.setEnabled(false);
                showSaveStatus(status, "Đang tải dữ liệu đã lưu...", R.drawable.u7_badge_loading);
                repository.getById(editId, new ParkingRepository.Callback<ParkingSpot>() {
                    @Override public void onResult(ParkingSpot item) {
                        if (!isAdded() || getView() != view) return;
                        if (item == null) {
                            showSaveStatus(status, "Vị trí không còn tồn tại.", R.drawable.u7_save_error);
                            return;
                        }
                        name.setText(item.placeName);
                        floor.setText(item.floor);
                        zone.setText(item.zone);
                        column.setText(item.columnLabel);
                        note.setText(item.note);
                        loadingRecord=false;
                        photoDraft.initialize(item.photoPath);
                        if (item.hasCoordinates() && !newGpsFix) {
                            currentFix = new GpsFix(item.latitude, item.longitude,
                                    item.accuracyMeters,
                                    item.locationCapturedAt == null ? 0 : item.locationCapturedAt);
                            updateGpsLabel(view);
                        }
                        showSaveStatus(status, "Đang sửa vị trí đã lưu trên thiết bị", R.drawable.u7_badge_empty);
                        save.setEnabled(photoDraft.current().canChange());
                    }
                    @Override public void onError(@NonNull Exception error) {
                        if (getView() == view) {
                            showSaveStatus(status, "Không tải được vị trí: " + error.getMessage(),
                                    R.drawable.u7_save_error);
                        }
                    }
                });
            }
        }

        save.setOnClickListener(v -> {
            String placeName = value(name);
            if (placeName.isEmpty()) {
                nameLayout.setError("Vui lòng nhập tên bãi đỗ");
                name.requestFocus();
                return;
            }
            nameLayout.setError(null);
            if (!photoDraft.current().canChange() || loadingRecord) return;
            photoDraft.beginSave();
            save.setEnabled(false);
            showSaveStatus(status, "Đang lưu trên thiết bị...", R.drawable.u7_badge_loading);
            ParkingRepository.Callback<Boolean> updateCallback = new ParkingRepository.Callback<Boolean>() {
                @Override public void onResult(Boolean updated) {
                    if (!Boolean.TRUE.equals(updated)) {
                        photoDraft.finishSave();
                        if(getView()!=view)return;
                        showSaveStatus(status, "Vị trí không còn tồn tại.", R.drawable.u7_save_error);
                        save.setEnabled(true);
                        return;
                    }
                    photoDraft.markSaved();
                }
                @Override public void onError(@NonNull Exception error) {
                    photoDraft.finishSave();
                    if (getView() != view) return;
                    showSaveStatus(status, "Lưu thất bại: " + error.getMessage(), R.drawable.u7_save_error);
                    save.setEnabled(true);
                }
            };
            if (editId > 0) {
                repository.updateDetails(editId, placeName, value(floor), value(zone),
                        value(column), value(note), newGpsFix ? currentFix : null,
                        photoDraft.current().changed,photoDraft.current().path,updateCallback);
            } else {
                String floorValue = value(floor);
                String zoneValue = value(zone);
                String columnValue = value(column);
                String noteValue = value(note);
                GpsFix fix = currentFix;
                PhotoDraftViewModel draft = photoDraft;
                String path = draft.current().path;
                showSaveStatus(status, "Đang kiểm tra phiên đỗ...", R.drawable.u7_badge_loading);
                controller.prepareSwitch(null, new ParkingLifecycleController.SwitchListener() {
                    @Override public void confirm(ActiveParking previous) {
                        if (getView() == view) {
                            switchDialog = ParkingDialogs.confirmSwitch(
                                    requireContext(), previous, placeName, controller);
                            switchDialog.setOnDismissListener(dialog -> switchDialog = null);
                        }
                    }
                    @Override public void write() {
                        showSaveStatus(status, "Đang lưu trên thiết bị...", R.drawable.u7_badge_loading);
                        repository.saveActive(placeName, floorValue, zoneValue, columnValue,
                                noteValue, fix, path, new ParkingRepository.Callback<Long>() {
                            @Override public void onResult(Long id) {
                                controller.switchFinished();
                                draft.markSaved();
                            }
                            @Override public void onError(@NonNull Exception error) {
                                controller.switchFinished();
                                failed("Lưu thất bại: " + error.getMessage());
                            }
                        });
                    }
                    @Override public void cancelled() {
                        draft.finishSave();
                        if (getView() == view) {
                            showSaveStatus(status, getText(R.string.u7_save_privacy), 0);
                        }
                    }
                    @Override public void failed(String message) {
                        draft.finishSave();
                        if (getView() == view) showSaveStatus(status, message, R.drawable.u7_save_error);
                    }
                });
            }
        });
    }

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED;
    }

    private void requestCurrentLocation(View view) {
        MaterialButton gpsButton = view.findViewById(R.id.btn_capture_gps);
        boolean fine = ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        showGpsStatus(view, "Đang lấy vị trí thiết bị... Có thể tiếp tục nhập thủ công.",
                R.color.u7_urban_blue, R.string.u7_save_gps_wait);
        gpsButton.setEnabled(false);
        if (pendingRequest != null) pendingRequest.cancel();
        CancellationTokenSource source = new CancellationTokenSource();
        pendingRequest = source;
        try {
            CurrentLocationRequest request = new CurrentLocationRequest.Builder()
                    .setPriority(fine ? Priority.PRIORITY_HIGH_ACCURACY : Priority.PRIORITY_BALANCED_POWER_ACCURACY)
                    .setMaxUpdateAgeMillis(5_000L)
                    .setDurationMillis(15_000L)
                    .build();
            LocationServices.getFusedLocationProviderClient(requireContext())
                    .getCurrentLocation(request, source.getToken())
                    .addOnSuccessListener(location -> {
                        if (!isAdded() || getView() != view || pendingRequest != source) return;
                        pendingRequest = null;
                        gpsButton.setEnabled(true);
                        if (location == null || !GpsFix.validCoordinates(location.getLatitude(), location.getLongitude())) {
                            showGpsStatus(view, "Chưa lấy được GPS. Bạn vẫn có thể lưu vị trí thủ công.",
                                    R.color.u7_error_red, R.string.u7_save_gps_retry);
                            return;
                        }
                        Float accuracy = location.hasAccuracy() ? location.getAccuracy() : null;
                        currentFix = new GpsFix(location.getLatitude(), location.getLongitude(),
                                accuracy, location.getTime() > 0 ? location.getTime() : System.currentTimeMillis());
                        newGpsFix = true;
                        updateGpsLabel(view);
                    })
                    .addOnFailureListener(error -> {
                        if (!isAdded() || getView() != view || pendingRequest != source) return;
                        pendingRequest = null;
                        gpsButton.setEnabled(true);
                        showGpsStatus(view, "Không thể lấy GPS. Hãy kiểm tra định vị hoặc lưu thủ công.",
                                R.color.u7_error_red, R.string.u7_save_gps_retry);
                    });
        } catch (RuntimeException error) {
            pendingRequest = null;
            gpsButton.setEnabled(true);
            showGpsStatus(view, "Không thể truy cập định vị. Vẫn có thể lưu thủ công.",
                    R.color.u7_error_red, R.string.u7_save_gps_retry);
        }
    }

    private void updateGpsLabel(View view) {
        if (currentFix == null) {
            showGpsStatus(view, getText(R.string.u7_save_gps_empty),
                    R.color.u7_urban_orange, R.string.u7_save_gps_capture);
        } else {
            String approx = ContextCompat.checkSelfPermission(requireContext(),
                    Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    ? "GPS" : "Vị trí gần đúng";
            String message = String.format(Locale.US, "%s: %.6f, %.6f%s",
                    approx, currentFix.latitude, currentFix.longitude,
                    currentFix.accuracyMeters == null ? "" :
                            String.format(Locale.US, " (±%.0f m)", currentFix.accuracyMeters));
            showGpsStatus(view, message, R.color.u7_brand_green, R.string.u7_save_gps_again);
        }
    }

    private void showGpsStatus(View view, CharSequence message, @ColorRes int dotColor,
                               @StringRes int actionLabel) {
        ((TextView) view.findViewById(R.id.gps_status)).setText(message);
        ((MaterialButton) view.findViewById(R.id.btn_capture_gps)).setText(actionLabel);
        GradientDrawable dot = (GradientDrawable)
                view.findViewById(R.id.save_gps_dot).getBackground().mutate();
        dot.setColor(ContextCompat.getColor(view.getContext(), dotColor));
    }

    private void showSaveStatus(TextView status, CharSequence message, @DrawableRes int background) {
        status.setText(message);
        status.setBackgroundResource(background);
        int color = background == R.drawable.u7_badge_loading ? R.color.u7_white
                : background == R.drawable.u7_save_error ? R.color.u7_input_error_text : R.color.u7_navy;
        status.setTextColor(ContextCompat.getColor(status.getContext(), color));
    }

    @Override public void onSaveInstanceState(@NonNull Bundle state) {
        if (currentFix != null) {
            state.putDouble(FIX_LAT, currentFix.latitude);
            state.putDouble(FIX_LNG, currentFix.longitude);
            if (currentFix.accuracyMeters != null) state.putFloat(FIX_ACC, currentFix.accuracyMeters);
            state.putLong(FIX_TIME, currentFix.capturedAt);
            state.putBoolean(FIX_NEW, newGpsFix);
        }
        super.onSaveInstanceState(state);
    }

    @Override public void onDestroyView() {
        if (lifecycle != null) {
            lifecycle.cancelSwitch();
            lifecycle.dispose();
            lifecycle = null;
        }
        if (switchDialog != null) switchDialog.dismiss();
        if (pendingRequest != null) {
            pendingRequest.cancel();
            pendingRequest = null;
        }
        super.onDestroyView();
    }

    private static String value(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString().trim();
    }
}
