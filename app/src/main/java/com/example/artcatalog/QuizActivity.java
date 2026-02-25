package com.example.artcatalog;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class QuizActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        // Тулбар с кнопкой назад
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        Button btnTest1 = findViewById(R.id.btnTest1);
        Button btnTest2 = findViewById(R.id.btnTest2);
        Button btnTest3 = findViewById(R.id.btnTest3);

        btnTest1.setOnClickListener(v -> {
            Intent intent = new Intent(this, GenreQuizActivity.class); // Тест 1: 4 картинки → жанр
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        btnTest2.setOnClickListener(v -> {
            Intent intent = new Intent(this, GenreGuessQuizActivity.class); // Тест 2: 1 картина → 4 жанра
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        btnTest3.setOnClickListener(v -> {
            Intent intent = new Intent(this, AuthorGuessQuizActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}