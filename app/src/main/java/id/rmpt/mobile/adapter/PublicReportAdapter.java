package id.rmpt.mobile.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import id.rmpt.mobile.R;
import id.rmpt.mobile.model.PublicActivity;
import id.rmpt.mobile.utils.DateFormats;

/** Kartu laporan kegiatan publik yang sudah dibuka pengurus. */
public class PublicReportAdapter extends RecyclerView.Adapter<PublicReportAdapter.ViewHolder> {
    private final List<PublicActivity> items = new ArrayList<>();

    public void setReports(List<PublicActivity> reports) {
        items.clear();
        if (reports != null) items.addAll(reports);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_public_report, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ViewHolder(@NonNull View itemView) {
            super(itemView);
        }

        void bind(PublicActivity report) {
            Context context = itemView.getContext();
            TextView title = itemView.findViewById(R.id.tvPublicReportTitle);
            TextView meta = itemView.findViewById(R.id.tvPublicReportMeta);
            TextView summaryLabel = itemView.findViewById(R.id.tvPublicReportSummaryLabel);
            TextView summary = itemView.findViewById(R.id.tvPublicReportSummary);
            TextView resultLabel = itemView.findViewById(R.id.tvPublicReportResultLabel);
            TextView result = itemView.findViewById(R.id.tvPublicReportResult);

            title.setText(report.nama);
            meta.setText(context.getString(R.string.public_item_meta,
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
        }
    }
}
