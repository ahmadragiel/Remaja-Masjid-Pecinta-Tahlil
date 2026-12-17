package id.rmpt.mobile.ui.activity;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import id.rmpt.mobile.R;
import id.rmpt.mobile.ui.fragment.PublicHomeFragment;
import id.rmpt.mobile.ui.fragment.PublicJadwalFragment;
import id.rmpt.mobile.ui.fragment.PublicKegiatanFragment;
import id.rmpt.mobile.ui.fragment.PublicLaporanFragment;
import id.rmpt.mobile.ui.fragment.PublicStrukturFragment;
import id.rmpt.mobile.utils.Ui;

/**
 * Host lima halaman warga. Tidak ada pemeriksaan sesi di sini karena seluruh
 * halaman bersifat baca-saja dan terbuka untuk publik.
 */
public class PublicMainActivity extends FragmentActivity {
    public static final int TAB_HOME = 0;
    public static final int TAB_KEGIATAN = 1;
    public static final int TAB_JADWAL = 2;
    public static final int TAB_LAPORAN = 3;
    public static final int TAB_STRUKTUR = 4;

    private static final String TAG_HOME = "public_home";
    private static final String TAG_KEGIATAN = "public_kegiatan";
    private static final String TAG_JADWAL = "public_jadwal";
    private static final String TAG_LAPORAN = "public_laporan";
    private static final String TAG_STRUKTUR = "public_struktur";

    private static final String[] TAGS = {
            TAG_HOME, TAG_KEGIATAN, TAG_JADWAL, TAG_LAPORAN, TAG_STRUKTUR
    };

    private static final int[] NAV_IDS = {
            R.id.navPublicHome, R.id.navPublicKegiatan, R.id.navPublicJadwal,
            R.id.navPublicLaporan, R.id.navPublicStruktur
    };

    private static final int[] ICON_IDS = {
            R.id.ivNavPublicHome, R.id.ivNavPublicKegiatan, R.id.ivNavPublicJadwal,
            R.id.ivNavPublicLaporan, R.id.ivNavPublicStruktur
    };

    private static final int[] LABEL_IDS = {
            R.id.tvNavPublicHome, R.id.tvNavPublicKegiatan, R.id.tvNavPublicJadwal,
            R.id.tvNavPublicLaporan, R.id.tvNavPublicStruktur
    };

    private static final int[] INDICATOR_IDS = {
            R.id.indicatorPublicHome, R.id.indicatorPublicKegiatan, R.id.indicatorPublicJadwal,
            R.id.indicatorPublicLaporan, R.id.indicatorPublicStruktur
    };

    private int currentTab = TAB_HOME;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_public_main);

        for (int index = 0; index < NAV_IDS.length; index++) {
            final int tab = index;
            findViewById(NAV_IDS[index]).setOnClickListener(view -> openTab(tab));
        }

        Fragment current = getSupportFragmentManager()
                .findFragmentById(R.id.publicFragmentContainer);
        if (current == null) {
            showScreen(TAB_HOME);
        } else {
            int index = indexOfTag(current.getTag());
            currentTab = index >= 0 ? index : TAB_HOME;
            updateNavigation(currentTab);
        }
    }

    public void openTab(int tab) {
        showScreen(tab);
    }

    private void showScreen(int tab) {
        if (tab < 0 || tab >= TAGS.length) tab = TAB_HOME;

        FragmentManager manager = getSupportFragmentManager();
        Fragment current = manager.findFragmentById(R.id.publicFragmentContainer);
        if (current != null && TAGS[tab].equals(current.getTag())) {
            currentTab = tab;
            updateNavigation(tab);
            return;
        }

        Fragment target = createFragment(tab);
        FragmentTransaction transaction = manager.beginTransaction();
        transaction.replace(R.id.publicFragmentContainer, target, TAGS[tab]);
        transaction.commit();
        currentTab = tab;
        updateNavigation(tab);
    }

    private Fragment createFragment(int tab) {
        switch (tab) {
            case TAB_KEGIATAN:
                return new PublicKegiatanFragment();
            case TAB_JADWAL:
                return new PublicJadwalFragment();
            case TAB_LAPORAN:
                return new PublicLaporanFragment();
            case TAB_STRUKTUR:
                return new PublicStrukturFragment();
            case TAB_HOME:
            default:
                return new PublicHomeFragment();
        }
    }

    private int indexOfTag(String tag) {
        if (tag == null) return -1;
        for (int index = 0; index < TAGS.length; index++) {
            if (TAGS[index].equals(tag)) return index;
        }
        return -1;
    }

    private void updateNavigation(int selected) {
        int active = Ui.color(this, R.color.rmpt_green);
        int inactive = Ui.color(this, R.color.rmpt_text_secondary);

        for (int index = 0; index < NAV_IDS.length; index++) {
            boolean isActive = index == selected;
            ((ImageView) findViewById(ICON_IDS[index]))
                    .setImageTintList(ColorStateList.valueOf(isActive ? active : inactive));
            ((TextView) findViewById(LABEL_IDS[index]))
                    .setTextColor(isActive ? active : inactive);
            findViewById(INDICATOR_IDS[index])
                    .setVisibility(isActive ? View.VISIBLE : View.INVISIBLE);
        }
    }

    @Override
    public void onBackPressed() {
        if (currentTab != TAB_HOME) {
            openTab(TAB_HOME);
            return;
        }
        super.onBackPressed();
    }
}
