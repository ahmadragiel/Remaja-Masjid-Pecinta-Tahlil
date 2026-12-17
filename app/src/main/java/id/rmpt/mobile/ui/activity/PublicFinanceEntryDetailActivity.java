package id.rmpt.mobile.ui.activity;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import id.rmpt.mobile.R;
import id.rmpt.mobile.data.DatabaseHelper;
import id.rmpt.mobile.model.PublicFinanceEntry;
import id.rmpt.mobile.utils.DateFormats;
import id.rmpt.mobile.utils.Ui;

/**
 * Detail satu transaksi keuangan publik. ID dari Intent diverifikasi ulang
 * terhadap is_public=1 sehingga transaksi internal tidak dapat dibuka.
 */
public class PublicFinanceEntryDetailActivity extends Activity {
    public static final String EXTRA_TRANSACTION_ID = "public_finance_transaction_id";
    private static final String TAG = "PublicFinanceEntry";

    private DatabaseHelper database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_public_finance_entry);
        database = new DatabaseHelper(this);

        findViewById(R.id.btnPublicFinanceEntryBack).setOnClickListener(view -> finish());
        findViewById(R.id.btnPublicFinanceEntryNotFoundBack).setOnClickListener(view -> finish());

        long transactionId = getIntent().getLongExtra(EXTRA_TRANSACTION_ID, 0L);
        if (transactionId <= 0) {
            showNotFound();
            return;
        }

        try {
            PublicFinanceEntry entry = database.getPublicFinanceEntry(transactionId);
            if (entry == null) {
                showNotFound();
            } else {
                bind(entry);
            }
        } catch (Exception exception) {
            Log.e(TAG, "Gagal memuat detail transaksi publik", exception);
            showNotFound();
        }
    }

    private void bind(PublicFinanceEntry entry) {
        findViewById(R.id.financeEntryScroll).setVisibility(View.VISIBLE);
        findViewById(R.id.financeEntryNotFound).setVisibility(View.GONE);

        boolean income = entry.isIncome();
        boolean expense = "Pengeluaran".equalsIgnoreCase(entry.jenis);
        int tone = income ? Ui.color(this, R.color.rmpt_success)
                : expense ? Ui.color(this, R.color.rmpt_error)
                : Ui.color(this, R.color.rmpt_text_secondary);

        TextView type = findViewById(R.id.tvPublicFinanceEntryType);
        if (income) {
            type.setText(R.string.public_finance_income_badge);
        } else if (expense) {
            type.setText(R.string.public_finance_expense_badge);
        } else {
            type.setText(entry.jenis);
        }
        type.setTextColor(tone);

        TextView amount = findViewById(R.id.tvPublicFinanceEntryAmount);
        amount.setText(DatabaseHelper.formatRupiah(entry.nominal));
        amount.setTextColor(tone);

        ((TextView) findViewById(R.id.tvPublicFinanceEntryDate))
                .setText(DateFormats.longDate(entry.tanggal));
        ((TextView) findViewById(R.id.tvPublicFinanceEntryDescription))
                .setText(entry.keterangan);

        View activitySection = findViewById(R.id.financeEntryActivitySection);
        if (entry.kegiatan.isEmpty()) {
            activitySection.setVisibility(View.GONE);
        } else {
            ((TextView) findViewById(R.id.tvPublicFinanceEntryActivity)).setText(entry.kegiatan);
            activitySection.setVisibility(View.VISIBLE);
        }
    }

    private void showNotFound() {
        findViewById(R.id.financeEntryScroll).setVisibility(View.GONE);
        findViewById(R.id.financeEntryNotFound).setVisibility(View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        if (database != null) database.close();
        super.onDestroy();
    }
}
