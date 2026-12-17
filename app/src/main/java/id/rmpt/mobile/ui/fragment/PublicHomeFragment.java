package id.rmpt.mobile.ui.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.List;

import id.rmpt.mobile.R;
import id.rmpt.mobile.data.DatabaseHelper;
import id.rmpt.mobile.model.PublicActivity;
import id.rmpt.mobile.model.PublicFinanceSummary;
import id.rmpt.mobile.ui.activity.LoginActivity;
import id.rmpt.mobile.ui.activity.MainActivity;
import id.rmpt.mobile.ui.activity.PublicFinanceListActivity;
import id.rmpt.mobile.ui.activity.PublicKegiatanDetailActivity;
import id.rmpt.mobile.ui.activity.PublicMainActivity;
import id.rmpt.mobile.utils.DateFormats;
import id.rmpt.mobile.utils.SessionManager;

/**
 * Beranda warga. Semua angka dan agenda dibaca dari database perangkat yang
 * sama, tetapi hanya baris yang ditandai publik oleh pengurus.
 */
public class PublicHomeFragment extends Fragment {
    private static final String TAG = "PublicHomeFragment";

    private DatabaseHelper database;
    private View errorView;
    private View nextAgendaCard;
    private View nextAgendaContent;
    private View nextAgendaEmpty;
    private TextView nextAgendaTitle;
    private TextView nextAgendaMeta;
    private TextView nextAgendaLocation;
    private TextView nextAgendaHost;
    private TextView nextAgendaDescription;
    private TextView announcementSource;
    private TextView announcementBody;
    private TextView financeBalance;
    private TextView financeIncome;
    private TextView financeExpense;
    private TextView financeEmpty;
    private TextView latestReportTitle;
    private TextView latestReportMeta;
    private View latestReportAction;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_public_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        database = new DatabaseHelper(requireContext());

        errorView = view.findViewById(R.id.tvPublicHomeError);
        nextAgendaCard = view.findViewById(R.id.cardNextAgenda);
        nextAgendaContent = view.findViewById(R.id.nextAgendaContent);
        nextAgendaEmpty = view.findViewById(R.id.nextAgendaEmpty);
        nextAgendaTitle = view.findViewById(R.id.tvNextAgendaTitle);
        nextAgendaMeta = view.findViewById(R.id.tvNextAgendaMeta);
        nextAgendaLocation = view.findViewById(R.id.tvNextAgendaLocation);
        nextAgendaHost = view.findViewById(R.id.tvNextAgendaHost);
        nextAgendaDescription = view.findViewById(R.id.tvNextAgendaDescription);
        announcementSource = view.findViewById(R.id.tvAnnouncementSource);
        announcementBody = view.findViewById(R.id.tvAnnouncementBody);
        financeBalance = view.findViewById(R.id.tvHomePublicBalance);
        financeIncome = view.findViewById(R.id.tvHomePublicIncome);
        financeExpense = view.findViewById(R.id.tvHomePublicExpense);
        financeEmpty = view.findViewById(R.id.tvHomeFinanceEmpty);
        latestReportTitle = view.findViewById(R.id.tvHomeLatestReportTitle);
        latestReportMeta = view.findViewById(R.id.tvHomeLatestReportMeta);
        latestReportAction = view.findViewById(R.id.btnHomeSeeReport);

        view.findViewById(R.id.btnMasukPengurus).setOnClickListener(button -> openAdminEntry());
        view.findViewById(R.id.btnHomeSeeSchedule).setOnClickListener(button -> openTab(PublicMainActivity.TAB_JADWAL));
        view.findViewById(R.id.statPublicActivities).setOnClickListener(button -> openTab(PublicMainActivity.TAB_KEGIATAN));
        view.findViewById(R.id.statPublicReports).setOnClickListener(button -> openTab(PublicMainActivity.TAB_LAPORAN));
        view.findViewById(R.id.statPublicMembers).setOnClickListener(button -> openTab(PublicMainActivity.TAB_STRUKTUR));
        view.findViewById(R.id.navHomeKegiatan).setOnClickListener(button -> openTab(PublicMainActivity.TAB_KEGIATAN));
        view.findViewById(R.id.navHomeJadwal).setOnClickListener(button -> openTab(PublicMainActivity.TAB_JADWAL));
        view.findViewById(R.id.navHomeLaporan).setOnClickListener(button -> openTab(PublicMainActivity.TAB_LAPORAN));
        view.findViewById(R.id.navHomeStruktur).setOnClickListener(button -> openTab(PublicMainActivity.TAB_STRUKTUR));
        view.findViewById(R.id.cardHomeFinance).setOnClickListener(button -> openTab(PublicMainActivity.TAB_LAPORAN));
        view.findViewById(R.id.cardHomePublicIncome).setOnClickListener(
                button -> openFinanceDetail(PublicFinanceListActivity.TYPE_INCOME));
        view.findViewById(R.id.cardHomePublicExpense).setOnClickListener(
                button -> openFinanceDetail(PublicFinanceListActivity.TYPE_EXPENSE));
        view.findViewById(R.id.btnHomeSeeReport).setOnClickListener(button -> openTab(PublicMainActivity.TAB_LAPORAN));

