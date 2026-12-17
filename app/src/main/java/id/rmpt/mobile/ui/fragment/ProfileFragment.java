package id.rmpt.mobile.ui.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import id.rmpt.mobile.BuildConfig;
import id.rmpt.mobile.ui.activity.MainActivity;
import id.rmpt.mobile.ui.activity.PublicMainActivity;
import id.rmpt.mobile.utils.SessionManager;
import id.rmpt.mobile.utils.Ui;
import id.rmpt.mobile.R;

public class ProfileFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ((TextView) view.findViewById(R.id.tvProfileName))
                .setText(SessionManager.getName(requireContext()));

        String username = SessionManager.getUsername(requireContext());
        ((TextView) view.findViewById(R.id.tvProfileUsername))
                .setText(username.isEmpty() ? "-" : username);
        ((TextView) view.findViewById(R.id.tvProfileVersion))
                .setText(getString(R.string.profile_version) + " " + BuildConfig.VERSION_NAME);

        view.findViewById(R.id.btnProfilePreviewPublic).setOnClickListener(button ->
                startActivity(new Intent(requireContext(), PublicMainActivity.class)));

        view.findViewById(R.id.btnProfileLogout).setOnClickListener(button -> Ui.confirm(
                requireContext(),
                getString(R.string.logout_title),
                getString(R.string.logout_message),
                getString(R.string.action_logout_confirm),
                true,
                () -> {
                    if (getActivity() instanceof MainActivity) {
                        ((MainActivity) getActivity()).logout();
                    }
                }));
    }
}
