package id.rmpt.mobile.ui.activity;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TableLayout;
import android.widget.TextView;

import id.rmpt.mobile.utils.RecordDisplay;
import id.rmpt.mobile.utils.Ui;
import id.rmpt.mobile.R;
import id.rmpt.mobile.data.DatabaseHelper;
import id.rmpt.mobile.model.FieldSpec;
import id.rmpt.mobile.model.ModuleSpec;

/**
 * Retrieve specific data: activity ini hanya menerima module_key dan record_id,
 * lalu mengambil satu baris dari SQLite berdasarkan ID tersebut.
 */
public class DetailDataActivity extends Activity {
    public static final String EXTRA_MODULE = "module_key";
    public static final String EXTRA_RECORD_ID = "record_id";

    private DatabaseHelper database;
    private ModuleSpec module;
    private long recordId;
    private ContentValues values;

    private View detailScroll;
    private View detailActions;
    private View missingState;
    private ImageButton shareButton;
    private TextView titleView;
    private TextView subtitleView;
    private TextView idView;
    private TextView moduleView;
    private TableLayout fieldsTable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_data);

        String moduleKey = getIntent().getStringExtra(EXTRA_MODULE);
        if (moduleKey == null) moduleKey = getIntent().getStringExtra("module");
        module = ModuleSpec.find(moduleKey == null ? "" : moduleKey);
        recordId = getIntent().getLongExtra(EXTRA_RECORD_ID, 0);
        if (module == null || recordId <= 0) {
            Ui.toast(this, getString(R.string.record_not_found));
            finish();
            return;
        }

        database = new DatabaseHelper(this);
        detailScroll = findViewById(R.id.detailScroll);
        detailActions = findViewById(R.id.detailActions);
        missingState = findViewById(R.id.detailMissingState);
        shareButton = findViewById(R.id.btnDetailShare);
        titleView = findViewById(R.id.tvDetailTitle);
        subtitleView = findViewById(R.id.tvDetailSubtitle);
        idView = findViewById(R.id.tvDetailId);
        moduleView = findViewById(R.id.tvDetailModule);
        fieldsTable = findViewById(R.id.detailFieldsTable);

        moduleView.setText(module.title);
        subtitleView.setText(module.description);
        findViewById(R.id.btnDetailBack).setOnClickListener(view -> finish());
        findViewById(R.id.btnMissingBack).setOnClickListener(view -> finish());
        findViewById(R.id.btnDetailEdit).setOnClickListener(view -> openForm());
        findViewById(R.id.btnDetailDelete).setOnClickListener(view -> confirmDelete());
        shareButton.setOnClickListener(view -> shareRecord());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (database != null) loadRecord();
    }

    private void loadRecord() {
        try {
            values = database.getRecord(module.key, recordId);
        } catch (Exception exception) {
            values = null;
            Ui.toast(this, "Data gagal dimuat. Silakan coba lagi.");
        }
        if (values == null) {
            showMissingState();
            return;
        }

        detailScroll.setVisibility(View.VISIBLE);
        detailActions.setVisibility(View.VISIBLE);
        shareButton.setVisibility(View.VISIBLE);
        missingState.setVisibility(View.GONE);

        titleView.setText(RecordDisplay.title(module, values, database));
        idView.setText(getString(R.string.detail_id) + " #" + recordId);

        fieldsTable.removeAllViews();
        for (FieldSpec field : module.fields) {
            addFieldRow(field);
        }
    }

    private void addFieldRow(FieldSpec field) {
        String raw = values.getAsString(field.key);
        View row = getLayoutInflater().inflate(R.layout.row_detail_field, fieldsTable, false);
        ((TextView) row.findViewById(R.id.tvDetailLabel)).setText(field.label);

        TextView valueView = row.findViewById(R.id.tvDetailValue);
        valueView.setText(RecordDisplay.value(this, database, field, raw));

        int tone = RecordDisplay.badgeTone(module, field, raw);
        if (tone >= 0) {
            valueView.setTextColor(Ui.badgeTextColor(this, tone));
            valueView.setBackgroundResource(Ui.badgeBackground(tone));
            int horizontal = Ui.dp(this, 8);
            int vertical = Ui.dp(this, 4);
            valueView.setPadding(horizontal, vertical, horizontal, vertical);
        }

        fieldsTable.addView(row);
    }

    private void showMissingState() {
        detailScroll.setVisibility(View.GONE);
        detailActions.setVisibility(View.GONE);
        shareButton.setVisibility(View.GONE);
        missingState.setVisibility(View.VISIBLE);
    }

    private void openForm() {
        Intent intent = new Intent(this, RecordFormActivity.class);
        intent.putExtra(EXTRA_MODULE, module.key);
        intent.putExtra(EXTRA_RECORD_ID, recordId);
        startActivity(intent);
    }

    private void confirmDelete() {
        if (values == null) return;
        String message = getString(R.string.detail_delete_message);
        String relation = RecordDisplay.relationNote(module.key);
        if (!relation.isEmpty()) message = message + "\n\n" + relation;
        Ui.confirm(this, getString(R.string.detail_delete_title), message,
                getString(R.string.action_delete), true, () -> {
                    try {
                        boolean deleted = database.deleteRecord(module.key, recordId);
                        if (deleted) {
                            Ui.toast(this, getString(R.string.delete_success));
                            finish();
                        } else {
                            Ui.toast(this, getString(R.string.record_not_found));
                            showMissingState();
                        }
                    } catch (Exception exception) {
                        Ui.toast(this, getString(R.string.delete_failed));
                    }
                });
    }

    private void shareRecord() {
        if (values == null) return;
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_SUBJECT,
                getString(R.string.detail_share_subject, module.shortTitle));
        send.putExtra(Intent.EXTRA_TEXT,
                RecordDisplay.shareText(this, database, module, values, recordId));
        try {
            startActivity(Intent.createChooser(send, getString(R.string.detail_share_chooser)));
        } catch (Exception exception) {
            Ui.toast(this, "Tidak ada aplikasi untuk membagikan data.");
        }
    }

    @Override
    protected void onDestroy() {
        if (database != null) database.close();
        super.onDestroy();
    }
}
