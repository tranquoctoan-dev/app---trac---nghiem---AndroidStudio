package com.example.appkiemtra;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;

public class UserPage extends AppCompatActivity {

    Button btnLogout, btnChangeName;
    EditText edtChangeName;

    ListView lvHistory;
    ArrayList<HistoryModel> historyList = new ArrayList<>();
    HistoryAdapter historyAdapter;

    FirebaseFirestore db;
    SharedPreferences sharedPreferences;
    SharedPreferences.Editor editor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_page);

        // Ánh xạ view
        btnLogout = findViewById(R.id.btnLogout);
        btnChangeName = findViewById(R.id.btnChangeName);
        edtChangeName = findViewById(R.id.edtChangeName);
        lvHistory = findViewById(R.id.lvHistory);

        // Adapter cho ListView lịch sử
        historyAdapter = new HistoryAdapter(this, historyList);
        lvHistory.setAdapter(historyAdapter);


        // SharedPreferences
        sharedPreferences = getSharedPreferences("user", MODE_PRIVATE);
        editor = sharedPreferences.edit();

        // Firestore
        db = FirebaseFirestore.getInstance();

        // Lấy tên hiện tại của user để hiển thị vào EditText
        db.collection("users")
                .whereEqualTo("username", sharedPreferences.getString("username", ""))
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            edtChangeName.setText(document.getString("name"));
                        }
                    }
                });

        // Set custom action bar với nút back
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayShowCustomEnabled(true);
            actionBar.setTitle("Thông tin cá nhân");
            actionBar.setCustomView(R.layout.custom_action_bar_question);
            View view = actionBar.getCustomView();
            ImageButton imageButton = view.findViewById(R.id.action_bar_back);

            imageButton.setOnClickListener(v -> {
                // Quay lại màn chính
                Intent intent = new Intent(UserPage.this, MainActivity.class);
                startActivity(intent);
                finish();
            });
        }

        // Đổi tên
        btnChangeName.setOnClickListener(v -> {

            String newName = edtChangeName.getText().toString().trim();
            if (newName.isEmpty()) {
                Toast.makeText(this, "Tên không được để trống", Toast.LENGTH_SHORT).show();
                return;
            }

            // Cập nhật name trong collection users
            db.collection("users")
                    .whereEqualTo("username", sharedPreferences.getString("username", ""))
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                db.collection("users")
                                        .document(document.getId())
                                        .update("name", newName);
                            }
                        }
                    });

            // Cập nhật name trong collection comments
            db.collection("comments")
                    .whereEqualTo("username", sharedPreferences.getString("username", ""))
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                db.collection("comments")
                                        .document(document.getId())
                                        .update("name", newName);
                            }
                        }
                    });

            // Lưu vào SharedPreferences
            editor.putString("name", newName);
            editor.apply();

            Toast.makeText(this, "Thay đổi tên thành công", Toast.LENGTH_SHORT).show();
        });

        // Đăng xuất
        btnLogout.setOnClickListener(v -> {
            editor.clear();
            editor.apply();

            Intent intent = new Intent(UserPage.this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        // Load lịch sử bài làm
        loadHistory();
    }

    private void loadHistory() {
        String username = sharedPreferences.getString("username", "");

        if (username == null || username.isEmpty()) {
            return;
        }

        db.collection("history")
                .whereEqualTo("username", username)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        historyList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String courseName = document.getString("courseName");
                            String score = document.getString("score");
                            String date = document.getString("date");

                            if (courseName == null) courseName = "";
                            if (score == null) score = "0";
                            if (date == null) date = "";

                            historyList.add(new HistoryModel(courseName, score, date));
                        }
                        historyAdapter.notifyDataSetChanged();
                    }
                });
    }
}
