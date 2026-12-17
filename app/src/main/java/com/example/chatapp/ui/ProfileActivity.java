package com.example.chatapp.ui;

import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.chatapp.R;
import com.example.chatapp.UserClient;
import com.example.chatapp.models.User;
import com.example.chatapp.util.Avatars;
import com.example.chatapp.util.Check;
import com.google.firebase.firestore.FirebaseFirestore;

import de.hdodenhof.circleimageview.CircleImageView;

public class ProfileActivity extends AppCompatActivity implements IProfile {

    private static final int MAX_USERNAME_LENGTH = 30;

    private CircleImageView mAvatarImage;
    private TextView mUsername, mEmail;
    private User mUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        setTitle(R.string.action_profile);

        mAvatarImage = findViewById(R.id.image_choose_avatar);
        mUsername = findViewById(R.id.text_username);
        mEmail = findViewById(R.id.text_email);

        mAvatarImage.setOnClickListener(v -> showAvatarPicker());
        findViewById(R.id.text_choose_avatar).setOnClickListener(v -> showAvatarPicker());
        findViewById(R.id.button_edit_username).setOnClickListener(v -> editUsernameDialog());

        ((UserClient) getApplicationContext()).ensureUser(user -> {
            if (user == null) {
                finish();
                return;
            }
            mUser = user;
            showProfile();
        });
    }

    private void showProfile() {
        mUsername.setText(mUser.getUsername());
        mEmail.setText(mUser.getEmail());
        Glide.with(this).load(Avatars.resolve(this, mUser.getAvatar())).into(mAvatarImage);
    }

    private void showAvatarPicker() {
        if (mUser == null) return;
        getSupportFragmentManager().beginTransaction()
                .setCustomAnimations(R.anim.slide_in_up, R.anim.slide_out_up, R.anim.slide_in_down, R.anim.slide_out_down)
                .replace(R.id.fragment_container, ImageListFragment.newInstance(), getString(R.string.fragment_image_list))
                .addToBackStack(getString(R.string.fragment_image_list)) // so Back closes the picker
                .commit();
    }

    @Override
    public void onImageSelected(String avatarName) {
        getSupportFragmentManager().popBackStack();
        mUser.setAvatar(avatarName);
        saveProfile();
    }

    private void editUsernameDialog() {
        if (mUser == null) return;
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(MAX_USERNAME_LENGTH)});
        input.setText(mUser.getUsername());
        input.setSelection(input.getText().length());
        int pad = (int) (20 * getResources().getDisplayMetrics().density);

        new AlertDialog.Builder(this)
                .setTitle(R.string.edit_username)
                .setView(input, pad, pad / 2, pad, 0)
                .setPositiveButton(R.string.save, (d, w) -> {
                    String name = input.getText().toString().trim();
                    if (Check.isEmpty(name)) return;
                    mUser.setUsername(name);
                    saveProfile();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    /** Saves the profile. New messages use the new name/avatar; old messages keep the old one. */
    private void saveProfile() {
        showProfile();
        FirebaseFirestore.getInstance()
                .collection(getString(R.string.collection_users))
                .document(mUser.getUser_id())
                .set(mUser)
                .addOnSuccessListener(r -> Toast.makeText(this, R.string.profile_saved, Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, R.string.error_generic, Toast.LENGTH_SHORT).show());
    }

    @Override
    public boolean onSupportNavigateUp() {
        if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
            getSupportFragmentManager().popBackStack();
        } else {
            finish();
        }
        return true;
    }
}
