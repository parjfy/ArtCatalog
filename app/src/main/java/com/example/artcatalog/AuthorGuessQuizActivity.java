package com.example.artcatalog;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class AuthorGuessQuizActivity extends AppCompatActivity {

    private TextView tvProgress;
    private ImageView ivPicture;
    private RadioGroup radioGroup;
    private RadioButton rb1, rb2, rb3, rb4;
    private Button btnSubmit;
    private int current = 0;
    private int correct = 0;

    private final List<Question> qList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_author_guess_quiz);

        tvProgress = findViewById(R.id.tvProgress);
        ivPicture = findViewById(R.id.ivPicture);
        radioGroup = findViewById(R.id.radioGroup);
        rb1 = findViewById(R.id.rbOption1);
        rb2 = findViewById(R.id.rbOption2);
        rb3 = findViewById(R.id.rbOption3);
        rb4 = findViewById(R.id.rbOption4);
        btnSubmit = findViewById(R.id.btnSubmit);

        buildQuestions();

        if (qList.isEmpty()) {
            Toast.makeText(this, "Нет картин для теста", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        Collections.shuffle(qList);
        showQuestion();

        btnSubmit.setOnClickListener(v -> {
            int checked = radioGroup.getCheckedRadioButtonId();
            if (checked == -1) {
                Toast.makeText(this, "Выбери автора", Toast.LENGTH_SHORT).show();
                return;
            }

            RadioButton rb = findViewById(checked);
            String chosen = rb.getText().toString();

            Question q = qList.get(current);

            // Подсвечиваем правильного зелёным
            highlightCorrect(q.correctAuthor);

            if (chosen.equals(q.correctAuthor)) {
                correct++;
                Toast.makeText(this, "Верно!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Неверно. Правильно: " + q.correctAuthor, Toast.LENGTH_SHORT).show();
            }

            // Отключаем выбор
            rb1.setEnabled(false);
            rb2.setEnabled(false);
            rb3.setEnabled(false);
            rb4.setEnabled(false);
            btnSubmit.setEnabled(false);

            // Автопереход через 2 секунды
            tvProgress.postDelayed(this::nextOrFinish, 2000);
        });
    }

    private void buildQuestions() {
        // 10 вопросов — картина + правильный автор
        qList.add(new Question("mona_lisa", "Леонардо да Винчи"));
        qList.add(new Question("night_watch", "Рембрандт"));
        qList.add(new Question("impression_sunrise", "Клод Моне"));
        qList.add(new Question("girl_with_peaches", "Валентин Серов"));
        qList.add(new Question("the_kiss", "Густав Климт"));
        qList.add(new Question("birth_of_venus", "Сандро Боттичелли"));
        qList.add(new Question("starry_night", "Винсент Ван Гог"));
        qList.add(new Question("les_demoiselles_d_avignon", "Пабло Пикассо"));
        qList.add(new Question("persistence_of_memory", "Сальвадор Дали"));
        qList.add(new Question("composition_vii", "Василий Кандинский"));
    }

    private void showQuestion() {
        Question q = qList.get(current);
        tvProgress.setText("Вопрос " + (current + 1) + " из " + qList.size());

        ivPicture.setImageResource(getResId(q.img));

        List<String> authors = new ArrayList<>(List.of(
                "Леонардо да Винчи", "Рембрандт", "Клод Моне", "Валентин Серов",
                "Густав Климт", "Сандро Боттичелли", "Винсент Ван Гог", "Пабло Пикассо",
                "Сальвадор Дали", "Василий Кандинский", "Микеланджело", "Рафаэль"
        ));

        List<String> opts = new ArrayList<>();
        opts.add(q.correctAuthor);
        authors.remove(q.correctAuthor);

        Random r = new Random();
        while (opts.size() < 4) {
            int idx = r.nextInt(authors.size());
            String a = authors.get(idx);
            if (!opts.contains(a)) opts.add(a);
        }

        Collections.shuffle(opts);

        rb1.setText(opts.get(0));
        rb2.setText(opts.get(1));
        rb3.setText(opts.get(2));
        rb4.setText(opts.get(3));

        resetRadios();

        radioGroup.clearCheck();
        btnSubmit.setEnabled(true);
        btnSubmit.setVisibility(View.VISIBLE);
    }

    private void resetRadios() {
        int black = 0xFF000000;
        rb1.setTextColor(black);
        rb2.setTextColor(black);
        rb3.setTextColor(black);
        rb4.setTextColor(black);

        rb1.setEnabled(true);
        rb2.setEnabled(true);
        rb3.setEnabled(true);
        rb4.setEnabled(true);
    }

    private void highlightCorrect(String correct) {
        if (rb1.getText().equals(correct)) rb1.setTextColor(0xFF00FF00);
        if (rb2.getText().equals(correct)) rb2.setTextColor(0xFF00FF00);
        if (rb3.getText().equals(correct)) rb3.setTextColor(0xFF00FF00);
        if (rb4.getText().equals(correct)) rb4.setTextColor(0xFF00FF00);
    }

    private void nextOrFinish() {
        current++;
        if (current < qList.size()) {
            showQuestion();
        } else {
            Toast.makeText(this, "Тест завершён!\nВерно: " + correct + " из " + qList.size(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private int getResId(String name) {
        int id = getResources().getIdentifier(name, "drawable", getPackageName());
        return id != 0 ? id : android.R.drawable.ic_menu_gallery;
    }

    private static class Question {
        String img;
        String correctAuthor;

        Question(String img, String correctAuthor) {
            this.img = img;
            this.correctAuthor = correctAuthor;
        }
    }
}