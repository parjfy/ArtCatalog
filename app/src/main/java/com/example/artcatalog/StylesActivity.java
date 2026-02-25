package com.example.artcatalog;

import android.Manifest;
import android.app.Dialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class StylesActivity extends AppCompatActivity {

    private static final int STORAGE_PERMISSION_CODE = 100;
    private Uri selectedImageUri;
    private List<CommunityStyle> stylesList = new ArrayList<>();

    // Launcher для галереи (объявлен здесь, чтобы не переопределять)
    private final ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    // Обновляем ImageView в диалоге
                    ImageView ivSelectedImage = findViewById(R.id.ivSelectedImage);
                    if (ivSelectedImage != null) {
                        ivSelectedImage.setImageURI(selectedImageUri);
                    }
                    Toast.makeText(this, "Фото выбрано", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_styles);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        findViewById(R.id.btnAddStyle).setOnClickListener(v -> showAddStyleDialog());

        RecyclerView recyclerView = findViewById(R.id.communityRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Пример стилей
        stylesList.add(new CommunityStyle("Нео-футуризм", "Анна Ковалёва, Москва", "Сочетание киберпанка и классики", "marilyn_diptych"));
        stylesList.add(new CommunityStyle("Цифровой сюр", "Максим Орлов, СПб", "Сны в пикселях и нейросетях", "explosion"));
        stylesList.add(new CommunityStyle("Эко-минимализм", "София Лебедева, Екатеринбург", "Природа через простые формы", "son_of_man"));

        CommunityStyleAdapter adapter = new CommunityStyleAdapter(stylesList);
        recyclerView.setAdapter(adapter);

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.nav_styles);

        bottomNav.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_genres) {
                finish();
                return true;

            } else if (id == R.id.nav_account) {
                startActivity(new Intent(this, AccountActivity.class));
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

    private void showAddStyleDialog() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_add_community_style);

        TextInputEditText etStyleName = dialog.findViewById(R.id.etStyleName);
        TextInputEditText etDescription = dialog.findViewById(R.id.etDescription);
        ImageView ivSelectedImage = dialog.findViewById(R.id.ivSelectedImage);
        Button btnChooseImage = dialog.findViewById(R.id.btnChooseImage);
        MaterialButton btnPublish = dialog.findViewById(R.id.btnPublish);
        MaterialButton btnCancel = dialog.findViewById(R.id.btnCancel);

        // Кнопка выбора фото
        btnChooseImage.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED) {
                openGallery();
            } else {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_MEDIA_IMAGES},
                        STORAGE_PERMISSION_CODE);
            }
        });

        btnPublish.setOnClickListener(v -> {
            String name = etStyleName.getText().toString().trim();
            String desc = etDescription.getText().toString().trim();

            if (name.isEmpty()) {
                Toast.makeText(this, "Введите название стиля", Toast.LENGTH_SHORT).show();
                return;
            }

            // Добавляем стиль с выбранным фото
            stylesList.add(0, new CommunityStyle(
                    name,
                    "Вы (сейчас)",
                    desc.isEmpty() ? "Новый уникальный стиль" : desc,
                    selectedImageUri != null ? selectedImageUri.toString() : "mona_lisa"
            ));

            RecyclerView rv = findViewById(R.id.communityRecyclerView);
            rv.getAdapter().notifyItemInserted(0);
            rv.scrollToPosition(0);

            Toast.makeText(this, "Стиль опубликован!", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == STORAGE_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openGallery();
            } else {
                Toast.makeText(this, "Разрешение отклонено — фото не выбрано", Toast.LENGTH_LONG).show();
            }
        }
    }
}