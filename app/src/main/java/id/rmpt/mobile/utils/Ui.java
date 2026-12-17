package id.rmpt.mobile.utils;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import id.rmpt.mobile.R;
import id.rmpt.mobile.model.DisplayRecord;

public final class Ui {
    private Ui() {}

    public static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    /**
     * Keeps the first text field from grabbing focus and drawing a focus ring
     * before the user has interacted with the screen.
     */
    public static void clearInitialFocus(Activity activity) {
        View root = activity.findViewById(android.R.id.content);
        root.setFocusableInTouchMode(true);
        root.requestFocus();
    }

    public static int color(Context context, int colorRes) {
        return context.getColor(colorRes);
    }

    public static float sp(Context context, int dimenRes) {
        return context.getResources().getDimension(dimenRes)
                / context.getResources().getDisplayMetrics().scaledDensity;
    }

    public static GradientDrawable rounded(Context context, int color, int radiusDp, int strokeColor) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(context, radiusDp));
        if (strokeColor != 0) drawable.setStroke(dp(context, 1), strokeColor);
        return drawable;
    }

    public static TextView text(Context context, CharSequence value, float sizeSp, int color, boolean medium) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(sizeSp);
        view.setTextColor(color);
        view.setTypeface(medium
                ? Typeface.create("sans-serif-medium", Typeface.NORMAL)
                : Typeface.create("sans-serif", Typeface.NORMAL));
        return view;
    }

    public static TextView styledText(Context context, int styleRes) {
        return new TextView(context, null, 0, styleRes);
    }

    public static Button button(Context context, String label, int styleRes) {
        Button button = new Button(context, null, 0, styleRes);
        button.setText(label);
        return button;
    }

    public static Button primaryButton(Context context, String label) {
        return button(context, label, R.style.RMPT_Button_Primary);
    }

    public static Button secondaryButton(Context context, String label) {
        return button(context, label, R.style.RMPT_Button_Secondary);
    }

    public static Button dangerButton(Context context, String label) {
        return button(context, label, R.style.RMPT_Button_Danger);
    }

    public static LinearLayout vertical(Context context) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    public static LinearLayout horizontal(Context context) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER_VERTICAL);
        return layout;
    }

    public static LinearLayout.LayoutParams lp(Context context, int width, int height) {
        return new LinearLayout.LayoutParams(
                width < 0 ? width : dp(context, width),
                height < 0 ? height : dp(context, height));
    }

    public static TextView badge(Context context, String label, int tone) {
        if (label == null || label.trim().isEmpty()) return null;
        TextView badge = new TextView(context, null, 0, R.style.RMPT_Badge);
        badge.setText(label);
        badge.setTextColor(badgeTextColor(context, tone));
        badge.setBackgroundResource(badgeBackground(tone));
        badge.setGravity(Gravity.CENTER);
        return badge;
    }

    public static int badgeTextColor(Context context, int tone) {
        switch (tone) {
            case DisplayRecord.TONE_GREEN:
                return color(context, R.color.rmpt_success);
            case DisplayRecord.TONE_AMBER:
                return color(context, R.color.rmpt_warning);
            case DisplayRecord.TONE_RED:
                return color(context, R.color.rmpt_error);
            case DisplayRecord.TONE_BLUE:
                return color(context, R.color.rmpt_info);
            default:
                return color(context, R.color.rmpt_text_secondary);
        }
    }

    public static int badgeBackground(int tone) {
        switch (tone) {
            case DisplayRecord.TONE_GREEN:
                return R.drawable.bg_badge_green;
            case DisplayRecord.TONE_AMBER:
                return R.drawable.bg_badge_amber;
            case DisplayRecord.TONE_RED:
                return R.drawable.bg_badge_red;
            case DisplayRecord.TONE_BLUE:
                return R.drawable.bg_badge_blue;
            default:
                return R.drawable.bg_badge_neutral;
        }
    }

    public static View divider(Context context) {
        View divider = new View(context);
        divider.setBackgroundColor(color(context, R.color.rmpt_divider));
        divider.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(context, 1))));
        return divider;
    }

    public static void showFieldError(View field, TextView errorView, String message) {
        field.setBackgroundResource(R.drawable.bg_input_error);
        errorView.setText(message);
        errorView.setVisibility(View.VISIBLE);
    }

    public static void clearFieldError(View field, TextView errorView) {
        field.setBackgroundResource(R.drawable.bg_input);
        errorView.setText("");
        errorView.setVisibility(View.GONE);
    }

    public static void updatePasswordVisibility(Context context, EditText input, ImageButton toggle, boolean visible) {
        int selection = input.getSelectionEnd();
        input.setInputType(visible
                ? android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                : android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        input.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        input.setSelection(Math.max(0, Math.min(selection, input.getText().length())));
        toggle.setImageResource(visible ? R.drawable.ic_eye_off : R.drawable.ic_eye);
        toggle.setContentDescription(context.getString(
                visible ? R.string.login_hide_password : R.string.login_show_password));
    }

    public static void confirm(Context context, String title, String message,
                               String confirmLabel, boolean destructive, final Runnable onConfirm) {
        final Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_confirm);
        dialog.setCanceledOnTouchOutside(true);

        TextView titleView = dialog.findViewById(R.id.tvDialogTitle);
        TextView messageView = dialog.findViewById(R.id.tvDialogMessage);
        Button cancel = dialog.findViewById(R.id.btnDialogCancel);
        Button confirm = dialog.findViewById(R.id.btnDialogConfirm);

        titleView.setText(title);
        messageView.setText(message);
        confirm.setText(confirmLabel);
        if (destructive) {
            confirm.setBackgroundResource(R.drawable.bg_button_danger);
            confirm.setTextColor(color(context, R.color.rmpt_error));
        }

        cancel.setOnClickListener(v -> dialog.dismiss());
        confirm.setOnClickListener(v -> {
            dialog.dismiss();
            onConfirm.run();
        });

        showPreparedDialog(context, dialog, 0.90);
    }

    public static void showPreparedDialog(Context context, Dialog dialog, double widthFraction) {
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setDimAmount(0.35f);
            window.setGravity(Gravity.CENTER);
        }
        dialog.show();
        if (window != null) {
            window.setLayout(
                    (int) (context.getResources().getDisplayMetrics().widthPixels * widthFraction),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    public static void toast(Context context, String message) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }
}
