package id.rmpt.mobile.ui.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.List;

import id.rmpt.mobile.R;
import id.rmpt.mobile.data.DatabaseHelper;
import id.rmpt.mobile.model.PublicActivity;
import id.rmpt.mobile.model.PublicFinanceSummary;
import id.rmpt.mobile.ui.activity.PublicFinanceListActivity;
import id.rmpt.mobile.utils.DateFormats;

/**
 * Laporan publik memakai agregat transaksi bertanda publik. Rincian transaksi
 * dibuka di halaman terpisah yang tetap hanya membaca is_public=1.
 */
public class PublicLaporanFragment extends Fragment {
    private static final String TAG = "PublicLaporanFragment";

    private DatabaseHelper database;
    private LinearLayout reportsList;
    private View emptyState;
    private TextView financeBalance;
    private TextView financeIncome;
    private TextView financeExpense;
    private TextView financeCount;
    private TextView financePeriod;
    private TextView financeEmpty;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_public_laporan, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        database = new DatabaseHelper(requireContext());

        ((TextView) view.findViewById(R.id.tvPublicHeaderTitle))
                .setText(R.string.public_laporan_title);
        ((TextView) view.findViewById(R.id.tvPublicHeaderSubtitle))
                .setText(R.string.public_laporan_subtitle);

        financeBalance = view.findViewById(R.id.tvPublicFinanceBalance);
        financeIncome = view.findViewById(R.id.tvPublicFinanceIncome);
        financeExpense = view.findViewById(R.id.tvPublicFinanceExpense);
        financeCount = view.findViewById(R.id.tvPublicFinanceCount);
        financePeriod = view.findViewById(R.id.tvPublicFinancePeriod);
        financeEmpty = view.findViewById(R.id.tvPublicFinanceEmpty);

        reportsList = view.findViewById(R.id.llPublicReports);
        emptyState = view.findViewById(R.id.publicReportEmpty);

        view.findViewById(R.id.cardPublicFinanceIncome)
                .setOnClickListener(button -> openFinanceDetail(PublicFinanceListActivity.TYPE_INCOME));
        view.findViewById(R.id.cardPublicFinanceExpense)
                .setOnClickListener(button -> openFinanceDetail(PublicFinanceListActivity.TYPE_EXPENSE));

        load();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (database != null) load();
    }

    @Override
    public void onDestroyView() {
        if (database != null) {
            database.close();
            database = null;
        }
        super.onDestroyView();
    }

    private void load() {
        try {
            bindFinance(database.getPublicFinanceSummary());
            List<PublicActivity> reports = database.getPublicReportActivities();
            bindReports(reports);
            boolean empty = reports.isEmpty();
            emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
            reportsList.setVisibility(empty ? View.GONE : View.VISIBLE);
        } catch (Exception exception) {
            Log.e(TAG, "Gagal memuat laporan publik", exception);
            reportsList.removeAllViews();
            emptyState.setVisibility(View.VISIBLE);
            reportsList.setVisibility(View.GONE);
        }
    }

    private void bindReports(List<PublicActivity> reports) {
        reportsList.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        for (PublicActivity report : reports) {
            View item = inflater.inflate(R.layout.item_public_report, reportsList, false);
            TextView title = item.findViewById(R.id.tvPublicReportTitle);
            TextView meta = item.findViewById(R.id.tvPublicReportMeta);
            TextView summaryLabel = item.findViewById(R.id.tvPublicReportSummaryLabel);
            TextView summary = item.findViewById(R.id.tvPublicReportSummary);
            TextView resultLabel = item.findViewById(R.id.tvPublicReportResultLabel);
            TextView result = item.findViewById(R.id.tvPublicReportResult);

            title.setText(report.nama);
            meta.setText(getString(R.string.public_item_meta,
                    DateFormats.longDate(report.tanggal), report.jenis));

            if (report.keterangan.isEmpty()) {
                summaryLabel.setVisibility(View.GONE);
                summary.setVisibility(View.GONE);
            } else {
                summary.setText(report.keterangan);
                summaryLabel.setVisibility(View.VISIBLE);
                summary.setVisibility(View.VISIBLE);
            }

            if (report.hasilKegiatan.isEmpty()) {
                resultLabel.setVisibility(View.GONE);
                result.setVisibility(View.GONE);
            } else {
                result.setText(report.hasilKegiatan);
                resultLabel.setVisibility(View.VISIBLE);
                result.setVisibility(View.VISIBLE);
            }
            reportsList.addView(item);
        }
    }

    private void bindFinance(PublicFinanceSummary summary) {
        String income = DatabaseHelper.formatRupiah(summary.income);
        String expense = DatabaseHelper.formatRupiah(summary.expense);
        financeBalance.setText(DatabaseHelper.formatRupiah(summary.balance()));
        financeIncome.setText(income);
        financeExpense.setText(expense);

        View incomeCard = getView() == null ? null
                : getView().findViewById(R.id.cardPublicFinanceIncome);
        View expenseCard = getView() == null ? null
                : getView().findViewById(R.id.cardPublicFinanceExpense);
        if (incomeCard != null) {
            incomeCard.setContentDescription(getString(
                    R.string.public_finance_open_detail, getString(R.string.public_finance_income))
                    + ". " + income);
        }
        if (expenseCard != null) {
            expenseCard.setContentDescription(getString(
                    R.string.public_finance_open_detail, getString(R.string.public_finance_expense))
                    + ". " + expense);
        }

        if (summary.isEmpty()) {
            financeCount.setVisibility(View.GONE);
            financePeriod.setVisibility(View.GONE);
            financeEmpty.setVisibility(View.VISIBLE);
            return;
        }

        financeEmpty.setVisibility(View.GONE);
        financeCount.setText(getString(R.string.public_finance_count, summary.transactionCount));
        if (summary.firstDate.isEmpty() || summary.lastDate.isEmpty()) {
            financePeriod.setVisibility(View.GONE);
        } else {
            financePeriod.setText(getString(R.string.public_finance_period,
                    DateFormats.shortDate(summary.firstDate),
                    DateFormats.shortDate(summary.lastDate)));
            financePeriod.setVisibility(View.VISIBLE);
        }
    }

    private void openFinanceDetail(String type) {
        Intent intent = new Intent(requireContext(), PublicFinanceListActivity.class);
        intent.putExtra(PublicFinanceListActivity.EXTRA_TYPE, type);
        startActivity(intent);
    }
}
