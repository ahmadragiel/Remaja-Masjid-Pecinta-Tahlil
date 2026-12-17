package id.rmpt.mobile.ui.fragment;

import android.content.Context;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.List;

import id.rmpt.mobile.ui.activity.MainActivity;
import id.rmpt.mobile.utils.DateFormats;
import id.rmpt.mobile.utils.SessionManager;
import id.rmpt.mobile.utils.Ui;
import id.rmpt.mobile.R;
import id.rmpt.mobile.data.DatabaseHelper;
import id.rmpt.mobile.model.DisplayRecord;
import id.rmpt.mobile.model.ModuleSpec;

public class HomeFragment extends Fragment {
    private DatabaseHelper database;
    private View root;
    private LinearLayout recentContainer;
    private TextView balanceView;
    private TextView incomeView;
    private TextView expenseView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        root = view;
        database = new DatabaseHelper(requireContext());
        recentContainer = view.findViewById(R.id.recentContainer);
        balanceView = view.findViewById(R.id.tvBalance);
        incomeView = view.findViewById(R.id.tvTotalIncome);
        expenseView = view.findViewById(R.id.tvTotalExpense);

        ((TextView) view.findViewById(R.id.tvWelcome)).setText(SessionManager.getName(requireContext()));
        ((TextView) view.findViewById(R.id.tvToday)).setText(DateFormats.todayLong());

        view.findViewById(R.id.cardBalance).setOnClickListener(v -> openModule("keuangan"));
        view.findViewById(R.id.summaryAnggota).setOnClickListener(v -> openModule("anggota"));
        view.findViewById(R.id.summaryJamaah).setOnClickListener(v -> openModule("jamaah"));
        view.findViewById(R.id.summaryKegiatan).setOnClickListener(v -> openModule("kegiatan"));
        view.findViewById(R.id.btnSeeAllAgenda).setOnClickListener(v -> openModule("kegiatan"));

