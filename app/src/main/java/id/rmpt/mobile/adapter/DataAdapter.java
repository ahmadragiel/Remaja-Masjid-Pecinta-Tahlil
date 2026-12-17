package id.rmpt.mobile.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import id.rmpt.mobile.utils.DateFormats;
import id.rmpt.mobile.utils.Ui;
import id.rmpt.mobile.R;
import id.rmpt.mobile.model.DisplayRecord;
import id.rmpt.mobile.model.ModuleSpec;

/**
 * Adapter daftar data untuk seluruh modul. Satu adapter generik dipakai agar
 * pola Retrieve All pada materi tetap sama untuk enam modul.
 */
public class DataAdapter extends RecyclerView.Adapter<DataAdapter.ViewHolder> {
    public interface OnRecordClickListener {
        void onRecordClick(DisplayRecord record);
    }

    private final ModuleSpec module;
    private final OnRecordClickListener listener;
    private final List<DisplayRecord> items = new ArrayList<>();

    public DataAdapter(ModuleSpec module, OnRecordClickListener listener) {
        this.module = module;
        this.listener = listener;
    }

    public void setItems(List<DisplayRecord> records) {
        items.clear();
        if (records != null) items.addAll(records);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_record, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DisplayRecord record = items.get(position);
        Context context = holder.itemView.getContext();

        holder.title.setText(record.title);
        setOptionalText(holder.detail, record.detail);
        setOptionalText(holder.meta, record.meta);

        if (record.badge.isEmpty()) {
            holder.badge.setVisibility(View.GONE);
        } else {
            holder.badge.setVisibility(View.VISIBLE);
            holder.badge.setText(record.badge);
            holder.badge.setTextColor(Ui.badgeTextColor(context, record.badgeTone));
            holder.badge.setBackgroundResource(Ui.badgeBackground(record.badgeTone));
        }

        if (record.trailing.isEmpty()) {
            holder.trailing.setVisibility(View.GONE);
        } else {
            holder.trailing.setVisibility(View.VISIBLE);
            holder.trailing.setText(record.trailing);
            holder.trailing.setTextColor(Ui.badgeTextColor(context, record.trailingTone));
        }

        bindLeading(holder, record);
        holder.itemView.setContentDescription(
                context.getString(R.string.detail_open) + " " + record.title);
        holder.itemView.setOnClickListener(view -> {
            if (listener != null) listener.onRecordClick(record);
        });
    }

    private void bindLeading(ViewHolder holder, DisplayRecord record) {
        boolean showDate = "kegiatan".equals(module.key) && !record.dateValue.isEmpty();
        holder.dateBox.setVisibility(showDate ? View.VISIBLE : View.GONE);
        holder.iconBox.setVisibility(showDate ? View.GONE : View.VISIBLE);
        if (showDate) {
            holder.day.setText(DateFormats.dayNumber(record.dateValue));
            holder.month.setText(DateFormats.monthShort(record.dateValue));
            return;
        }

        Context context = holder.itemView.getContext();
        holder.initial.setVisibility(View.GONE);
        holder.icon.setVisibility(View.VISIBLE);

        if ("keuangan".equals(module.key)) {
            boolean income = "Pemasukan".equalsIgnoreCase(record.badge);
            holder.icon.setImageResource(income ? R.drawable.ic_income : R.drawable.ic_expense);
            holder.icon.setImageTintList(ColorStateList.valueOf(context.getColor(
                    income ? R.color.rmpt_success : R.color.rmpt_error)));
        } else if ("anggota".equals(module.key) || "jamaah".equals(module.key)
                || "panitia".equals(module.key) || "peserta".equals(module.key)) {
            holder.icon.setVisibility(View.GONE);
            holder.initial.setVisibility(View.VISIBLE);
            holder.initial.setText(firstLetter(record.title));
        } else {
            holder.icon.setImageResource(module.iconRes);
            holder.icon.setImageTintList(ColorStateList.valueOf(
                    context.getColor(R.color.rmpt_green)));
        }
    }

    private void setOptionalText(TextView view, String value) {
        if (TextUtils.isEmpty(value)) {
            view.setVisibility(View.GONE);
        } else {
            view.setVisibility(View.VISIBLE);
            view.setText(value);
        }
    }

    private String firstLetter(String value) {
        if (value == null || value.trim().isEmpty()) return "?";
        return value.trim().substring(0, 1).toUpperCase(Locale.ROOT);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final View iconBox;
        final View dateBox;
        final ImageView icon;
        final TextView initial;
        final TextView day;
        final TextView month;
        final TextView title;
        final TextView detail;
        final TextView badge;
        final TextView meta;
        final TextView trailing;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            iconBox = itemView.findViewById(R.id.leadingIconBox);
            dateBox = itemView.findViewById(R.id.leadingDateBox);
            icon = itemView.findViewById(R.id.ivRecordIcon);
            initial = itemView.findViewById(R.id.tvRecordInitial);
            day = itemView.findViewById(R.id.tvRecordDay);
            month = itemView.findViewById(R.id.tvRecordMonth);
            title = itemView.findViewById(R.id.tvRecordTitle);
            detail = itemView.findViewById(R.id.tvRecordDetail);
            badge = itemView.findViewById(R.id.tvRecordBadge);
            meta = itemView.findViewById(R.id.tvRecordMeta);
            trailing = itemView.findViewById(R.id.tvRecordTrailing);
        }
    }
}