        nextAgendaCard.setOnClickListener(button -> {
            Object tag = button.getTag();
            if (tag instanceof Long) {
                openDetail((Long) tag);
            } else {
                openTab(PublicMainActivity.TAB_JADWAL);
            }
        });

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
            List<PublicActivity> next = database.getPublicUpcomingActivities(1);
            if (next.isEmpty()) {
                showEmptyAgenda();
            } else {
                bindAgenda(next.get(0));
            }

            ((TextView) requireView().findViewById(R.id.tvStatPublicActivities))
                    .setText(String.valueOf(database.countPublicActivities()));
            ((TextView) requireView().findViewById(R.id.tvStatPublicReports))
                    .setText(String.valueOf(database.countPublicReports()));
            ((TextView) requireView().findViewById(R.id.tvStatPublicMembers))
                    .setText(String.valueOf(database.countPublicMembers()));

            bindAnnouncement(database.getLatestPublicAnnouncement());
            bindFinance(database.getPublicFinanceSummary());
            bindLatestReport(database.getLatestPublicReport());
            errorView.setVisibility(View.GONE);
        } catch (Exception exception) {
            Log.e(TAG, "Gagal memuat beranda publik", exception);
            errorView.setVisibility(View.VISIBLE);
        }
    }

    private void bindAgenda(PublicActivity activity) {
        nextAgendaContent.setVisibility(View.VISIBLE);
        nextAgendaEmpty.setVisibility(View.GONE);
        nextAgendaCard.setTag(activity.id);

        nextAgendaTitle.setText(activity.nama);
        nextAgendaMeta.setText(getString(R.string.public_item_meta,
                DateFormats.longDate(activity.tanggal), DateFormats.time(activity.waktu)));

        if (activity.lokasi.isEmpty()) {
            nextAgendaLocation.setVisibility(View.GONE);
        } else {
            nextAgendaLocation.setText(activity.lokasi);
            nextAgendaLocation.setVisibility(View.VISIBLE);
        }

        if (activity.tuanRumah.isEmpty()) {
            nextAgendaHost.setVisibility(View.GONE);
        } else {
            nextAgendaHost.setText(getString(R.string.public_detail_host)
                    + " · " + activity.tuanRumah);
            nextAgendaHost.setVisibility(View.VISIBLE);
        }

        if (activity.keterangan.isEmpty()) {
            nextAgendaDescription.setVisibility(View.GONE);
        } else {
            nextAgendaDescription.setText(activity.keterangan);
            nextAgendaDescription.setVisibility(View.VISIBLE);
        }
    }

    private void showEmptyAgenda() {
        nextAgendaCard.setTag(null);
        nextAgendaContent.setVisibility(View.GONE);
        nextAgendaEmpty.setVisibility(View.VISIBLE);
    }

    private void bindAnnouncement(PublicActivity announcement) {
        if (announcement == null) {
            announcementSource.setText(R.string.public_announcement_title);
            announcementBody.setText(R.string.public_announcement_empty);
            return;
        }
        announcementSource.setText(announcement.jenis + " · "
                + DateFormats.shortDate(announcement.tanggal));
        announcementBody.setText(announcement.keterangan);
    }

    private void bindFinance(PublicFinanceSummary summary) {
        String income = DatabaseHelper.formatRupiah(summary.income);
        String expense = DatabaseHelper.formatRupiah(summary.expense);
        financeBalance.setText(DatabaseHelper.formatRupiah(summary.balance()));
        financeIncome.setText(income);
        financeExpense.setText(expense);
        financeEmpty.setVisibility(summary.isEmpty() ? View.VISIBLE : View.GONE);

        View incomeCard = getView() == null ? null
                : getView().findViewById(R.id.cardHomePublicIncome);
        View expenseCard = getView() == null ? null
                : getView().findViewById(R.id.cardHomePublicExpense);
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
    }

    private void bindLatestReport(PublicActivity report) {
        if (report == null) {
            latestReportTitle.setText(R.string.public_reports_empty);
            latestReportMeta.setText("");
            latestReportAction.setVisibility(View.GONE);
            return;
        }
        latestReportTitle.setText(report.nama);
        latestReportMeta.setText(getString(R.string.public_item_meta,
                DateFormats.longDate(report.tanggal), report.jenis));
        latestReportAction.setVisibility(View.VISIBLE);
    }

    private void openAdminEntry() {
        if (SessionManager.isLoggedIn(requireContext())) {
            startActivity(new Intent(requireContext(), MainActivity.class));
        } else {
            startActivity(new Intent(requireContext(), LoginActivity.class));
        }
    }

    private void openDetail(long activityId) {
        Intent intent = new Intent(requireContext(), PublicKegiatanDetailActivity.class);
        intent.putExtra(PublicKegiatanDetailActivity.EXTRA_ACTIVITY_ID, activityId);
        startActivity(intent);
    }

    private void openFinanceDetail(String type) {
        Intent intent = new Intent(requireContext(), PublicFinanceListActivity.class);
        intent.putExtra(PublicFinanceListActivity.EXTRA_TYPE, type);
        startActivity(intent);
    }

    private void openTab(int tab) {
        if (getActivity() instanceof PublicMainActivity) {
            ((PublicMainActivity) getActivity()).openTab(tab);
        }
    }
}