        bindModuleMenu(view);
        refreshSummary();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (database != null && root != null) refreshSummary();
    }

    private void openModule(String key) {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).openModuleList(key);
        }
    }

    private void openDetail(String moduleKey, long recordId) {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).openDetail(moduleKey, recordId);
        }
    }

    private void openCreate(String moduleKey) {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).openRecordForm(moduleKey);
        }
    }

    private void bindModuleMenu(View view) {
        bindModuleTile(view.findViewById(R.id.tileAnggota), "anggota");
        bindModuleTile(view.findViewById(R.id.tileJamaah), "jamaah");
        bindModuleTile(view.findViewById(R.id.tileKegiatan), "kegiatan");
        bindModuleTile(view.findViewById(R.id.tilePanitia), "panitia");
        bindModuleTile(view.findViewById(R.id.tilePeserta), "peserta");
        bindModuleTile(view.findViewById(R.id.tileKeuangan), "keuangan");
    }

    private void bindModuleTile(View tile, final String moduleKey) {
        ModuleSpec module = ModuleSpec.find(moduleKey);
        if (tile == null || module == null) return;
        ((ImageView) tile.findViewById(R.id.ivModuleIcon)).setImageResource(module.iconRes);
        ((TextView) tile.findViewById(R.id.tvModuleTitle)).setText(module.shortTitle);
        ((TextView) tile.findViewById(R.id.tvModuleHint)).setText(module.menuHint);
        tile.setContentDescription("Buka " + module.title);
        tile.setOnClickListener(view -> openModule(moduleKey));
    }

    private void refreshSummary() {
        try {
            ((TextView) root.findViewById(R.id.tvCountAnggota))
                    .setText(String.valueOf(database.count("anggota")));
            ((TextView) root.findViewById(R.id.tvCountJamaah))
                    .setText(String.valueOf(database.count("jamaah")));
            ((TextView) root.findViewById(R.id.tvCountKegiatan))
                    .setText(String.valueOf(database.count("kegiatan")));

            double[] totals = database.getFinanceTotals();
            String balance = DatabaseHelper.formatRupiah(database.getBalance());
            balanceView.setText(balance);
            incomeView.setText(DatabaseHelper.formatRupiah(totals[0]));
            expenseView.setText(DatabaseHelper.formatRupiah(totals[1]));
            root.findViewById(R.id.cardBalance).setContentDescription(
                    "Saldo kas " + balance + ". Ketuk untuk melihat rincian kas.");

            root.findViewById(R.id.summaryAnggota).setContentDescription("Buka data anggota");
            root.findViewById(R.id.summaryJamaah).setContentDescription("Buka data jamaah");
            root.findViewById(R.id.summaryKegiatan).setContentDescription("Buka data kegiatan");

            renderUpcomingAgenda();
        } catch (Exception exception) {
            Ui.toast(requireContext(), "Ringkasan data gagal dimuat.");
        }
    }

    private void renderUpcomingAgenda() {
        Context context = requireContext();
        recentContainer.removeAllViews();
        List<DisplayRecord> activities = database.getUpcomingActivities(3);
        if (activities.isEmpty()) {
            recentContainer.addView(buildAgendaEmptyState());
            return;
        }
        for (DisplayRecord record : activities) {
            LinearLayout card = Ui.horizontal(context);
            card.setBackgroundResource(R.drawable.bg_card_interactive);
            card.setPadding(Ui.dp(context, 12), Ui.dp(context, 12),
                    Ui.dp(context, 12), Ui.dp(context, 12));
            card.setClickable(true);
            card.setFocusable(true);
            card.setContentDescription("Lihat detail kegiatan " + record.title + ", " + record.detail);
            card.setOnClickListener(view -> openDetail("kegiatan", record.id));

            FrameLayout dateBox = new FrameLayout(context);
            dateBox.setBackgroundResource(R.drawable.bg_date_block);
            LinearLayout inner = Ui.vertical(context);
            inner.setGravity(Gravity.CENTER);
            TextView day = Ui.text(context, DateFormats.dayNumber(record.dateValue),
                    Ui.sp(context, R.dimen.text_section_title),
                    Ui.color(context, R.color.rmpt_green), true);
            day.setGravity(Gravity.CENTER);
            TextView month = Ui.text(context, DateFormats.monthShort(record.dateValue),
                    Ui.sp(context, R.dimen.text_badge),
                    Ui.color(context, R.color.rmpt_text_secondary), false);
            month.setGravity(Gravity.CENTER);
            inner.addView(day);
            inner.addView(month);
            dateBox.addView(inner, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
            LinearLayout.LayoutParams dateParams = new LinearLayout.LayoutParams(
                    Ui.dp(context, 48), Ui.dp(context, 52));
            card.addView(dateBox, dateParams);

            LinearLayout content = Ui.vertical(context);
            LinearLayout.LayoutParams contentParams = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            contentParams.leftMargin = Ui.dp(context, 12);
            TextView title = Ui.text(context, record.title,
                    Ui.sp(context, R.dimen.text_card_title),
                    Ui.color(context, R.color.rmpt_text_primary), true);
            title.setMaxLines(2);
            title.setEllipsize(TextUtils.TruncateAt.END);
            TextView detail = Ui.text(context, record.detail,
                    Ui.sp(context, R.dimen.text_caption),
                    Ui.color(context, R.color.rmpt_text_secondary), false);
            detail.setPadding(0, Ui.dp(context, 2), 0, 0);
            detail.setMaxLines(2);
            detail.setEllipsize(TextUtils.TruncateAt.END);
            content.addView(title);
            content.addView(detail);
            if (!record.meta.isEmpty()) {
                TextView meta = Ui.text(context, record.meta,
                        Ui.sp(context, R.dimen.text_badge),
                        Ui.color(context, R.color.rmpt_text_soft), false);
                meta.setPadding(0, Ui.dp(context, 2), 0, 0);
                meta.setMaxLines(1);
                meta.setEllipsize(TextUtils.TruncateAt.END);
                content.addView(meta);
            }
            card.addView(content, contentParams);

            LinearLayout.LayoutParams cardParams = Ui.lp(context, -1, -2);
            cardParams.bottomMargin = Ui.dp(context, 8);
            recentContainer.addView(card, cardParams);
        }
    }

    private View buildAgendaEmptyState() {
        Context context = requireContext();
        LinearLayout card = Ui.vertical(context);
        card.setBackgroundResource(R.drawable.bg_card);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(Ui.dp(context, 18), Ui.dp(context, 20),
                Ui.dp(context, 18), Ui.dp(context, 20));

        FrameLayout iconBox = new FrameLayout(context);
        iconBox.setBackgroundResource(R.drawable.bg_empty_icon);
        ImageView icon = new ImageView(context);
        icon.setImageResource(R.drawable.ic_kegiatan);
        icon.setImageTintList(ColorStateList.valueOf(Ui.color(context, R.color.rmpt_green)));
        iconBox.addView(icon, new FrameLayout.LayoutParams(
                Ui.dp(context, 28), Ui.dp(context, 28), Gravity.CENTER));
        card.addView(iconBox, new LinearLayout.LayoutParams(
                Ui.dp(context, 56), Ui.dp(context, 56)));

        TextView title = Ui.text(context, getString(R.string.dashboard_agenda_empty_title),
                Ui.sp(context, R.dimen.text_card_title),
                Ui.color(context, R.color.rmpt_text_primary), true);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, Ui.dp(context, 12), 0, 0);
        card.addView(title);

        TextView message = Ui.text(context, getString(R.string.dashboard_agenda_empty_message),
                Ui.sp(context, R.dimen.text_supporting),
                Ui.color(context, R.color.rmpt_text_secondary), false);
        message.setGravity(Gravity.CENTER);
        message.setPadding(0, Ui.dp(context, 6), 0, 0);
        card.addView(message);

        Button action = Ui.primaryButton(context, getString(R.string.dashboard_agenda_action));
        LinearLayout.LayoutParams actionParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, Ui.dp(context, 48));
        actionParams.topMargin = Ui.dp(context, 14);
        action.setOnClickListener(view -> openCreate("kegiatan"));
        card.addView(action, actionParams);

        LinearLayout.LayoutParams cardParams = Ui.lp(context, -1, -2);
        cardParams.bottomMargin = Ui.dp(context, 8);
        card.setLayoutParams(cardParams);
        return card;
    }

    @Override
    public void onDestroyView() {
        if (database != null) database.close();
        database = null;
        root = null;
        recentContainer = null;
        balanceView = null;
        incomeView = null;
        expenseView = null;
        super.onDestroyView();
    }
}
