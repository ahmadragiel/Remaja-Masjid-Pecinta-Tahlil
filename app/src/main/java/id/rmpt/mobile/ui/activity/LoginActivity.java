package id.rmpt.mobile.ui.activity;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import id.rmpt.mobile.utils.SessionManager;
import id.rmpt.mobile.utils.Ui;
import id.rmpt.mobile.R;
import id.rmpt.mobile.data.DatabaseHelper;

public class LoginActivity extends Activity {
    private static final String TAG = "LoginActivity";

    private DatabaseHelper database;
    private EditText usernameInput;
    private EditText passwordInput;
    private TextView usernameError;
    private TextView passwordError;
    private TextView loginError;
    private Button loginButton;
    private boolean passwordVisible;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        database = new DatabaseHelper(this);

        usernameInput = findViewById(R.id.etUsername);
        passwordInput = findViewById(R.id.etPassword);
        usernameError = findViewById(R.id.tvUsernameError);
        passwordError = findViewById(R.id.tvPasswordError);
        loginError = findViewById(R.id.tvLoginError);
        loginButton = findViewById(R.id.btnLogin);
        ImageButton togglePassword = findViewById(R.id.btnTogglePassword);

        usernameInput.addTextChangedListener(clearErrorOnType(usernameInput, usernameError));
        passwordInput.addTextChangedListener(clearErrorOnType(passwordInput, passwordError));
        usernameInput.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_NEXT) {
                passwordInput.requestFocus();
                return true;
            }
            return false;
        });
        passwordInput.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                loginButton.performClick();
                return true;
            }
            return false;
        });
        togglePassword.setOnClickListener(view -> {
            passwordVisible = !passwordVisible;
            Ui.updatePasswordVisibility(this, passwordInput, togglePassword, passwordVisible);
        });
        loginButton.setOnClickListener(view -> attemptLogin());
        findViewById(R.id.tvForgotPassword).setOnClickListener(view -> {
            Intent intent = new Intent(this, LupaKataSandiActivity.class);
            intent.putExtra(LupaKataSandiActivity.EXTRA_USERNAME,
                    usernameInput.getText().toString().trim());
            startActivity(intent);
        });
        findViewById(R.id.tvBackToPublic).setOnClickListener(view -> finish());
        Ui.clearInitialFocus(this);
    }

    private TextWatcher clearErrorOnType(final EditText input, final TextView errorView) {
        return new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (errorView.getVisibility() == View.VISIBLE) {
                    Ui.clearFieldError(input, errorView);
                }
                loginError.setVisibility(View.GONE);
            }
            @Override public void afterTextChanged(Editable s) {}
        };
    }

    private void attemptLogin() {
        String username = usernameInput.getText().toString().trim();
        String password = passwordInput.getText().toString();
        boolean valid = true;

        if (username.isEmpty()) {
            Ui.showFieldError(usernameInput, usernameError, getString(R.string.login_required_user));
            valid = false;
        } else {
            Ui.clearFieldError(usernameInput, usernameError);
        }
        if (password.isEmpty()) {
            Ui.showFieldError(passwordInput, passwordError, getString(R.string.login_required_password));
            valid = false;
        } else {
            Ui.clearFieldError(passwordInput, passwordError);
        }
        loginError.setVisibility(View.GONE);
        if (!valid) {
            if (username.isEmpty()) usernameInput.requestFocus();
            else passwordInput.requestFocus();
            return;
        }

        setLoading(true);
        loginButton.post(() -> {
            try {
                if (database.checkLogin(username, password)) {
                    SessionManager.login(this, username, database.getUserName(username));
                    startActivity(new Intent(this, MainActivity.class));
                    finish();
                } else {
                    setLoading(false);
                    passwordInput.setText("");
                    loginError.setText(getString(R.string.login_failed));
                    loginError.setVisibility(View.VISIBLE);
                    passwordInput.requestFocus();
                }
            } catch (Exception exception) {
                Log.e(TAG, "Login check failed", exception);
                setLoading(false);
                loginError.setText("Akun tidak dapat diperiksa. Silakan coba lagi.");
                loginError.setVisibility(View.VISIBLE);
            }
        });
    }

    private void setLoading(boolean loading) {
        loginButton.setEnabled(!loading);
        loginButton.setText(loading ? getString(R.string.login_checking) : getString(R.string.login_button));
        usernameInput.setEnabled(!loading);
        passwordInput.setEnabled(!loading);
    }

    @Override
    protected void onDestroy() {
        if (database != null) database.close();
        super.onDestroy();
    }
}
