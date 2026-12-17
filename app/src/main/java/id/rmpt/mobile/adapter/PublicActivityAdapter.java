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
import id.rmpt.mobile.utils.Ui;

/**
 * Adapter daftar kegiatan publik. Satu adapter menangani baris kegiatan dan
 * judul bagian agar halaman jadwal tetap ringkas.
 */
public class PublicActivityAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    public interface OnActivityClickListener {
        void onActivityClick(PublicActivity activity);
    }

    private static final int TYPE_SECTION = 0;
    private static final int TYPE_ACTIVITY = 1;

    private final List<Object> rows = new ArrayList<>();
    private final OnActivityClickListener listener;

    public PublicActivityAdapter(OnActivityClickListener listener) {
        this.listener = listener;
    }

    public void setActivities(List<PublicActivity> activities) {
        rows.clear();
        if (activities != null) rows.addAll(activities);
        notifyDataSetChanged();
    }

    public void setSections(String upcomingTitle, List<PublicActivity> upcoming,
                            String pastTitle, List<PublicActivity> past) {
        rows.clear();
        appendSection(upcomingTitle, upcoming);
        appendSection(pastTitle, past);
        notifyDataSetChanged();
    }

    private void appendSection(String title, List<PublicActivity> items) {
        if (items == null || items.isEmpty()) return;
        rows.add(title);
        rows.addAll(items);
    }

    @Override
    public int getItemViewType(int position) {
        return rows.get(position) instanceof String ? TYPE_SECTION : TYPE_ACTIVITY;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_SECTION) {
            return new SectionHolder(inflater.inflate(R.layout.item_public_section, parent, false));
        }
        return new ActivityHolder(inflater.inflate(R.layout.item_public_activity, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Object row = rows.get(position);
        if (holder instanceof SectionHolder) {
            ((SectionHolder) holder).bind((String) row);
        } else if (holder instanceof ActivityHolder) {
            ((ActivityHolder) holder).bind((PublicActivity) row);
        }
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    static class SectionHolder extends RecyclerView.ViewHolder {
        SectionHolder(@NonNull View itemView) {
            super(itemView);
        }

        void bind(String title) {
            ((TextView) itemView.findViewById(R.id.tvPublicSectionTitle)).setText(title);
        }
    }

    class ActivityHolder extends RecyclerView.ViewHolder {
        ActivityHolder(@NonNull View itemView) {
            super(itemView);
        }

        void bind(final PublicActivity activity) {
            Context context = itemView.getContext();
            TextView title = itemView.findViewById(R.id.tvPublicActivityTitle);
            TextView meta = itemView.findViewById(R.id.tvPublicActivityMeta);
            TextView badge = itemView.findViewById(R.id.tvPublicActivityBadge);
            TextView location = itemView.findViewById(R.id.tvPublicActivityLocation);
            TextView host = itemView.findViewById(R.id.tvPublicActivityHost);
            TextView description = itemView.findViewById(R.id.tvPublicActivityDescription);

            title.setText(activity.nama);
            meta.setText(context.getString(R.string.public_activity_meta,
                    DateFormats.relativeDay(activity.tanggal),
                    DateFormats.time(activity.waktu),
                    activity.jenis));

            boolean past = DateFormats.isPastDate(activity.tanggal);
            badge.setText(past ? R.string.public_status_past : R.string.public_status_upcoming);
            badge.setBackgroundResource(past
                    ? R.drawable.bg_badge_neutral : R.drawable.bg_badge_green);
            badge.setTextColor(Ui.color(context, past
                    ? R.color.rmpt_text_secondary : R.color.rmpt_success));

            location.setText(activity.lokasi);
            if (activity.lokasi.isEmpty()) {
                location.setVisibility(View.GONE);
            } else {
                location.setVisibility(View.VISIBLE);
            }

            if (activity.tuanRumah.isEmpty()) {
                host.setVisibility(View.GONE);
            } else {
                host.setText(context.getString(R.string.public_detail_host)
                        + " · " + activity.tuanRumah);
                host.setVisibility(View.VISIBLE);
            }

            if (activity.keterangan.isEmpty()) {
                description.setVisibility(View.GONE);
            } else {
                description.setText(activity.keterangan);
                description.setVisibility(View.VISIBLE);
            }

            itemView.setContentDescription(context.getString(
                    R.string.public_detail_open, activity.nama));
            itemView.setOnClickListener(view -> {
                if (listener != null) listener.onActivityClick(activity);
            });
        }
    }
}
