package com.example.artcatalog;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "genres")
public class Genre {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name;
    public String description;
    public String imageName;   // ← это поле обязательно!

    // Пустой конструктор для Room
    public Genre() {}

    // Конструктор с данными
    public Genre(String name, String description, String imageName) {
        this.name = name;
        this.description = description;
        this.imageName = imageName;
    }
}