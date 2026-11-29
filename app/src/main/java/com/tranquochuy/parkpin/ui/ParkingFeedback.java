package com.tranquochuy.parkpin.ui;

import android.content.Context;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.StringRes;
import com.google.android.material.snackbar.Snackbar;
import com.tranquochuy.parkpin.R;

final class ParkingFeedback {
    private ParkingFeedback() {}

    static void toast(Context context, @StringRes int message, int duration) {
        toast(context, context.getText(message), duration);
    }

    static void toast(Context context, CharSequence message, int duration) {
        // The Activity's Material inflater can crash the system Toast on API 24.
        Toast.makeText(context.getApplicationContext(), message, duration).show();
    }

    static Snackbar historySuccess(View root, @StringRes int message) {
        Snackbar bar = Snackbar.make(root, message, Snackbar.LENGTH_LONG)
                .setAnchorView(R.id.bottom_nav)
                .setAnimationMode(Snackbar.ANIMATION_MODE_FADE)
                .setTextColor(root.getContext().getColor(R.color.u7_navy))
                .setActionTextColor(root.getContext().getColor(R.color.u7_navy))
                .setAction(R.string.u7_feedback_dismiss, view -> {});
        bar.setAnchorViewLayoutListenerEnabled(true);
        bar.getView().setBackgroundTintList(null);
        bar.getView().setBackgroundResource(R.drawable.u7_feedback_success);
        TextView text = bar.getView().findViewById(com.google.android.material.R.id.snackbar_text);
        text.setMaxLines(Integer.MAX_VALUE);
        text.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.u7_ic_check, 0, 0, 0);
        text.setCompoundDrawablePadding(Math.round(8 * root.getResources().getDisplayMetrics().density));
        return bar;
    }
}
