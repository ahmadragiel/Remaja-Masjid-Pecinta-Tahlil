package id.rmpt.mobile.ui.activity;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import id.rmpt.mobile.R;
import id.rmpt.mobile.adapter.PublicFinanceAdapter;
import id.rmpt.mobile.data.DatabaseHelper;
import id.rmpt.mobile.model.PublicFinanceEntry;
import id.rmpt.mobile.utils.DateFormats;
import id.rmpt.mobile.utils.Ui;

/**
 * Rincian transaksi keuangan publik per jenis. Tidak memerlukan sesi pengurus
 * dan hanya membaca baris dengan is_public=1.
 */
public class PublicFinanceListActivity extends Activity {
    public static final String EXTRA_TYPE = "public_finance_type";
    public static final String TYPE_INCOME = "Pemasukan";
    public static final String TYPE_EXPENSE = "Pengeluaran";

    private static final String TAG = "PublicFinanceList";

    private DatabaseHelper database;
    private PublicFinanceAdapter adapter;
    private RecyclerView list;
    private View emptyState;
    private TextView summaryPeriod;
    private String activeType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_public_finance);

        activeType = getIntent().getStringExtra(EXTRA_TYPE);
        if (!isKnownType(activeType)) {
            Ui.toast(this, getString(R.string.public_finance_type_invalid));
            finish();
            return;
        }

        database = new DatabaseHelper(this);
        boolean income = TYPE_INCOME.equals(activeType);

        ((TextView) findViewById(R.id.tvPublicFinanceTitle)).setText(income
                ? R.string.public_finance_detail_income_title
                : R.string.public_finance_detail_expense_title);
        ((TextView) findViewById(R.id.tvPublicFinanceSummaryLabel)).setText(income
                ? R.string.public_finance_total_income
                : R.string.public_finance_total_expense);
        summaryPeriod = findViewById(R.id.tvPublicFinancePeriod);

        list = findViewById(R.id.rvPublicFinance);
        emptyState = findViewById(R.id.publicFinanceEmpty);
        ((TextView) findViewById(R.id.tvPublicEmptyTitle)).setText(income
                ? R.string.public_finance_empty_income_title
                : R.string.public_finance_empty_expense_title);
        ((TextView) findViewById(R.id.tvPublicEmptyMessage)).setText(income
                ? R.string.public_finance_empty_income_message
                : R.string.public_finance_empty_expense_message);

        findViewById(R.id.btnPublicFinanceBack).setOnClickListener(view -> finish());

        adapter = new PublicFinanceAdapter(this::openEntry);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        load();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (database != null) load();
    }

    @Override
    protected void onDestroy() {
        if (database != null) database.close();
        super.onDestroy();
    }

    private void load() {
        try {
            List<PublicFinanceEntry> entries = database.getPublicFinanceEntries(activeType);
            double[] totals = database.getPublicFinanceTotals(activeType);

            ((TextView) findViewById(R.id.tvPublicFinanceTotal))
                    .setText(DatabaseHelper.formatRupiah(totals[0]));
            ((TextView) findViewById(R.id.tvPublicFinanceCount))
                    .setText(getString(R.string.public_finance_detail_count, (int) totals[1]));

            if (entries.isEmpty()) {
                summaryPeriod.setVisibility(View.GONE);
            } else {
                String oldest = entries.get(entries.size() - 1).tanggal;
                String newest = entries.get(0).tanggal;
                summaryPeriod.setText(getString(R.string.public_finance_detail_period,
                        DateFormats.shortDate(oldest), DateFormats.shortDate(newest)));
                summaryPeriod.setVisibility(View.VISIBLE);
            }

            adapter.setEntries(entries);
            boolean empty = entries.isEmpty();
            emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
            list.setVisibility(empty ? View.GONE : View.VISIBLE);
        } catch (Exception exception) {
            Log.e(TAG, "Gagal memuat rincian keuangan publik", exception);
            adapter.setEntries(null);
            ((TextView) findViewById(R.id.tvPublicFinanceTotal))
                    .setText(DatabaseHelper.formatRupiah(0));
            ((TextView) findViewById(R.id.tvPublicFinanceCount))
                    .setText(getString(R.string.public_finance_detail_count, 0));
            emptyState.setVisibility(View.VISIBLE);
            list.setVisibility(View.GONE);
            summaryPeriod.setVisibility(View.GONE);
        }
    }

    private void openEntry(PublicFinanceEntry entry) {
        Intent intent = new Intent(this, PublicFinanceEntryDetailActivity.class);
        intent.putExtra(PublicFinanceEntryDetailActivity.EXTRA_TRANSACTION_ID, entry.id);
        startActivity(intent);
    }

    private boolean isKnownType(String type) {
        return TYPE_INCOME.equals(type) || TYPE_EXPENSE.equals(type);
    }
}
