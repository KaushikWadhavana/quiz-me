package com.example.quizeme;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.example.quizeme.databinding.ActivityKaushikBinding;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class KaushikActivity extends AppCompatActivity {

    private ActivityKaushikBinding binding;
    private List<Question> questions;
    private int index = 0;
    private Question question;
    private CountDownTimer timer;
    private FirebaseFirestore database;
    private int correctAnswers = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityKaushikBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        questions = new ArrayList<>();
        database = FirebaseFirestore.getInstance();

        String catId = getIntent().getStringExtra("catId");
        if (catId == null) {
            Toast.makeText(this, "Category ID missing!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadQuestions(catId);

        // Quiz button to go back to MainActivity
        binding.quizBtn.setOnClickListener(v ->
                startActivity(new Intent(KaushikActivity.this, MainActivity.class))
        );
    }

    private void loadQuestions(String catId) {
        Random random = new Random();
        int rand = random.nextInt(43);

        // First query: index >= rand
        database.collection("categories")
                .document(catId)
                .collection("questions")
                .whereGreaterThanOrEqualTo("index", rand)
                .orderBy("index")
                .limit(43)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    addQuestionsFromSnapshot(queryDocumentSnapshots);

                    // If not enough questions, query index <= rand
                    if (questions.size() < 43) {
                        database.collection("categories")
                                .document(catId)
                                .collection("questions")
                                .whereLessThanOrEqualTo("index", rand)
                                .orderBy("index")
                                .limit(43 - questions.size())
                                .get()
                                .addOnSuccessListener(queryDocumentSnapshots2 -> {
                                    addQuestionsFromSnapshot(queryDocumentSnapshots2);
                                    startQuiz();
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(this, "Failed to load questions!", Toast.LENGTH_SHORT).show();
                                });
                    } else {
                        startQuiz();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load questions!", Toast.LENGTH_SHORT).show();
                });
    }

    private void addQuestionsFromSnapshot(QuerySnapshot snapshots) {
        for (DocumentSnapshot snapshot : snapshots) {
            Question q = snapshot.toObject(Question.class);
            if (q != null) {
                questions.add(q);
            }
        }
    }

    private void startQuiz() {
        if (questions.isEmpty()) {
            Toast.makeText(this, "No questions found!", Toast.LENGTH_SHORT).show();
            return;
        }
        index = 0;
        setNextQuestion();
    }

    private void startTimer(long millisInFuture) {
        if (timer != null) timer.cancel();

        timer = new CountDownTimer(millisInFuture, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                binding.timer.setText(String.valueOf(millisUntilFinished / 1000));
            }

            @Override
            public void onFinish() {
                Toast.makeText(KaushikActivity.this, "Time's up!", Toast.LENGTH_SHORT).show();
            }
        };

        timer.start();
    }

    private void setNextQuestion() {
        if (index < questions.size()) {
            question = questions.get(index);
            binding.questionCounter.setText(String.format("%d/%d", index + 1, questions.size()));
            binding.question.setText(question.getQuestion());
            binding.option1.setText(question.getOption1());
            binding.option2.setText(question.getOption2());
            binding.option3.setText(question.getOption3());
            binding.option4.setText(question.getOption4());

            resetOptions();
            startTimer(30000); // 30 seconds per question
        } else {
            // Quiz finished
            Intent intent = new Intent(KaushikActivity.this, ResultActivity.class);
            intent.putExtra("correct", correctAnswers);
            intent.putExtra("total", questions.size());
            startActivity(intent);
            finish();
        }
    }

    private void checkAnswer(TextView textView) {
        if (question == null) return;

        String selectedAnswer = textView.getText().toString();
        if (selectedAnswer.equals(question.getAnswer())) {
            correctAnswers++;
            textView.setBackground(getResources().getDrawable(R.drawable.option_right));
        } else {
            showAnswer();
            textView.setBackground(getResources().getDrawable(R.drawable.option_wrong));
        }
    }

    private void showAnswer() {
        if (question == null) return;

        if (question.getAnswer().equals(binding.option1.getText().toString()))
            binding.option1.setBackground(getResources().getDrawable(R.drawable.option_right));
        else if (question.getAnswer().equals(binding.option2.getText().toString()))
            binding.option2.setBackground(getResources().getDrawable(R.drawable.option_right));
        else if (question.getAnswer().equals(binding.option3.getText().toString()))
            binding.option3.setBackground(getResources().getDrawable(R.drawable.option_right));
        else if (question.getAnswer().equals(binding.option4.getText().toString()))
            binding.option4.setBackground(getResources().getDrawable(R.drawable.option_right));
    }

    private void resetOptions() {
        binding.option1.setBackground(getResources().getDrawable(R.drawable.option_unselected));
        binding.option2.setBackground(getResources().getDrawable(R.drawable.option_unselected));
        binding.option3.setBackground(getResources().getDrawable(R.drawable.option_unselected));
        binding.option4.setBackground(getResources().getDrawable(R.drawable.option_unselected));
    }

    // Called from XML onClick
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.option_1:
            case R.id.option_2:
            case R.id.option_3:
            case R.id.option_4:
                if (timer != null) timer.cancel();
                checkAnswer((TextView) view);
                break;

            case R.id.nextBtn:
                index++;
                setNextQuestion();
                break;
        }
    }
}
