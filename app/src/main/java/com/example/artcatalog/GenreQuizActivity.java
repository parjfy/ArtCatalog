package com.example.artcatalog;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class GenreQuizActivity extends AppCompatActivity {

    private TextView tvQuestion;
    private TextView tvProgress;
    private ImageView ivOption1, ivOption2, ivOption3, ivOption4;
    private Button btnNext;
    private int currentQuestion = 0;
    private int correctAnswers = 0;

    private List<QuizQuestion> questions = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_genre_quiz);

        tvQuestion = findViewById(R.id.tvQuestion);
        tvProgress = findViewById(R.id.tvProgress);
        ivOption1 = findViewById(R.id.ivOption1);
        ivOption2 = findViewById(R.id.ivOption2);
        ivOption3 = findViewById(R.id.ivOption3);
        ivOption4 = findViewById(R.id.ivOption4);
        btnNext = findViewById(R.id.btnNext);

        createQuestions();

        if (questions.isEmpty()) {
            Toast.makeText(this, "Нет данных для теста", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        Collections.shuffle(questions);
        showQuestion();

        ivOption1.setOnClickListener(v -> checkAnswer(0));
        ivOption2.setOnClickListener(v -> checkAnswer(1));
        ivOption3.setOnClickListener(v -> checkAnswer(2));
        ivOption4.setOnClickListener(v -> checkAnswer(3));

        btnNext.setOnClickListener(v -> {
            currentQuestion++;
            if (currentQuestion < questions.size()) {
                showQuestion();
            } else {
                showResult();
            }
        });
    }

    private void createQuestions() {
        // 10 вопросов — 4 картинки, правильный рандомно среди них
        questions.add(createQuestion("Ренессанс", "mona_lisa"));
        questions.add(createQuestion("Барокко", "night_watch"));
        questions.add(createQuestion("Импрессионизм", "impression_sunrise"));
        questions.add(createQuestion("Реализм", "girl_with_peaches"));
        questions.add(createQuestion("Модернизм", "the_kiss"));
        questions.add(createQuestion("Романтизм", "birth_of_venus"));
        questions.add(createQuestion("Классицизм", "mona_lisa"));
        questions.add(createQuestion("Постимпрессионизм", "starry_night"));
        questions.add(createQuestion("Кубизм", "the_kiss"));
        questions.add(createQuestion("Сюрреализм", "mona_lisa"));
    }

    private QuizQuestion createQuestion(String genreName, String correctImage) {
        String[] allOptions = new String[]{"mona_lisa", "birth_of_venus", "night_watch", "impression_sunrise", "girl_with_peaches", "the_kiss", "starry_night"};
        List<String> options = new ArrayList<>();
        options.add(correctImage); // правильный

        // Добавляем 3 случайных неправильных
        Random random = new Random();
        while (options.size() < 4) {
            String randomImage = allOptions[random.nextInt(allOptions.length)];
            if (!options.contains(randomImage)) {
                options.add(randomImage);
            }
        }

        Collections.shuffle(options); // правильный теперь рандомно в любом месте
        return new QuizQuestion(genreName, correctImage, options.toArray(new String[0]));
    }

    private void showQuestion() {
        QuizQuestion q = questions.get(currentQuestion);
        tvQuestion.setText("Какая картина принадлежит жанру: " + q.genreName + "?");
        tvProgress.setText("Вопрос " + (currentQuestion + 1) + " из " + questions.size());

        ivOption1.setImageResource(getResourceId(q.options[0]));
        ivOption2.setImageResource(getResourceId(q.options[1]));
        ivOption3.setImageResource(getResourceId(q.options[2]));
        ivOption4.setImageResource(getResourceId(q.options[3]));

        // Сбрасываем рамки
        findViewById(R.id.frameOption1).setBackgroundResource(R.drawable.option_border);
        findViewById(R.id.frameOption2).setBackgroundResource(R.drawable.option_border);
        findViewById(R.id.frameOption3).setBackgroundResource(R.drawable.option_border);
        findViewById(R.id.frameOption4).setBackgroundResource(R.drawable.option_border);

        ivOption1.setClickable(true);
        ivOption2.setClickable(true);
        ivOption3.setClickable(true);
        ivOption4.setClickable(true);

        btnNext.setVisibility(View.GONE);
    }

    private void checkAnswer(int selectedIndex) {
        QuizQuestion q = questions.get(currentQuestion);
        String selected = q.options[selectedIndex];

        // Обводим правильный зелёным, остальные красным — на FrameLayout
        findViewById(R.id.frameOption1).setBackgroundResource(q.options[0].equals(q.correctImage) ? R.drawable.option_correct : R.drawable.option_wrong);
        findViewById(R.id.frameOption2).setBackgroundResource(q.options[1].equals(q.correctImage) ? R.drawable.option_correct : R.drawable.option_wrong);
        findViewById(R.id.frameOption3).setBackgroundResource(q.options[2].equals(q.correctImage) ? R.drawable.option_correct : R.drawable.option_wrong);
        findViewById(R.id.frameOption4).setBackgroundResource(q.options[3].equals(q.correctImage) ? R.drawable.option_correct : R.drawable.option_wrong);

        if (selected.equals(q.correctImage)) {
            correctAnswers++;
            Toast.makeText(this, "Правильно!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Неправильно", Toast.LENGTH_SHORT).show();
        }

        ivOption1.setClickable(false);
        ivOption2.setClickable(false);
        ivOption3.setClickable(false);
        ivOption4.setClickable(false);

        btnNext.setVisibility(View.VISIBLE);
    }

    private void showResult() {
        Toast.makeText(this, "Тест завершён!\nПравильных: " + correctAnswers + " из 10", Toast.LENGTH_LONG).show();
        finish();
    }

    private int getResourceId(String imageName) {
        int resId = getResources().getIdentifier(imageName, "drawable", getPackageName());
        return resId != 0 ? resId : android.R.drawable.ic_menu_gallery;
    }

    private static class QuizQuestion {
        String genreName;
        String correctImage;
        String[] options;

        QuizQuestion(String genreName, String correctImage, String[] options) {
            this.genreName = genreName;
            this.correctImage = correctImage;
            this.options = options;
        }
    }
}