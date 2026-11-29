package com.tranquochuy.parkpin.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import com.google.android.material.button.MaterialButton;
import com.tranquochuy.parkpin.R;
import com.tranquochuy.parkpin.data.ActiveParking;

final class ParkingDialogs {
    private ParkingDialogs() {}

    static AlertDialog confirmDelete(Context context, String name, Runnable delete) {
        return confirm(context, name, context.getText(R.string.u7_dialog_delete_message), Action.DELETE,
                null, delete);
    }

    static AlertDialog confirmEnd(Context context, String name, Runnable end) {
        return confirm(context, name, context.getText(R.string.u7_dialog_end_message), Action.END,
                null, end);
    }

    static AlertDialog confirmSwitch(Context context, ActiveParking previous, String target,
                                     ParkingLifecycleController controller) {
        return confirm(context, target, context.getString(R.string.u7_dialog_switch_message,
                        previous.spot.placeName), Action.SWITCH, controller::cancelSwitch,
                controller::approveSwitch);
    }

    private static AlertDialog confirm(Context context, String name, CharSequence message, Action action,
                                       @Nullable Runnable cancel, Runnable positive) {
        View content = LayoutInflater.from(context).inflate(R.layout.dialog_parking_confirmation, null);
        TextView title = content.findViewById(R.id.parking_dialog_title);
        title.setText(action.title);
        ViewCompat.setAccessibilityHeading(title, true);
        ViewCompat.setAccessibilityPaneTitle(content, title.getText());
        content.findViewById(R.id.parking_dialog_header).setBackgroundColor(context.getColor(action.header));
        int textColor = context.getColor(action == Action.DELETE ? R.color.u7_white : R.color.u7_navy);
        title.setTextColor(textColor);
        ImageView icon = content.findViewById(R.id.parking_dialog_icon);
        icon.setImageResource(action.icon);
        icon.setColorFilter(textColor);
        content.<TextView>findViewById(R.id.parking_dialog_message).setText(message);
        content.<TextView>findViewById(R.id.parking_dialog_record).setText(name);

        MaterialButton negative = content.findViewById(R.id.parking_dialog_cancel);
        MaterialButton confirm = content.findViewById(R.id.parking_dialog_confirm);
        confirm.setText(action.label);
        if (action == Action.DELETE) {
            confirm.setBackgroundResource(R.drawable.u7_button_danger);
            confirm.setTextColor(ContextCompat.getColorStateList(context, R.color.u7_danger_button_text));
        }
        AlertDialog dialog = new AlertDialog.Builder(context).setView(content).create();
        if (cancel != null) dialog.setOnCancelListener(ignored -> cancel.run());
        negative.setOnClickListener(v -> {
            if (cancel != null) cancel.run();
            dialog.dismiss();
        });
        confirm.setOnClickListener(v -> {
            confirm.setEnabled(false);
            positive.run();
            dialog.dismiss();
        });
        dialog.show();
        android.view.Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            float density = context.getResources().getDisplayMetrics().density;
            int width = context.getResources().getDisplayMetrics().widthPixels;
            window.setLayout(Math.min(width - Math.round(32 * density), Math.round(360 * density)),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        negative.requestFocus();
        return dialog;
    }

    private enum Action {
        DELETE(R.string.u7_dialog_delete_title, R.string.u7_dialog_delete,
                R.color.u7_error_red, R.drawable.u7_ic_delete),
        END(R.string.u7_dialog_end_title, R.string.u7_dialog_end,
                R.color.u7_brand_green, R.drawable.u7_ic_check),
        SWITCH(R.string.u7_dialog_switch_title, R.string.u7_dialog_switch,
                R.color.u7_traffic_yellow, R.drawable.u7_ic_info);

        final int title;
        final int label;
        final int header;
        final int icon;

        Action(int title, int label, int header, int icon) {
            this.title = title;
            this.label = label;
            this.header = header;
            this.icon = icon;
        }
    }
}
