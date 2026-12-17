package id.rmpt.mobile.ui.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import id.rmpt.mobile.R;
import id.rmpt.mobile.adapter.PublicActivityAdapter;
import id.rmpt.mobile.data.DatabaseHelper;
import id.rmpt.mobile.model.PublicActivity;
import id.rmpt.mobile.ui.activity.PublicKegiatanDetailActivity;
import id.rmpt.mobile.utils.DateFormats;

/** Jadwal publik dipisah antara agenda mendatang dan yang sudah berlalu. */
public class PublicJadwalFragment extends Fragment {
    private static final String TAG = "PublicJadwalFragment";

    private DatabaseHelper database;
    private PublicActivityAdapter adapter;
    private RecyclerView list;
    private View emptyState;
    private TextView emptyTitle;
    private TextView emptyMessage;
    private Spinner typeSpinner;

    private final List<String> typeOptions = new ArrayList<>();
    private String activeType = "";
    private boolean updatingSpinner;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_public_jadwal, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        database = new DatabaseHelper(requireContext());

        ((TextView) view.findViewById(R.id.tvPublicHeaderTitle))
                .setText(R.string.public_jadwal_title);
        ((TextView) view.findViewById(R.id.tvPublicHeaderSubtitle))
                .setText(R.string.public_jadwal_subtitle);

        list = view.findViewById(R.id.rvPublicSchedule);
        emptyState = view.findViewById(R.id.publicEmptyState);
        emptyTitle = view.findViewById(R.id.tvPublicEmptyTitle);
        emptyMessage = view.findViewById(R.id.tvPublicEmptyMessage);
        typeSpinner = view.findViewById(R.id.spPublicJenis);

        adapter = new PublicActivityAdapter(this::openDetail);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        list.setAdapter(adapter);

        typeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View selected, int position, long id) {
                if (updatingSpinner || typeOptions.isEmpty()) return;
                activeType = position == 0 ? "" : typeOptions.get(position - 1);
                loadActivities();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        loadFilters();
        loadActivities();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (database != null) {
            loadFilters();
            loadActivities();
        }
    }

    @Override
    public void onDestroyView() {
        if (database != null) {
            database.close();
            database = null;
        }
        super.onDestroyView();
    }

    private void loadFilters() {
        try {
            List<String> types = database.getPublicActivityTypes();
            typeOptions.clear();
            typeOptions.addAll(types);

            List<String> labels = new ArrayList<>();
            labels.add(getString(R.string.public_jadwal_filter_all));
            labels.addAll(types);

            ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(requireContext(),
                    R.layout.item_choice, labels);
            spinnerAdapter.setDropDownViewResource(R.layout.item_choice_dropdown);

            updatingSpinner = true;
            typeSpinner.setAdapter(spinnerAdapter);
            int selection = activeType.isEmpty() ? 0 : types.indexOf(activeType) + 1;
            typeSpinner.setSelection(selection > 0 ? selection : 0);
            updatingSpinner = false;
        } catch (Exception exception) {
            Log.e(TAG, "Gagal memuat jenis kegiatan publik", exception);
        }
    }

    private void loadActivities() {
        try {
            List<PublicActivity> all = database.getPublicActivities(activeType);
            List<PublicActivity> upcoming = new ArrayList<>();
            List<PublicActivity> past = new ArrayList<>();
            for (PublicActivity activity : all) {
                if (DateFormats.isPastDate(activity.tanggal)) past.add(activity);
                else upcoming.add(activity);
            }

            adapter.setSections(getString(R.string.public_jadwal_upcoming), upcoming,
                    getString(R.string.public_jadwal_past), past);

            boolean empty = all.isEmpty();
            emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
            list.setVisibility(empty ? View.GONE : View.VISIBLE);
            if (empty && !activeType.isEmpty()) {
                emptyTitle.setText(R.string.public_jadwal_filter_empty);
                emptyMessage.setText("");
            } else {
                emptyTitle.setText(R.string.public_jadwal_empty_title);
                emptyMessage.setText(R.string.public_jadwal_empty_message);
            }
        } catch (Exception exception) {
            Log.e(TAG, "Gagal memuat jadwal publik", exception);
            adapter.setSections(getString(R.string.public_jadwal_upcoming), null,
                    getString(R.string.public_jadwal_past), null);
            emptyState.setVisibility(View.VISIBLE);
            list.setVisibility(View.GONE);
            emptyTitle.setText(R.string.public_jadwal_empty_title);
            emptyMessage.setText(R.string.public_jadwal_empty_message);
        }
    }

    private void openDetail(PublicActivity activity) {
        Intent intent = new Intent(requireContext(), PublicKegiatanDetailActivity.class);
        intent.putExtra(PublicKegiatanDetailActivity.EXTRA_ACTIVITY_ID, activity.id);
        startActivity(intent);
    }
}
