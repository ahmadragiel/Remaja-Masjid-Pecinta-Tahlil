package id.rmpt.mobile.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import id.rmpt.mobile.R;
import id.rmpt.mobile.model.PublicMember;

/** Adapter struktur publik: hanya nama dan jabatan yang ditampilkan. */
public class PublicMemberAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int TYPE_SECTION = 0;
    private static final int TYPE_MEMBER = 1;

    private final List<Object> rows = new ArrayList<>();

    public void setSections(String coreTitle, List<PublicMember> core,
                            String memberTitle, List<PublicMember> members) {
        rows.clear();
        appendSection(coreTitle, core);
        appendSection(memberTitle, members);
        notifyDataSetChanged();
    }

    private void appendSection(String title, List<PublicMember> members) {
        if (members == null || members.isEmpty()) return;
        rows.add(title);
        rows.addAll(members);
    }

    @Override
    public int getItemViewType(int position) {
        return rows.get(position) instanceof String ? TYPE_SECTION : TYPE_MEMBER;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_SECTION) {
            return new SectionHolder(inflater.inflate(R.layout.item_public_section, parent, false));
        }
        return new MemberHolder(inflater.inflate(R.layout.item_public_member, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Object row = rows.get(position);
        if (holder instanceof SectionHolder) {
            ((SectionHolder) holder).bind((String) row);
        } else if (holder instanceof MemberHolder) {
            ((MemberHolder) holder).bind((PublicMember) row);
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

    static class MemberHolder extends RecyclerView.ViewHolder {
        MemberHolder(@NonNull View itemView) {
            super(itemView);
        }

        void bind(PublicMember member) {
            TextView initial = itemView.findViewById(R.id.tvPublicMemberInitial);
            TextView name = itemView.findViewById(R.id.tvPublicMemberName);
            TextView role = itemView.findViewById(R.id.tvPublicMemberRole);

            initial.setText(member.nama.isEmpty()
                    ? "?" : member.nama.substring(0, 1).toUpperCase(Locale.ROOT));
            name.setText(member.nama);
            role.setText(member.jabatan);
        }
    }
}
