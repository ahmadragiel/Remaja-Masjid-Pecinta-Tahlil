package id.rmpt.mobile.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import id.rmpt.mobile.R;
import id.rmpt.mobile.data.DatabaseHelper;
import id.rmpt.mobile.model.PublicFinanceEntry;
import id.rmpt.mobile.utils.DateFormats;
import id.rmpt.mobile.utils.Ui;

/** Daftar transaksi keuangan publik beserta nominal dan kegiatan terkait. */
public class PublicFinanceAdapter extends RecyclerView.Adapter<PublicFinanceAdapter.ViewHolder> {
    public interface OnEntryClickListener {
        void onEntryClick(PublicFinanceEntry entry);
    }

    private final List<PublicFinanceEntry> items = new ArrayList<>();
    private final OnEntryClickListener listener;

    public PublicFinanceAdapter(OnEntryClickListener listener) {
        this.listener = listener;
    }

    public void setEntries(List<PublicFinanceEntry> entries) {
        items.clear();
        if (entries != null) items.addAll(entries);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_public_finance, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ViewHolder(@NonNull View itemView) {
            super(itemView);
        }

        void bind(final PublicFinanceEntry entry, final OnEntryClickListener listener) {
            Context context = itemView.getContext();
            boolean income = entry.isIncome();
            int tone = Ui.color(context, income ? R.color.rmpt_success : R.color.rmpt_error);

            ImageView icon = itemView.findViewById(R.id.ivPublicFinanceIcon);
            TextView description = itemView.findViewById(R.id.tvPublicFinanceDescription);
            TextView meta = itemView.findViewById(R.id.tvPublicFinanceMeta);
            TextView activity = itemView.findViewById(R.id.tvPublicFinanceActivity);
            TextView amount = itemView.findViewById(R.id.tvPublicFinanceAmount);

            icon.setImageResource(income ? R.drawable.ic_income : R.drawable.ic_expense);
            icon.setImageTintList(ColorStateList.valueOf(tone));

            description.setText(entry.keterangan);
            String metaText = DateFormats.longDate(entry.tanggal);
            meta.setText(metaText);
            if (entry.kegiatan.isEmpty()) {
                activity.setVisibility(View.GONE);
            } else {
                activity.setText(entry.kegiatan);
                activity.setVisibility(View.VISIBLE);
            }

            amount.setText(DatabaseHelper.formatRupiah(entry.nominal));
            amount.setTextColor(tone);

            itemView.setContentDescription(context.getString(
                    R.string.public_finance_open_entry, entry.keterangan)
                    + ". " + DatabaseHelper.formatRupiah(entry.nominal));
            itemView.setOnClickListener(view -> {
                if (listener != null) listener.onEntryClick(entry);
            });
        }
    }
}
