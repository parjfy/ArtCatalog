package com.example.artcatalog;

import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

public class FullImageActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_full_image);

        ImageView fullImageView = findViewById(R.id.fullImageView);
        String imageName = getIntent().getStringExtra("image_name");

        if (imageName != null && !imageName.isEmpty()) {
            int resId = getResources().getIdentifier(imageName, "drawable", getPackageName());
            if (resId != 0) {
                fullImageView.setImageResource(resId);
            }
        }

        // Закрытие по тапу на кнопку
        findViewById(R.id.btnClose).setOnClickListener(v -> finish());

        // Закрытие по тапу в любое место экрана (кроме кнопки)
        fullImageView.setOnClickListener(v -> finish());
    }
}