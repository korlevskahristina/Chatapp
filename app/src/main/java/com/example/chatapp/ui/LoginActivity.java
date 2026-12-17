package com.example.chatapp.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.chatapp.R;
import com.example.chatapp.UserClient;
import com.example.chatapp.util.Check;
import com.example.chatapp.util.Errors;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    private EditText mEmail, mPassword;
    private ProgressBar mProgressBar;
    private View mSignInButton;
    private boolean mNavigating = false;

    private final FirebaseAuth.AuthStateListener mAuthListener = firebaseAuth -> {
        FirebaseUser user = firebaseAuth.getCurrentUser();
        if (user != null) {
            openChatrooms();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        mEmail = findViewById(R.id.email);
        mPassword = findViewById(R.id.password);
        mProgressBar = findViewById(R.id.progressBar);
        mSignInButton = findViewById(R.id.email_sign_in_button);

        mSignInButton.setOnClickListener(v -> signIn());
        findViewById(R.id.link_register).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
        findViewById(R.id.link_forgot_password).setOnClickListener(v -> forgotPasswordDialog());

        mPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                signIn();
                return true;
            }
            return false;
        });
    }

    @Override
    public void onStart() {
        super.onStart();
        FirebaseAuth.getInstance().addAuthStateListener(mAuthListener);
    }

    @Override
    public void onStop() {
        super.onStop();
        FirebaseAuth.getInstance().removeAuthStateListener(mAuthListener);
    }

    /** Load the profile first, so the next screens always have it (the old version raced here). */
    private void openChatrooms() {
        if (mNavigating) return;
        mNavigating = true;
        showProgress(true);
        ((UserClient) getApplicationContext()).ensureUser(user -> {
            showProgress(false);
            if (user == null) {
                mNavigating = false;
                return;
            }
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void signIn() {
        String email = mEmail.getText().toString().trim();
        String password = mPassword.getText().toString();

        if (Check.isEmpty(email) || Check.isEmpty(password)) {
            Toast.makeText(this, R.string.error_fill_all_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        showProgress(true);
        FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password)
                .addOnFailureListener(e -> {
                    showProgress(false);
                    Toast.makeText(this, Errors.friendly(this, e), Toast.LENGTH_LONG).show();
                });
        // On success the auth listener opens the chatrooms.
    }

    private void forgotPasswordDialog() {
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        input.setHint(R.string.prompt_email);
        input.setText(mEmail.getText());
        int pad = (int) (20 * getResources().getDisplayMetrics().density);

        new AlertDialog.Builder(this)
                .setTitle(R.string.forgot_password)
                .setMessage(R.string.forgot_password_message)
                .setView(input, pad, 0, pad, 0)
                .setPositiveButton(R.string.send, (dialog, which) -> {
                    String email = input.getText().toString().trim();
                    if (!Check.isValidEmail(email)) {
                        Toast.makeText(this, R.string.error_invalid_email, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    FirebaseAuth.getInstance().sendPasswordResetEmail(email)
                            .addOnSuccessListener(r -> Toast.makeText(this,
                                    R.string.reset_email_sent, Toast.LENGTH_LONG).show())
                            .addOnFailureListener(e -> Toast.makeText(this,
                                    Errors.friendly(this, e), Toast.LENGTH_LONG).show());
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void showProgress(boolean show) {
        mProgressBar.setVisibility(show ? View.VISIBLE : View.INVISIBLE);
        mSignInButton.setEnabled(!show);
    }
}
