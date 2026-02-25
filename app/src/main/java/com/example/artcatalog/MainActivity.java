package com.example.artcatalog;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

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

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_genres);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_genres) {
                return true;
            } else if (id == R.id.nav_quiz) {  // ← этот блок теперь найдёт R.id.nav_quiz
                Intent intent = new Intent(this, QuizActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                return true;
            } else if (id == R.id.nav_styles) {
                Intent intent = new Intent(this, StylesActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                return true;
            } else if (id == R.id.nav_account) {
                Intent intent = new Intent(this, AccountActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                return true;
            }
            return false;
        });
    }

    private void loadGenres(RecyclerView recyclerView) {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<Genre> genres = db.genreDao().getAll();

            if (genres.isEmpty()) {
                db.genreDao().insert(new Genre("Ренессанс", "Эпоха Леонардо, Микеланджело и Рафаэля", "mona_lisa"));
                db.genreDao().insert(new Genre("Барокко", "Драма, движение и роскошь", "night_watch"));
                db.genreDao().insert(new Genre("Импрессионизм", "Свет, воздух и мгновение", "impression_sunrise"));
                db.genreDao().insert(new Genre("Реализм", "Правдивое отражение жизни", "girl_with_peaches"));
                db.genreDao().insert(new Genre("Модернизм", "Эксперименты с формой и цветом", "the_kiss"));
                db.genreDao().insert(new Genre("Романтизм", "Эмоции, природа и свобода", "liberty_leading_the_people"));
                db.genreDao().insert(new Genre("Классицизм", "Гармония, порядок и идеал", "oath_of_the_horatii"));
                db.genreDao().insert(new Genre("Постимпрессионизм", "Яркие цвета и сильные эмоции", "starry_night"));
                db.genreDao().insert(new Genre("Кубизм", "Геометрия и многогранность", "les_demoiselles_d_avignon"));
                db.genreDao().insert(new Genre("Сюрреализм", "Сны, фантазия и подсознание", "persistence_of_memory"));
                db.genreDao().insert(new Genre("Абстракционизм", "Цвет и форма без предметов", "composition_vii"));
                db.genreDao().insert(new Genre("Поп-арт", "Яркая массовая культура", "marilyn_monroe"));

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