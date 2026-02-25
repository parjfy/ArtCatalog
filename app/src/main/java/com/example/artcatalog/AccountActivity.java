package com.example.artcatalog;

import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class AccountActivity extends AppCompatActivity {

    private SharedPreferences prefs;
    private RecyclerView recyclerView;
    private Uri selectedPhotoUri;

    private final ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    selectedPhotoUri = result.getData().getData();
                    Toast.makeText(this, "Фото выбрано", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account);

        prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        recyclerView = findViewById(R.id.accountRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadAccountItems();

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.nav_account);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_genres) {
                startActivity(new Intent(this, MainActivity.class));
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                finish();
                return true;
            } else if (id == R.id.nav_styles) {
                startActivity(new Intent(this, StylesActivity.class));
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                finish();
                return true;
            }else if (id == R.id.nav_quiz) {  // ← этот блок теперь найдёт R.id.nav_quiz
                Intent intent = new Intent(this, QuizActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                return true;}
            return true;
        });
    }

    private void loadAccountItems() {
        String userName = prefs.getString("user_name", null);

        List<AccountItem> items = new ArrayList<>();

        if (userName == null || userName.isEmpty()) {
            items.add(new AccountItem("Создать аккаунт", "Зарегистрируйтесь, чтобы добавлять стили"));
        } else {
            items.add(new AccountItem("👤  " + userName, "Мой профиль"));
        }

        items.add(new AccountItem("❤️  Избранное", "Сохранённые картины"));
        items.add(new AccountItem("📜  История просмотров", "Последние просмотренные работы"));
        items.add(new AccountItem("⚙️  Настройки", "Тема, уведомления, язык"));
        items.add(new AccountItem("ℹ️  О приложении", "Версия 1.0"));
        items.add(new AccountItem("🚪  Выход", "Выйти из аккаунта"));

        AccountAdapter adapter = new AccountAdapter(items, this::onItemClick);
        recyclerView.setAdapter(adapter);
    }

    private void onItemClick(AccountItem item) {
        if (item.title.contains("Создать аккаунт")) {
            showCreateAccountDialog();
        } else if (item.title.contains("Выход")) {
            showConfirmLogoutDialog();
        } else {
            Toast.makeText(this, item.title + " нажато", Toast.LENGTH_SHORT).show();
        }
    }

    private void showCreateAccountDialog() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_create_account);

        TextInputEditText etUserName = dialog.findViewById(R.id.etUserName);
        Button btnChoosePhoto = dialog.findViewById(R.id.btnChoosePhoto);
        MaterialButton btnCreate = dialog.findViewById(R.id.btnCreateAccount);
        MaterialButton btnCancel = dialog.findViewById(R.id.btnCancel);

        btnChoosePhoto.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            galleryLauncher.launch(intent);
        });

        btnCreate.setOnClickListener(v -> {
            String name = etUserName.getText().toString().trim();

            if (name.isEmpty()) {
                Toast.makeText(this, "Введите имя", Toast.LENGTH_SHORT).show();
                return;
            }

            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("user_name", name);
            editor.putString("user_photo", selectedPhotoUri != null ? selectedPhotoUri.toString() : "");
            editor.apply();

            Toast.makeText(this, "Аккаунт создан!", Toast.LENGTH_SHORT).show();

            loadAccountItems(); // обновляем список

            dialog.dismiss();
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void showConfirmLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Выйти из аккаунта?")
                .setMessage("Все данные будут удалены.")
                .setPositiveButton("Да", (dialog, which) -> {
                    prefs.edit().clear().apply();
                    Toast.makeText(this, "Аккаунт удалён", Toast.LENGTH_SHORT).show();
                    loadAccountItems();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }
}