package com.example.artcatalog;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.List;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private AppDatabase db;
    private GenreAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        RecyclerView recyclerView = findViewById(R.id.genreRecyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));

        db = Room.databaseBuilder(getApplicationContext(), AppDatabase.class, "art_catalog_db")
                .fallbackToDestructiveMigration()
                .build();

        loadGenres(recyclerView);
    }

    private void loadGenres(RecyclerView recyclerView) {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<Genre> genres = db.genreDao().getAll();

            if (genres.isEmpty()) {
                String[] defaultGenres = {"Ренессанс", "Барокко", "Импрессионизм", "Реализм", "Модернизм"};
                for (String name : defaultGenres) {
                    db.genreDao().insert(new Genre(name));
                }
                genres = db.genreDao().getAll();
            }

            List<Genre> finalGenres = genres;

            runOnUiThread(() -> {
                adapter = new GenreAdapter(finalGenres, genre -> {
                    Intent intent = new Intent(MainActivity.this, DetailActivity.class);
                    intent.putExtra("genre", genre.name);
                    startActivity(intent);
                });
                recyclerView.setAdapter(adapter);
            });
        });
    }
}