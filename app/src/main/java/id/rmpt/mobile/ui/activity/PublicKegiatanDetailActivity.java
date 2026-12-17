package id.rmpt.mobile.ui.activity;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import id.rmpt.mobile.R;
import id.rmpt.mobile.data.DatabaseHelper;
import id.rmpt.mobile.model.PublicActivity;
import id.rmpt.mobile.utils.DateFormats;

/** Detail kegiatan publik; hanya membaca kegiatan yang sudah dipublikasikan. */
public class PublicKegiatanDetailActivity extends Activity {
    public static final String EXTRA_ACTIVITY_ID = "public_activity_id";
    private static final String TAG = "PublicKegiatanDetail";

    private DatabaseHelper database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_public_kegiatan_detail);
        database = new DatabaseHelper(this);

        findViewById(R.id.btnPublicDetailBack).setOnClickListener(view -> finish());
        findViewById(R.id.btnPublicDetailNotFoundBack).setOnClickListener(view -> finish());

        long activityId = getIntent().getLongExtra(EXTRA_ACTIVITY_ID, 0L);
        if (activityId <= 0) {
            showNotFound();
            return;
        }

        try {
            PublicActivity activity = database.getPublicActivity(activityId);
            if (activity == null) {
                showNotFound();
            } else {
                bind(activity);
            }
        } catch (Exception exception) {
            Log.e(TAG, "Gagal memuat detail kegiatan publik", exception);
            showNotFound();
        }
    }

    private void bind(PublicActivity activity) {
        findViewById(R.id.publicDetailScroll).setVisibility(View.VISIBLE);
        findViewById(R.id.publicDetailNotFound).setVisibility(View.GONE);

        ((TextView) findViewById(R.id.tvPublicDetailType)).setText(activity.jenis);
        ((TextView) findViewById(R.id.tvPublicDetailName)).setText(activity.nama);
        ((TextView) findViewById(R.id.tvPublicDetailMeta)).setText(getString(
                R.string.public_item_meta,
                DateFormats.longDate(activity.tanggal),
                DateFormats.time(activity.waktu)));

        View locationRow = findViewById(R.id.rowPublicDetailLocation);
        TextView location = findViewById(R.id.tvPublicDetailLocation);
        if (activity.lokasi.isEmpty()) {
            locationRow.setVisibility(View.GONE);
        } else {
            location.setText(activity.lokasi);
            locationRow.setVisibility(View.VISIBLE);
        }

        View hostRow = findViewById(R.id.rowPublicDetailHost);
        TextView host = findViewById(R.id.tvPublicDetailHost);
        if (activity.tuanRumah.isEmpty()) {
            hostRow.setVisibility(View.GONE);
        } else {
            host.setText(activity.tuanRumah);
            hostRow.setVisibility(View.VISIBLE);
        }

        TextView description = findViewById(R.id.tvPublicDetailDescription);
        description.setText(activity.keterangan.isEmpty()
                ? getString(R.string.public_detail_no_description) : activity.keterangan);

        View resultSection = findViewById(R.id.publicDetailResultSection);
        if (activity.reportPublic && !activity.hasilKegiatan.isEmpty()) {
            ((TextView) findViewById(R.id.tvPublicDetailResult))
                    .setText(activity.hasilKegiatan);
            resultSection.setVisibility(View.VISIBLE);
        } else {
            resultSection.setVisibility(View.GONE);
        }
    }

    private void showNotFound() {
        findViewById(R.id.publicDetailScroll).setVisibility(View.GONE);
        findViewById(R.id.publicDetailNotFound).setVisibility(View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        if (database != null) database.close();
        super.onDestroy();
    }
}
