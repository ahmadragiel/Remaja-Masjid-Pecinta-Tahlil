package id.rmpt.mobile.ui.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import id.rmpt.mobile.R;
import id.rmpt.mobile.adapter.PublicMemberAdapter;
import id.rmpt.mobile.data.DatabaseHelper;
import id.rmpt.mobile.model.PublicMember;

/** Struktur pengurus publik: hanya nama dan jabatan anggota aktif. */
public class PublicStrukturFragment extends Fragment {
    private static final String TAG = "PublicStrukturFragment";

    private DatabaseHelper database;
    private PublicMemberAdapter adapter;
    private RecyclerView list;
    private View emptyState;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_public_struktur, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        database = new DatabaseHelper(requireContext());

        ((TextView) view.findViewById(R.id.tvPublicHeaderTitle))
                .setText(R.string.public_struktur_title);
        ((TextView) view.findViewById(R.id.tvPublicHeaderSubtitle))
                .setText(R.string.public_struktur_subtitle);

        list = view.findViewById(R.id.rvPublicMembers);
        emptyState = view.findViewById(R.id.publicEmptyState);
        ((TextView) view.findViewById(R.id.tvPublicEmptyTitle))
                .setText(R.string.public_struktur_empty_title);
        ((TextView) view.findViewById(R.id.tvPublicEmptyMessage))
                .setText(R.string.public_struktur_empty_message);

        adapter = new PublicMemberAdapter();
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        list.setAdapter(adapter);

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
            List<PublicMember> members = database.getPublicMembers();
            List<PublicMember> core = new ArrayList<>();
            List<PublicMember> others = new ArrayList<>();
            for (PublicMember member : members) {
                if (isCoreRole(member.jabatan)) core.add(member);
                else others.add(member);
            }

            adapter.setSections(getString(R.string.public_struktur_core), core,
                    getString(R.string.public_struktur_members), others);

            boolean empty = members.isEmpty();
            emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
            list.setVisibility(empty ? View.GONE : View.VISIBLE);
        } catch (Exception exception) {
            Log.e(TAG, "Gagal memuat struktur publik", exception);
            adapter.setSections(getString(R.string.public_struktur_core), null,
                    getString(R.string.public_struktur_members), null);
            emptyState.setVisibility(View.VISIBLE);
            list.setVisibility(View.GONE);
        }
    }

    private boolean isCoreRole(String role) {
        return "Ketua".equals(role) || "Wakil Ketua".equals(role)
                || "Sekretaris".equals(role) || "Bendahara".equals(role);
    }
}
