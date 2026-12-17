package id.rmpt.mobile.ui.fragment;

import android.content.Intent;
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

import java.util.List;

import id.rmpt.mobile.R;
import id.rmpt.mobile.adapter.PublicActivityAdapter;
import id.rmpt.mobile.data.DatabaseHelper;
import id.rmpt.mobile.model.PublicActivity;
import id.rmpt.mobile.ui.activity.PublicKegiatanDetailActivity;

/** Daftar seluruh kegiatan yang sudah dibuka untuk warga. */
public class PublicKegiatanFragment extends Fragment {
    private static final String TAG = "PublicKegiatanFragment";

    private DatabaseHelper database;
    private PublicActivityAdapter adapter;
    private RecyclerView list;
    private View emptyState;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_public_kegiatan, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        database = new DatabaseHelper(requireContext());

        ((TextView) view.findViewById(R.id.tvPublicHeaderTitle))
                .setText(R.string.public_kegiatan_title);
        ((TextView) view.findViewById(R.id.tvPublicHeaderSubtitle))
                .setText(R.string.public_kegiatan_subtitle);

        list = view.findViewById(R.id.rvPublicActivities);
        emptyState = view.findViewById(R.id.publicEmptyState);
        ((TextView) view.findViewById(R.id.tvPublicEmptyTitle))
                .setText(R.string.public_kegiatan_empty_title);
        ((TextView) view.findViewById(R.id.tvPublicEmptyMessage))
                .setText(R.string.public_kegiatan_empty_message);

        adapter = new PublicActivityAdapter(this::openDetail);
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
            List<PublicActivity> activities = database.getPublicActivities(null);
            adapter.setActivities(activities);
            boolean empty = activities.isEmpty();
            emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
            list.setVisibility(empty ? View.GONE : View.VISIBLE);
        } catch (Exception exception) {
            Log.e(TAG, "Gagal memuat kegiatan publik", exception);
            adapter.setActivities(null);
            emptyState.setVisibility(View.VISIBLE);
            list.setVisibility(View.GONE);
        }
    }

    private void openDetail(PublicActivity activity) {
        Intent intent = new Intent(requireContext(), PublicKegiatanDetailActivity.class);
        intent.putExtra(PublicKegiatanDetailActivity.EXTRA_ACTIVITY_ID, activity.id);
        startActivity(intent);
    }
}
