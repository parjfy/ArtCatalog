package com.example.artcatalog;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;
import java.util.concurrent.Executors;

public class DetailActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ArtworkAdapter adapter;
    private AppDatabase db;
    private int currentGenreId = -1;
    private FloatingActionButton fabAdd;
    private SearchView searchView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        TextView genreTitle = findViewById(R.id.genreTitle);
        recyclerView = findViewById(R.id.artworkRecyclerView);
        fabAdd = findViewById(R.id.fabAddArtwork);
        searchView = findViewById(R.id.searchView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        String genreName = getIntent().getStringExtra("genre");
        genreTitle.setText(genreName);

        db = Room.databaseBuilder(getApplicationContext(), AppDatabase.class, "art_catalog_db")
                .fallbackToDestructiveMigration()
                .build();

        Executors.newSingleThreadExecutor().execute(() -> {
            List<Genre> genres = db.genreDao().getAll();
            for (Genre g : genres) {
                if (g.name.equals(genreName)) {
                    currentGenreId = g.id;
                    break;
                }
            }

            if (currentGenreId != -1) {
                seedSampleArtworksIfEmpty();
                loadArtworks();
            }
        });

        fabAdd.setOnClickListener(v -> showAddArtworkDialog());

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) { return false; }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (adapter != null) adapter.getFilter().filter(newText);
                return true;
            }
        });
    }

    private void loadArtworks() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<Artwork> artworks = db.artworkDao().getArtworksByGenre(currentGenreId);

            runOnUiThread(() -> {
                adapter = new ArtworkAdapter(artworks, this::showActionDialog);
                recyclerView.setAdapter(adapter);
            });
        });
    }

    // Новое: меню при долгом нажатии
    private void showActionDialog(Artwork artwork) {
        new AlertDialog.Builder(this)
                .setTitle(artwork.title)
                .setItems(new String[]{"Редактировать", "Удалить"}, (dialog, which) -> {
                    if (which == 0) {
                        showEditArtworkDialog(artwork);
                    } else {
                        deleteArtwork(artwork);
                    }
                })
                .show();
    }

    private void deleteArtwork(Artwork artwork) {
        Executors.newSingleThreadExecutor().execute(() -> {
            db.artworkDao().delete(artwork);
            runOnUiThread(this::loadArtworks);
        });
    }

    private void showEditArtworkDialog(Artwork artwork) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_artwork, null);

        EditText etTitle = dialogView.findViewById(R.id.etTitle);
        EditText etArtist = dialogView.findViewById(R.id.etArtist);
        EditText etYear = dialogView.findViewById(R.id.etYear);
        EditText etDescription = dialogView.findViewById(R.id.etDescription);

        // Предзаполняем поля
        etTitle.setText(artwork.title);
        etArtist.setText(artwork.artist);
        etYear.setText(String.valueOf(artwork.year));
        etDescription.setText(artwork.description);

        builder.setView(dialogView)
                .setTitle("Редактировать картину")
                .setPositiveButton("Сохранить", (dialog, which) -> {
                    String title = etTitle.getText().toString().trim();
                    String artist = etArtist.getText().toString().trim();
                    String yearStr = etYear.getText().toString().trim();
                    String description = etDescription.getText().toString().trim();

                    if (title.isEmpty() || artist.isEmpty() || yearStr.isEmpty()) {
                        Toast.makeText(this, "Заполните обязательные поля!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int year = Integer.parseInt(yearStr);

                    Executors.newSingleThreadExecutor().execute(() -> {
                        artwork.title = title;
                        artwork.artist = artist;
                        artwork.year = year;
                        artwork.description = description;

                        db.artworkDao().update(artwork);

                        runOnUiThread(() -> {
                            Toast.makeText(this, "Изменения сохранены!", Toast.LENGTH_SHORT).show();
                            loadArtworks();
                        });
                    });
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void seedSampleArtworksIfEmpty() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<Artwork> existing = db.artworkDao().getArtworksByGenre(currentGenreId);
            for (Artwork a : existing) db.artworkDao().delete(a);

            if (currentGenreId == 1) {
                db.artworkDao().insert(new Artwork(currentGenreId, "Мона Лиза", "Леонардо да Винчи", 1503, "Самая известная картина в мире", "mona_lisa"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Рождение Венеры", "Сандро Боттичелли", 1486, "Богиня любви выходит из моря", "birth_of_venus"));
            } else if (currentGenreId == 2) {
                db.artworkDao().insert(new Artwork(currentGenreId, "Ночной дозор", "Рембрандт", 1642, "Знаменитая ночная сцена", "night_watch"));
            } else if (currentGenreId == 3) {
                db.artworkDao().insert(new Artwork(currentGenreId, "Впечатление. Восход солнца", "Клод Моне", 1872, "Картина, давшая название стилю", "impression_sunrise"));
            } else if (currentGenreId == 4) {
                db.artworkDao().insert(new Artwork(currentGenreId, "Девочка с персиками", "Валентин Серов", 1887, "Шедевр русского реализма", "girl_with_peaches"));
            } else if (currentGenreId == 5) {
                db.artworkDao().insert(new Artwork(currentGenreId, "Поцелуй", "Густав Климт", 1908, "Золотой период модерна", "the_kiss"));
            }

            loadArtworks();
        });
    }

    private void showAddArtworkDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_artwork, null);

        EditText etTitle = dialogView.findViewById(R.id.etTitle);
        EditText etArtist = dialogView.findViewById(R.id.etArtist);
        EditText etYear = dialogView.findViewById(R.id.etYear);
        EditText etDescription = dialogView.findViewById(R.id.etDescription);

        builder.setView(dialogView)
                .setTitle("Добавить новую картину")
                .setPositiveButton("Добавить", (dialog, which) -> {
                    String title = etTitle.getText().toString().trim();
                    String artist = etArtist.getText().toString().trim();
                    String yearStr = etYear.getText().toString().trim();
                    String description = etDescription.getText().toString().trim();

                    if (title.isEmpty() || artist.isEmpty() || yearStr.isEmpty()) {
                        Toast.makeText(this, "Заполните обязательные поля!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int year = Integer.parseInt(yearStr);

                    Executors.newSingleThreadExecutor().execute(() -> {
                        Artwork newArtwork = new Artwork(currentGenreId, title, artist, year, description, "");
                        db.artworkDao().insert(newArtwork);

                        runOnUiThread(() -> {
                            Toast.makeText(this, "Картина добавлена!", Toast.LENGTH_SHORT).show();
                            loadArtworks();
                        });
                    });
                })
                .setNegativeButton("Отмена", null)
                .show();
    }
}