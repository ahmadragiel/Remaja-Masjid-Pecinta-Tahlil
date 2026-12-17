package id.rmpt.mobile.ui.activity;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import id.rmpt.mobile.R;
import id.rmpt.mobile.data.DatabaseHelper;
import id.rmpt.mobile.utils.Ui;

/**
 * Pemulihan kata sandi lokal sesuai alur "Lupa Kata Sandi" pada materi
 * Pertemuan 7 dan daftar fitur minimal Pertemuan 13.
 */
public class LupaKataSandiActivity extends Activity {
    public static final String EXTRA_USERNAME = "username";
    private static final String TAG = "LupaKataSandi";
    private static final int MIN_PASSWORD_LENGTH = 6;

    private DatabaseHelper database;
    private EditText usernameInput;
    private EditText newPasswordInput;
    private EditText confirmPasswordInput;
    private TextView usernameError;
    private TextView newPasswordError;
    private TextView confirmPasswordError;
    private TextView resetError;
    private Button resetButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lupa_kata_sandi);
        database = new DatabaseHelper(this);

        usernameInput = findViewById(R.id.etResetUsername);
        newPasswordInput = findViewById(R.id.etNewPassword);
        confirmPasswordInput = findViewById(R.id.etConfirmPassword);
        usernameError = findViewById(R.id.tvResetUsernameError);
        newPasswordError = findViewById(R.id.tvNewPasswordError);
        confirmPasswordError = findViewById(R.id.tvConfirmPasswordError);
        resetError = findViewById(R.id.tvResetError);
        resetButton = findViewById(R.id.btnResetPassword);

        String username = getIntent().getStringExtra(EXTRA_USERNAME);
        if (username != null) usernameInput.setText(username);

        usernameInput.addTextChangedListener(clearErrors());
        newPasswordInput.addTextChangedListener(clearErrors());
        confirmPasswordInput.addTextChangedListener(clearErrors());
        usernameInput.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_NEXT) {
                newPasswordInput.requestFocus();
                return true;
            }
            return false;
        });
        newPasswordInput.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_NEXT) {
                confirmPasswordInput.requestFocus();
                return true;
            }
            return false;
        });
        confirmPasswordInput.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                resetButton.performClick();
                return true;
            }
            return false;
        });

        findViewById(R.id.btnResetBack).setOnClickListener(view -> finish());
        findViewById(R.id.btnBackToLogin).setOnClickListener(view -> finish());
        resetButton.setOnClickListener(view -> attemptReset());
        Ui.clearInitialFocus(this);
    }

    private TextWatcher clearErrors() {
        return new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                resetError.setVisibility(View.GONE);
                if (usernameError.getVisibility() == View.VISIBLE) {
                    Ui.clearFieldError(usernameInput, usernameError);
                }
                if (newPasswordError.getVisibility() == View.VISIBLE) {
                    Ui.clearFieldError(newPasswordInput, newPasswordError);
                }
                if (confirmPasswordError.getVisibility() == View.VISIBLE) {
                    Ui.clearFieldError(confirmPasswordInput, confirmPasswordError);
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        };
    }

    private void attemptReset() {
        String username = usernameInput.getText().toString().trim();
        String newPassword = newPasswordInput.getText().toString();
        String confirmation = confirmPasswordInput.getText().toString();
        boolean valid = true;

        if (username.isEmpty()) {
            Ui.showFieldError(usernameInput, usernameError, getString(R.string.forgot_username_required));
            valid = false;
        } else if (!database.userExists(username)) {
            Ui.showFieldError(usernameInput, usernameError, getString(R.string.forgot_username_not_found));
            valid = false;
        } else {
            Ui.clearFieldError(usernameInput, usernameError);
        }

        if (newPassword.isEmpty()) {
            Ui.showFieldError(newPasswordInput, newPasswordError, getString(R.string.forgot_new_required));
            valid = false;
        } else if (newPassword.length() < MIN_PASSWORD_LENGTH) {
            Ui.showFieldError(newPasswordInput, newPasswordError, getString(R.string.forgot_password_short));
            valid = false;
        } else {
            Ui.clearFieldError(newPasswordInput, newPasswordError);
        }

        if (confirmation.isEmpty()) {
            Ui.showFieldError(confirmPasswordInput, confirmPasswordError,
                    getString(R.string.forgot_confirm_required));
            valid = false;
        } else if (!confirmation.equals(newPassword)) {
            Ui.showFieldError(confirmPasswordInput, confirmPasswordError,
                    getString(R.string.forgot_password_mismatch));
            valid = false;
        } else {
            Ui.clearFieldError(confirmPasswordInput, confirmPasswordError);
        }

        resetError.setVisibility(View.GONE);
        if (!valid) {
            if (username.isEmpty() || usernameError.getVisibility() == View.VISIBLE) {
                usernameInput.requestFocus();
            } else if (newPasswordError.getVisibility() == View.VISIBLE) {
                newPasswordInput.requestFocus();
            } else {
                confirmPasswordInput.requestFocus();
            }
            return;
        }

        hideKeyboard();
        setLoading(true);
        resetButton.post(() -> {
            try {
                if (database.resetPassword(username, newPassword)) {
                    Ui.toast(this, getString(R.string.forgot_success));
                    finish();
                } else {
                    setLoading(false);
                    showResetError(getString(R.string.forgot_failed));
                }
            } catch (Exception exception) {
                Log.e(TAG, "Reset password failed", exception);
                setLoading(false);
                showResetError(getString(R.string.forgot_failed));
            }
        });
    }

    private void showResetError(String message) {
        resetError.setText(message);
        resetError.setVisibility(View.VISIBLE);
    }

    private void setLoading(boolean loading) {
        resetButton.setEnabled(!loading);
        resetButton.setText(loading ? getString(R.string.login_checking)
                : getString(R.string.action_reset_password));
        usernameInput.setEnabled(!loading);
        newPasswordInput.setEnabled(!loading);
        confirmPasswordInput.setEnabled(!loading);
    }

    private void hideKeyboard() {
        View focus = getCurrentFocus();
        if (focus == null) return;
        InputMethodManager manager = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (manager != null) manager.hideSoftInputFromWindow(focus.getWindowToken(), 0);
    }

    @Override
    protected void onDestroy() {
        if (database != null) database.close();
        super.onDestroy();
    }
}
