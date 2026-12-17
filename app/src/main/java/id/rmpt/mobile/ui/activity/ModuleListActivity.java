package id.rmpt.mobile.ui.activity;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import id.rmpt.mobile.adapter.DataAdapter;
import id.rmpt.mobile.utils.DateFormats;
import id.rmpt.mobile.utils.Ui;
import id.rmpt.mobile.R;
import id.rmpt.mobile.data.DatabaseHelper;
import id.rmpt.mobile.model.DisplayRecord;
import id.rmpt.mobile.model.ModuleSpec;

/**
 * Retrieve all: daftar data setiap modul memakai RecyclerView + DataAdapter.
 * Klik item selalu membuka DetailDataActivity, bukan langsung ke form edit.
 */
public class ModuleListActivity extends Activity {
    private DatabaseHelper database;
    private String moduleKey;
    private ModuleSpec module;
    private RecyclerView recordList;
    private DataAdapter adapter;
    private LinearLayout emptyState;
    private ImageView emptyIcon;
    private TextView emptyTitle;
    private TextView emptyMessage;
    private Button emptyAction;
    private TextView recordCount;
    private EditText searchInput;
    private CheckBox hadirFilter;
    private Switch upcomingFilter;
    private View filterContainer;
    private String currentSearch = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_module_list);

        moduleKey = getIntent().getStringExtra(DetailDataActivity.EXTRA_MODULE);
        if (moduleKey == null) moduleKey = getIntent().getStringExtra("module");
        module = ModuleSpec.find(moduleKey == null ? "" : moduleKey);
        if (module == null) {
            Ui.toast(this, getString(R.string.module_not_found));
            finish();
            return;
        }

        database = new DatabaseHelper(this);
        recordList = findViewById(R.id.recordList);
        emptyState = findViewById(R.id.emptyState);
        emptyIcon = findViewById(R.id.ivEmptyIcon);
        emptyTitle = findViewById(R.id.tvEmptyTitle);
        emptyMessage = findViewById(R.id.tvEmptyMessage);
        emptyAction = findViewById(R.id.btnEmptyAction);
        recordCount = findViewById(R.id.tvRecordCount);
        searchInput = findViewById(R.id.etSearch);
        hadirFilter = findViewById(R.id.cbHadirOnly);
        upcomingFilter = findViewById(R.id.switchUpcoming);
        filterContainer = findViewById(R.id.filterContainer);

        ((TextView) findViewById(R.id.tvModuleTitle)).setText(module.shortTitle);
        ((TextView) findViewById(R.id.tvModuleSubtitle)).setText(module.title);
        findViewById(R.id.btnBack).setOnClickListener(view -> finish());
        findViewById(R.id.btnAddRecord).setContentDescription(
                getString(R.string.action_add) + " " + module.shortTitle);
        findViewById(R.id.btnAddRecord).setOnClickListener(view -> openForm());

        recordList.setLayoutManager(new LinearLayoutManager(this));
        recordList.setHasFixedSize(true);
        adapter = new DataAdapter(module, this::openDetail);
        recordList.setAdapter(adapter);

        setupFilters();
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearch = s.toString().trim().toLowerCase(Locale.ROOT);
                renderRecords();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        searchInput.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                hideKeyboard();
                searchInput.clearFocus();
                return true;
            }
            return false;
        });

        renderRecords();
        Ui.clearInitialFocus(this);
    }

    private void setupFilters() {
        boolean peserta = "peserta".equals(moduleKey);
        boolean kegiatan = "kegiatan".equals(moduleKey);
        hadirFilter.setVisibility(peserta ? View.VISIBLE : View.GONE);
        upcomingFilter.setVisibility(kegiatan ? View.VISIBLE : View.GONE);
        filterContainer.setVisibility(peserta || kegiatan ? View.VISIBLE : View.GONE);
        hadirFilter.setOnCheckedChangeListener((button, checked) -> renderRecords());
        upcomingFilter.setOnCheckedChangeListener((button, checked) -> renderRecords());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (database != null && module != null) renderRecords();
    }

    private void renderRecords() {
        List<DisplayRecord> all;
        try {
            all = database.getRecords(moduleKey);
        } catch (Exception exception) {
            showLoadError();
            return;
        }

        List<DisplayRecord> filtered = new ArrayList<>();
        boolean hadirOnly = hadirFilter.isChecked();
        boolean upcomingOnly = upcomingFilter.isChecked();
        for (DisplayRecord item : all) {
            if (hadirOnly && !"Hadir".equalsIgnoreCase(item.badge)) continue;
            if (upcomingOnly && (item.dateValue.isEmpty()
                    || DateFormats.isPastDate(item.dateValue))) continue;
            String searchable = (item.title + " " + item.detail + " " + item.meta + " "
                    + item.badge + " " + item.trailing).toLowerCase(Locale.ROOT);
            if (!currentSearch.isEmpty() && !searchable.contains(currentSearch)) continue;
            filtered.add(item);
        }

        boolean activeFilter = !currentSearch.isEmpty() || hadirOnly || upcomingOnly;
        if (activeFilter) {
            recordCount.setText(filtered.size() + " dari " + all.size() + " data");
        } else {
            recordCount.setText(all.size() + " data");
        }

        adapter.setItems(filtered);
        if (filtered.isEmpty()) {
            showEmptyState(all.isEmpty());
        } else {
            emptyState.setVisibility(View.GONE);
            recordList.setVisibility(View.VISIBLE);
        }
    }

    private void showEmptyState(boolean noDataAtAll) {
        emptyState.setVisibility(View.VISIBLE);
        recordList.setVisibility(View.GONE);
        if (noDataAtAll) {
            emptyIcon.setImageResource(module.iconRes);
            emptyIcon.setImageTintList(ColorStateList.valueOf(Ui.color(this, R.color.rmpt_green)));
            emptyTitle.setText("Belum ada data " + module.shortTitle.toLowerCase(Locale.ROOT) + ".");
            emptyMessage.setText(emptyMessageFor(moduleKey));
            emptyAction.setText(addLabelFor(moduleKey));
            emptyAction.setOnClickListener(view -> openForm());
        } else {
            emptyIcon.setImageResource(R.drawable.ic_search);
            emptyIcon.setImageTintList(ColorStateList.valueOf(Ui.color(this, R.color.rmpt_green)));
            emptyTitle.setText(R.string.data_empty_filter);
            emptyMessage.setText(filterEmptyMessage());
            emptyAction.setText(R.string.action_clear_filter);
            emptyAction.setOnClickListener(view -> clearFilters());
        }
    }

    private String filterEmptyMessage() {
        if (!currentSearch.isEmpty()) {
            return "Tidak ada data yang cocok dengan \""
                    + searchInput.getText().toString().trim() + "\". Coba kata kunci lain.";
        }
        if (hadirFilter.isChecked()) {
            return "Belum ada peserta berstatus Hadir pada data saat ini.";
        }
        if (upcomingFilter.isChecked()) {
            return "Belum ada agenda mendatang pada data saat ini.";
        }
        return "Tidak ada data yang cocok dengan filter yang dipilih.";
    }

    private void clearFilters() {
        searchInput.setText("");
        hadirFilter.setChecked(false);
        upcomingFilter.setChecked(false);
        hideKeyboard();
    }

    private void showLoadError() {
        adapter.setItems(new ArrayList<>());
        recordCount.setText("0 data");
        recordList.setVisibility(View.GONE);
        emptyState.setVisibility(View.VISIBLE);
        emptyIcon.setImageResource(R.drawable.ic_info);
        emptyIcon.setImageTintList(ColorStateList.valueOf(Ui.color(this, R.color.rmpt_error)));
        emptyTitle.setText(R.string.data_load_failed_title);
        emptyMessage.setText(R.string.data_load_failed_message);
        emptyAction.setText(R.string.action_retry);
        emptyAction.setOnClickListener(view -> renderRecords());
    }

    private String emptyMessageFor(String key) {
        switch (key) {
            case "anggota":
                return "Tambahkan anggota pertama untuk mulai mengelola organisasi.";
            case "jamaah":
                return "Tambahkan jamaah atau calon tuan rumah pertama.";
            case "kegiatan":
                return "Buat agenda Tahlil atau kegiatan pertama untuk organisasi.";
            case "panitia":
                return "Tambahkan anggota dan kegiatan terlebih dahulu, lalu tentukan petugasnya.";
            case "peserta":
                return "Tambahkan jamaah dan kegiatan terlebih dahulu, lalu daftarkan peserta.";
            case "keuangan":
                return "Catat pemasukan atau pengeluaran pertama untuk melihat saldo kas.";
            default:
                return "Tambahkan data pertama untuk mulai mengelola modul ini.";
        }
    }

    private String addLabelFor(String key) {
        switch (key) {
            case "anggota": return "Tambah anggota";
            case "jamaah": return "Tambah jamaah";
            case "kegiatan": return "Buat kegiatan";
            case "panitia": return "Tambah panitia";
            case "peserta": return "Daftarkan peserta";
            case "keuangan": return "Catat transaksi";
            default: return getString(R.string.action_add);
        }
    }

    private void openForm() {
        Intent intent = new Intent(this, RecordFormActivity.class);
        intent.putExtra(DetailDataActivity.EXTRA_MODULE, moduleKey);
        intent.putExtra(DetailDataActivity.EXTRA_RECORD_ID, 0L);
        startActivity(intent);
    }

    private void openDetail(DisplayRecord record) {
        Intent intent = new Intent(this, DetailDataActivity.class);
        intent.putExtra(DetailDataActivity.EXTRA_MODULE, moduleKey);
        intent.putExtra(DetailDataActivity.EXTRA_RECORD_ID, record.id);
        startActivity(intent);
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
