package com.example.quizeme;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import com.example.quizeme.databinding.ActivityResultBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

public class ResultActivity extends AppCompatActivity {

    private ActivityResultBinding binding;
    private static final int POINTS_PER_CORRECT = 20;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityResultBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Get quiz results from Intent
        int correctAnswers = getIntent().getIntExtra("correct", 0);
        int totalQuestions = getIntent().getIntExtra("total", 0);

        long earnedPoints = correctAnswers * POINTS_PER_CORRECT;

        // Show results
        binding.score.setText(String.format("%d/%d", correctAnswers, totalQuestions));
        binding.earnedCoins.setText(String.valueOf(earnedPoints));

        // Update user's coins in Firestore
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid != null) {
            FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(uid)
                    .update("coins", FieldValue.increment(earnedPoints))
                    .addOnSuccessListener(aVoid -> {
                        // Optional: you can show a Toast or log success
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(ResultActivity.this, "Failed to update coins: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }

        // Restart quiz / go back to MainActivity
        binding.restartBtn.setOnClickListener(v -> {
            startActivity(new Intent(ResultActivity.this, MainActivity.class));
            finishAffinity(); // Clears activity stack
        });
    }
}
