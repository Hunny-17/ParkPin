package com.tranquochuy.parkpin.ui;

import android.content.Context;
import androidx.appcompat.app.AlertDialog;
import com.tranquochuy.parkpin.data.ActiveParking;

final class ParkingDialogs {
    private ParkingDialogs() {}

    static AlertDialog confirmSwitch(Context context, ActiveParking previous, String target,
                                     ParkingLifecycleController controller) {
        return new AlertDialog.Builder(context)
                .setTitle("Chuyển phiên đỗ?")
                .setMessage("Kết thúc phiên tại " + previous.spot.placeName
                        + " và bắt đầu phiên tại " + target + ". Lịch sử phiên cũ vẫn được lưu.")
                .setNegativeButton("Hủy", (dialog, which) -> controller.cancelSwitch())
                .setPositiveButton("Chuyển phiên", (dialog, which) -> controller.approveSwitch())
                .setOnCancelListener(dialog -> controller.cancelSwitch())
                .show();
    }
}
