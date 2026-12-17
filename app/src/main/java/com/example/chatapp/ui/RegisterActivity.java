package com.example.chatapp.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.chatapp.Constants;
import com.example.chatapp.R;
import com.example.chatapp.UserClient;
import com.example.chatapp.models.User;
import com.example.chatapp.util.Check;
import com.example.chatapp.util.Errors;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class RegisterActivity extends AppCompatActivity {

    private EditText mEmail, mPassword, mConfirmPassword;
    private ProgressBar mProgressBar;
    private View mRegisterButton;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        setTitle(R.string.register);

        mEmail = findViewById(R.id.input_email);
        mPassword = findViewById(R.id.input_password);
        mConfirmPassword = findViewById(R.id.input_confirm_password);
        mProgressBar = findViewById(R.id.progressBar);
        mRegisterButton = findViewById(R.id.btn_register);
        mRegisterButton.setOnClickListener(v -> attemptRegister());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void attemptRegister() {
        String email = mEmail.getText().toString().trim();
        String password = mPassword.getText().toString();
        String confirm = mConfirmPassword.getText().toString();

        if (Check.isEmpty(email) || Check.isEmpty(password) || Check.isEmpty(confirm)) {
            Toast.makeText(this, R.string.error_fill_all_fields, Toast.LENGTH_SHORT).show();
        } else if (!Check.isValidEmail(email)) {
            mEmail.setError(getString(R.string.error_invalid_email));
        } else if (password.length() < Constants.MIN_PASSWORD_LENGTH) {
            mPassword.setError(getString(R.string.error_invalid_password));
        } else if (!Check.doStringsMatch(password, confirm)) {
            mConfirmPassword.setError(getString(R.string.error_passwords_dont_match));
        } else {
            registerNewEmail(email, password);
        }
    }

    private void registerNewEmail(final String email, String password) {
        showProgress(true);

        FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    String uid = result.getUser().getUid();
                    User user = new User(email, uid, User.usernameFromEmail(email), null);

                    FirebaseFirestore.getInstance()
                            .collection(getString(R.string.collection_users))
                            .document(uid)
                            .set(user)
                            .addOnCompleteListener(task -> {
                                showProgress(false);
                                // Even if this write failed, UserClient.ensureUser recreates the profile.
                                ((UserClient) getApplicationContext()).setUser(user);
                                Toast.makeText(this, R.string.account_created, Toast.LENGTH_SHORT).show();
                                // Firebase signs new accounts in automatically: go straight to the chatrooms.
                                Intent intent = new Intent(this, MainActivity.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(intent);
                                finish();
                            });
                })
                .addOnFailureListener(e -> {
                    showProgress(false);
                    Toast.makeText(this, Errors.friendly(this, e), Toast.LENGTH_LONG).show();
                });
    }

    private void showProgress(boolean show) {
        mProgressBar.setVisibility(show ? View.VISIBLE : View.INVISIBLE);
        mRegisterButton.setEnabled(!show);
    }
}
