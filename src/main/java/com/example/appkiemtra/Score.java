package com.example.appkiemtra;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class Score extends AppCompatActivity {
    Button btnBack;
    TextView txtScore, numCorrect;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_score);

        btnBack = findViewById(R.id.btnBack);
        txtScore = findViewById(R.id.score);
        numCorrect = findViewById(R.id.numCorrect);

        // Lấy dữ liệu điểm và số câu đúng từ Intent
        String numCorrectAnswers = getIntent().getStringExtra("NUM_CORRECT");
        String score = getIntent().getStringExtra("SCORE");

        numCorrect.setText(numCorrectAnswers);
        txtScore.setText(score);

        // ❌ KHÔNG CẬP NHẬT ĐIỂM VÀO FIRESTORE Ở ĐÂY NỮA
        // Việc cập nhật điểm cao nhất đã được làm trong Question.java (updateUserBestScore)

        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(Score.this, HomePage.class);
            startActivity(intent);
            Score.this.finish();
        });
    }
}
