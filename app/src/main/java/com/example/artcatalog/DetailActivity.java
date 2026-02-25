package com.example.artcatalog;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.widget.Toolbar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import java.util.List;
import java.util.concurrent.Executors;

public class DetailActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ArtworkAdapter adapter;
    private AppDatabase db;
    private int currentGenreId = -1;
    private SearchView searchView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        TextView genreTitle = findViewById(R.id.genreTitle);
        recyclerView = findViewById(R.id.artworkRecyclerView);
        searchView = findViewById(R.id.searchView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        String genreName = getIntent().getStringExtra("genre");
        genreTitle.setText(genreName);
        // Тулбар с кнопкой назад
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // кнопка назад
            getSupportActionBar().setDisplayShowTitleEnabled(false); // скрываем заголовок
        }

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

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) { return false; }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (adapter != null) adapter.getFilter().filter(newText);
                return true;
            }

        });
    }@Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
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
            if (!existing.isEmpty()) return;

            // 1. Ренессанс (6)
            if (currentGenreId == 1) {
                db.artworkDao().insert(new Artwork(currentGenreId, "Мона Лиза", "Леонардо да Винчи", 1503, "Загадочная улыбка", "mona_lisa"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Рождение Венеры", "Сандро Боттичелли", 1486, "Богиня любви из моря", "birth_of_venus"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Тайная вечеря", "Леонардо да Винчи", 1498, "Последний ужин Христа", "last_supper"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Сотворение Адама", "Микеланджело", 1512, "Бог даёт жизнь человеку", "creation_of_adam"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Афинская школа", "Рафаэль", 1511, "Философы Древней Греции", "school_of_athens"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Дама с горностаем", "Леонардо да Винчи", 1489, "Портрет Чечилии Галлерани", "lady_with_ermine"));
            }

            // 2. Барокко (6)
            else if (currentGenreId == 2) {
                db.artworkDao().insert(new Artwork(currentGenreId, "Ночной дозор", "Рембрандт", 1642, "Драматичная ночная сцена", "night_watch"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Возвращение блудного сына", "Рембрандт", 1669, "Прощение и любовь отца", "return_of_the_prodigal_son"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Вакханалия", "Питер Пауль Рубенс", 1615, "Праздник вина и веселья", "bacchanalia"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Экстаз святой Терезы", "Джан Лоренцо Бернини", 1652, "Мистический экстаз", "ecstasy_of_saint_teresa"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Лас Менинас", "Диего Веласкес", 1656, "Королевская семья", "las_meninas"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Снятие с креста", "Питер Пауль Рубенс", 1612, "Трагедия и движение", "descent_from_the_cross"));
            }

            // 3. Импрессионизм (6)
            else if (currentGenreId == 3) {
                db.artworkDao().insert(new Artwork(currentGenreId, "Впечатление. Восход солнца", "Клод Моне", 1872, "Начало импрессионизма", "impression_sunrise"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Кувшинки", "Клод Моне", 1916, "Вода и свет в саду", "water_lilies"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Танец в деревне", "Пьер-Огюст Ренуар", 1883, "Праздник на природе", "dance_in_the_country"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Звёздная ночь", "Винсент Ван Гог", 1889, "Вихрь неба и эмоций", "starry_night"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Поле маков", "Клод Моне", 1873, "Цветущие маки", "poppy_field"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Завтрак гребцов", "Пьер-Огюст Ренуар", 1881, "Друзья на террасе", "luncheon_of_the_boating_party"));
            }

            // 4. Реализм (5)
            else if (currentGenreId == 4) {
                db.artworkDao().insert(new Artwork(currentGenreId, "Девочка с персиками", "Валентин Серов", 1887, "Шедевр русского реализма", "girl_with_peaches"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Бурлаки на Волге", "Илья Репин", 1873, "Тяжёлая доля рабочих", "barge_haulers_on_the_volga"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Утро стрелецкой казни", "Василий Суриков", 1881, "Историческая драма", "morning_of_the_streltsy_execution"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Крестный ход в Курской губернии", "Илья Репин", 1883, "Религиозная процессия", "religious_procession"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Аристократ за завтраком", "Павел Федотов", 1849, "Сатира на дворянство", "aristocrat_breakfast"));
            }

            // 5. Модернизм (6)
            else if (currentGenreId == 5) {
                db.artworkDao().insert(new Artwork(currentGenreId, "Поцелуй", "Густав Климт", 1908, "Золотой период модерна", "the_kiss"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Герника", "Пабло Пикассо", 1937, "Ужасы войны", "guernica"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Композиция VIII", "Василий Кандинский", 1923, "Абстрактная гармония", "composition_viii"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Жёлтый Христос", "Поль Гоген", 1889, "Религия и примитив", "yellow_christ"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Сон", "Пабло Пикассо", 1932, "Сюрреалистический сон", "the_dream"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Авиньонские девицы", "Пабло Пикассо", 1907, "Начало кубизма", "les_demoiselles_d_avignon"));
            }

            // 6. Романтизм (5)
            else if (currentGenreId == 6) {
                db.artworkDao().insert(new Artwork(currentGenreId, "Свобода, ведущая народ", "Эжен Делакруа", 1830, "Революция и свобода", "liberty_leading_the_people"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Странник над морем тумана", "Каспар Давид Фридрих", 1818, "Человек и природа", "wanderer_above_the_sea_of_fog"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Плот Медузы", "Теодор Жерико", 1819, "Трагедия на море", "raft_of_the_medusa"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Сатурн, пожирающий сына", "Франсиско Гойя", 1823, "Темнота и ужас", "saturn_devouring_his_son"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Плот 'Надежды'", "Джон Констебл", 1824, "Буря и надежда", "the_hay_wain"));
            }

            // 7. Классицизм (5)
            else if (currentGenreId == 7) {
                db.artworkDao().insert(new Artwork(currentGenreId, "Клятва Горациев", "Жак-Луи Давид", 1784, "Долг и честь", "oath_of_the_horatii"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Смерть Марата", "Жак-Луи Давид", 1793, "Революционный мученик", "death_of_marat"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Портрет мадам Рекамье", "Жак-Луи Давид", 1800, "Идеал красоты", "madame_recamier"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Наполеон на перевале Сен-Бернар", "Жак-Луи Давид", 1801, "Герой на коне", "napoleon_crossing_the_alps"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Портрет папы Пия VII", "Жак-Луи Давид", 1805, "Портрет папы", "pope_pius_vii"));
            }

            // 8. Постимпрессионизм (5)
            else if (currentGenreId == 8) {
                db.artworkDao().insert(new Artwork(currentGenreId, "Звёздная ночь", "Винсент Ван Гог", 1889, "Вихрь эмоций", "starry_night"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Натюрморт с яблоками", "Поль Сезанн", 1890, "Форма и цвет", "apples"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Таитянские женщины", "Поль Гоген", 1891, "Экзотика и примитив", "tahitian_women"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Подсолнухи", "Винсент Ван Гог", 1888, "Яркие цветы", "sunflowers"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Автопортрет с отрезанным ухом", "Винсент Ван Гог", 1889, "Автопортрет", "self_portrait_ear"));
            }

            // 9. Кубизм (5)
            else if (currentGenreId == 9) {
                db.artworkDao().insert(new Artwork(currentGenreId, "Авиньонские девицы", "Пабло Пикассо", 1907, "Начало кубизма", "les_demoiselles_d_avignon"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Скрипка и свеча", "Жорж Брак", 1910, "Разложение формы", "violin_and_candlestick"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Портрет Амбруаза Воллара", "Пабло Пикассо", 1910, "Аналитический кубизм", "portrait_ambroise_vollard"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Человек с трубкой", "Пабло Пикассо", 1915, "Синтетический кубизм", "man_with_pipe"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Натюрморт с гитарой", "Хуан Грис", 1913, "Чистый кубизм", "still_life_with_guitar"));
            }

            // 10. Сюрреализм (5)
            else if (currentGenreId == 10) {
                db.artworkDao().insert(new Artwork(currentGenreId, "Постоянство памяти", "Сальвадор Дали", 1931, "Тающие часы", "persistence_of_memory"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Сон, вызванный полётом пчелы", "Сальвадор Дали", 1944, "Сюрреалистический сон", "dream_caused_by_flight_of_bee"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Любовники", "Рене Магритт", 1928, "Скрытые лица", "the_lovers"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Сын человеческий", "Рене Магритт", 1964, "Человек-яблоко", "son_of_man"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Лебеди, отражающиеся в слонах", "Сальвадор Дали", 1937, "Оптическая иллюзия", "swans_reflecting_elephants"));
            }

            // 11. Абстракционизм (5)
            else if (currentGenreId == 11) {
                db.artworkDao().insert(new Artwork(currentGenreId, "Композиция VII", "Василий Кандинский", 1913, "Цвет и музыка", "composition_vii"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Чёрный квадрат", "Казимир Малевич", 1915, "Начало супрематизма", "black_square"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Белый квадрат на белом фоне", "Казимир Малевич", 1918, "Чистая абстракция", "white_on_white"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Композиция с красным, синим и жёлтым", "Пит Мондриан", 1930, "Неопластицизм", "composition_red_blue_yellow"));
                db.artworkDao().insert(new Artwork(currentGenreId, "№ 5, 1948", "Джексон Поллок", 1948, "Дриппинг", "number_5"));
            }

            // 12. Поп-арт (6 картин)
            else if (currentGenreId == 12) {
                db.artworkDao().insert(new Artwork(currentGenreId, "Банки супа Кэмпбелл", "Энди Уорхол", 1962, "Массовое потребление", "campbells_soup_cans"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Мэрилин Монро", "Энди Уорхол", 1962, "Икона поп-культуры", "marilyn_monroe"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Диптих Мэрилин", "Энди Уорхол", 1962, "Повторение образа", "marilyn_diptych"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Две банки кока-колы", "Энди Уорхол", 1962, "Коммерция и искусство", "coca_cola_bottles"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Яркие губы", "Рой Лихтенштейн", 1963, "Комикс-стиль", "drowning_girl"));
                db.artworkDao().insert(new Artwork(currentGenreId, "Взрыв", "Рой Лихтенштейн", 1963, "Драма в комиксе", "explosion"));
            }

            loadArtworks();
        });
    }
}