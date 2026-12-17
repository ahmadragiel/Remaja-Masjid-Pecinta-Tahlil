package id.rmpt.mobile.ui.activity;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import id.rmpt.mobile.ui.fragment.HomeFragment;
import id.rmpt.mobile.ui.fragment.ProfileFragment;
import id.rmpt.mobile.utils.SessionManager;
import id.rmpt.mobile.utils.Ui;
import id.rmpt.mobile.R;

/**
 * Activity host untuk HomeFragment dan ProfileFragment. Perpindahan memakai
 * replace agar tumpukan fragment tetap terkendali.
 */
public class MainActivity extends FragmentActivity {
    private static final String TAG_HOME = "fragment_home";
    private static final String TAG_PROFILE = "fragment_profile";

    private ImageView navHomeIcon;
    private ImageView navProfileIcon;
    private TextView navHomeLabel;
    private TextView navProfileLabel;
    private android.view.View navHomeIndicator;
    private android.view.View navProfileIndicator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!SessionManager.isLoggedIn(this)) {
            startActivity(new Intent(this, PublicMainActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_main);

        navHomeIcon = findViewById(R.id.ivNavHome);
        navProfileIcon = findViewById(R.id.ivNavProfile);
        navHomeLabel = findViewById(R.id.tvNavHome);
        navProfileLabel = findViewById(R.id.tvNavProfile);
        navHomeIndicator = findViewById(R.id.indicatorHome);
        navProfileIndicator = findViewById(R.id.indicatorProfile);

        findViewById(R.id.navHome).setOnClickListener(view -> showScreen(TAG_HOME));
        findViewById(R.id.navProfile).setOnClickListener(view -> showScreen(TAG_PROFILE));

        FragmentManager manager = getSupportFragmentManager();
        Fragment current = manager.findFragmentById(R.id.fragmentContainer);
        if (current == null) {
            showScreen(TAG_HOME);
        } else {
            updateNavigation(current.getTag());
        }
    }

    private void showScreen(String tag) {
        FragmentManager manager = getSupportFragmentManager();
        Fragment current = manager.findFragmentById(R.id.fragmentContainer);
        if (current != null && tag.equals(current.getTag())) {
            updateNavigation(tag);
            return;
        }

        Fragment target = TAG_PROFILE.equals(tag) ? new ProfileFragment() : new HomeFragment();
        FragmentTransaction transaction = manager.beginTransaction();
        transaction.replace(R.id.fragmentContainer, target, tag);
        transaction.commit();
        updateNavigation(tag);
    }

    private void updateNavigation(String tag) {
        boolean home = !TAG_PROFILE.equals(tag);
        int active = Ui.color(this, R.color.rmpt_green);
        int inactive = Ui.color(this, R.color.rmpt_text_secondary);

        navHomeIcon.setImageTintList(ColorStateList.valueOf(home ? active : inactive));
        navProfileIcon.setImageTintList(ColorStateList.valueOf(home ? inactive : active));
        navHomeLabel.setTextColor(home ? active : inactive);
        navProfileLabel.setTextColor(home ? inactive : active);
        navHomeIndicator.setVisibility(home ? android.view.View.VISIBLE : android.view.View.INVISIBLE);
        navProfileIndicator.setVisibility(home ? android.view.View.INVISIBLE : android.view.View.VISIBLE);
    }

    public void openModuleList(String moduleKey) {
        Intent intent = new Intent(this, ModuleListActivity.class);
        intent.putExtra(DetailDataActivity.EXTRA_MODULE, moduleKey);
        startActivity(intent);
    }

    public void openRecordForm(String moduleKey) {
        Intent intent = new Intent(this, RecordFormActivity.class);
        intent.putExtra(DetailDataActivity.EXTRA_MODULE, moduleKey);
        intent.putExtra(DetailDataActivity.EXTRA_RECORD_ID, 0L);
        startActivity(intent);
    }

    public void openDetail(String moduleKey, long recordId) {
        Intent intent = new Intent(this, DetailDataActivity.class);
        intent.putExtra(DetailDataActivity.EXTRA_MODULE, moduleKey);
        intent.putExtra(DetailDataActivity.EXTRA_RECORD_ID, recordId);
        startActivity(intent);
    }

    public void logout() {
        SessionManager.logout(this);
        Intent intent = new Intent(this, PublicMainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);
        if (current != null && TAG_PROFILE.equals(current.getTag())) {
            showScreen(TAG_HOME);
            return;
        }
        super.onBackPressed();
    }
}
