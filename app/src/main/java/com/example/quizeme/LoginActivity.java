package com.example.quizeme;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import com.example.quizeme.databinding.ActivityLoginBinding;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private FirebaseAuth auth;
    private ProgressDialog dialog;
    private boolean isPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        auth = FirebaseAuth.getInstance();

        dialog = new ProgressDialog(this);
        dialog.setMessage("Logging in...");

        EditText password = binding.passwordBox;

        // Login button
        binding.loginButtom.setOnClickListener(v -> {
            String email = binding.emailBox.getText().toString().trim();
            String pass = binding.passwordBox.getText().toString().trim();

            if(email.isEmpty() || pass.isEmpty()){
                Toast.makeText(LoginActivity.this, "Please enter email and password", Toast.LENGTH_SHORT).show();
                return;
            }

            dialog.show();

            auth.signInWithEmailAndPassword(email, pass)
                    .addOnCompleteListener(task -> {
                        dialog.dismiss();
                        if(task.isSuccessful()) {
                            startActivity(new Intent(LoginActivity.this, MainActivity.class));
                            finish();
                        } else {
                            Toast.makeText(LoginActivity.this,
                                    task.getException() != null ? task.getException().getLocalizedMessage() : "Login failed",
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        // Signup button
        binding.submitButton.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, SignupActivity.class))
        );

        // Password visibility toggle
        binding.passwordBox.setOnTouchListener((v, event) -> {
            final int DRAWABLE_RIGHT = 2;
            if(event.getAction() == MotionEvent.ACTION_UP) {
                if(event.getRawX() >= password.getRight() - password.getCompoundDrawables()[DRAWABLE_RIGHT].getBounds().width()) {
                    int selection = password.getSelectionEnd();

                    if(isPasswordVisible) {
                        // Hide password
                        password.setTransformationMethod(PasswordTransformationMethod.getInstance());
                        password.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, R.drawable.baseline_visibility_off_24, 0);
                        isPasswordVisible = false;
                    } else {
                        // Show password
                        password.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                        password.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, R.drawable.baseline_visibility_24, 0);
                        isPasswordVisible = true;
                    }

                    password.setSelection(selection);
                    return true;
                }
            }
            return false;
        });
    }
}
