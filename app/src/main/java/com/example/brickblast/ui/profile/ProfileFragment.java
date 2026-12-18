package com.example.brickblast.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.brickblast.R;
import com.example.brickblast.data.UserRepository;
import com.example.brickblast.databinding.FragmentProfileBinding;
import com.example.brickblast.model.UserProfile;
import com.example.brickblast.ui.auth.LoginActivity;
import com.example.brickblast.ui.home.InstructionsActivity;
import com.example.brickblast.utils.SessionManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.ListenerRegistration;

/**
 * Fragment 4: the player's PROFILE from Firestore.
 *   Read   - live listener on users/<uid>
 *   Update - edit nickname (EditText in a dialog)
 *   Delete - delete account (AlertDialog first)
 * Also: Settings, Feedback, How to play, Logout.
 */
public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private UserRepository repo;
    private ListenerRegistration listener;
    private UserProfile profile;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repo = new UserRepository();
        FirebaseUser user = repo.currentUser();
        if (user == null) {
            goToLogin();
            return;
        }

        // Show cached values at once, then live data from Firestore
        SessionManager session = new SessionManager(requireContext());
        binding.tvNickname.setText(session.getNickname());
        binding.tvEmail.setText(user.getEmail());
        loadAvatar(session.getNickname());

        listener = repo.userDoc(user.getUid()).addSnapshotListener((doc, error) -> {
            if (binding == null || doc == null || !doc.exists()) return;
            profile = doc.toObject(UserProfile.class);
            if (profile == null) return;
            binding.tvNickname.setText(profile.getNickname());
            binding.tvBestScore.setText(String.valueOf(profile.getBestScore()));
            binding.tvGames.setText(String.valueOf(profile.getGamesPlayed()));
            loadAvatar(profile.getNickname());
            session.saveSession(profile.getNickname(), profile.getEmail());
        });

        binding.rowEditNickname.setOnClickListener(v -> showEditNicknameDialog(user.getUid()));
        binding.rowSettings.setOnClickListener(v -> startActivity(new Intent(requireContext(), SettingsActivity.class)));
        binding.rowFeedback.setOnClickListener(v -> startActivity(new Intent(requireContext(), FeedbackActivity.class)));
        binding.rowHelp.setOnClickListener(v -> startActivity(new Intent(requireContext(), InstructionsActivity.class)));
        binding.rowLogout.setOnClickListener(v -> confirmLogout());
        binding.rowDeleteAccount.setOnClickListener(v -> confirmDeleteAccount(user));
    }

    private void loadAvatar(String nickname) {
        Glide.with(this)
                .load(UserProfile.avatarUrlFor(nickname))
                .placeholder(R.drawable.ic_person)
                .error(R.drawable.ic_person)
                .into(binding.ivAvatar);
    }

    /** UPDATE on Firestore: a dialog with an EditText for the new nickname. */
    private void showEditNicknameDialog(String uid) {
        TextInputLayout layout = new TextInputLayout(requireContext());
        TextInputEditText input = new TextInputEditText(layout.getContext());
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PERSON_NAME);
        input.setText(binding.tvNickname.getText());
        layout.addView(input);
        layout.setHint(getString(R.string.hint_nickname));
        FrameLayout box = new FrameLayout(requireContext());
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad / 2, pad, 0);
        box.addView(layout);

        androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.edit_nickname)
                .setView(box)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.save, null)   // set below, so we can keep the dialog open on errors
                .show();

        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String nickname = input.getText() == null ? "" : input.getText().toString().trim();
            if (nickname.length() < 3 || nickname.length() > 15) {
                layout.setError(getString(R.string.err_nickname));
                return;
            }
            repo.updateNickname(uid, nickname)
                    .addOnSuccessListener(x -> {
                        Toast.makeText(requireContext(), R.string.nickname_updated, Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    })
                    .addOnFailureListener(e -> Toast.makeText(requireContext(), e.getLocalizedMessage(), Toast.LENGTH_LONG).show());
        });
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.logout_title)
                .setMessage(R.string.logout_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.logout, (d, w) -> {
                    FirebaseAuth.getInstance().signOut();
                    new SessionManager(requireContext()).clear();
                    Toast.makeText(requireContext(), R.string.logged_out, Toast.LENGTH_SHORT).show();
                    goToLogin();
                })
                .show();
    }

    /**
     * DELETE on Firestore (+ the Firebase Auth account), only after confirming.
     * Firebase only lets you delete an account if you logged in recently, so the
     * dialog also asks for the password and we RE-AUTHENTICATE first.
     */
    private void confirmDeleteAccount(FirebaseUser user) {
        TextInputLayout layout = new TextInputLayout(requireContext());
        layout.setEndIconMode(TextInputLayout.END_ICON_PASSWORD_TOGGLE);
        layout.setHint(getString(R.string.hint_password));
        TextInputEditText input = new TextInputEditText(layout.getContext());
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(input);
        FrameLayout box = new FrameLayout(requireContext());
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad / 2, pad, 0);
        box.addView(layout);

        androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.delete_account_title)
                .setMessage(R.string.delete_account_message)
                .setIcon(R.drawable.ic_delete)
                .setView(box)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.btn_delete, null)   // set below to validate first
                .show();

        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String password = input.getText() == null ? "" : input.getText().toString();
            if (password.length() < 6 || user.getEmail() == null) {
                layout.setError(getString(R.string.err_password));
                return;
            }
            AuthCredential credential = EmailAuthProvider.getCredential(user.getEmail(), password);
            user.reauthenticate(credential)                                  // 1. prove it is really you
                    .continueWithTask(t -> {
                        if (!t.isSuccessful()) throw t.getException();
                        return repo.deleteProfile(user.getUid());          // 2. delete Firestore profile
                    })
                    .continueWithTask(t -> {
                        if (!t.isSuccessful()) throw t.getException();
                        return user.delete();                              // 3. delete the login account
                    })
                    .addOnSuccessListener(x -> {
                        dialog.dismiss();
                        new SessionManager(requireContext()).clear();
                        Toast.makeText(requireContext(), R.string.account_deleted, Toast.LENGTH_SHORT).show();
                        goToLogin();
                    })
                    .addOnFailureListener(e -> layout.setError(e.getLocalizedMessage()));
        });
    }

    private void goToLogin() {
        Intent intent = new Intent(requireContext(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (listener != null) listener.remove();
        binding = null;
    }
}
