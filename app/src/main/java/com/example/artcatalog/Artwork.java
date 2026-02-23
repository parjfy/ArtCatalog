package com.example.artcatalog;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "artwork",
        foreignKeys = @ForeignKey(
                entity = Genre.class,
                parentColumns = "id",
                childColumns = "genreId",
                onDelete = ForeignKey.CASCADE
        )
)
public class Artwork {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int genreId;        // к какому жанру относится
    public String title;       // название картины
    public String artist;      // автор
    public int year;           // год
    public String description; // короткое описание
    public String imageUrl;    // ссылка на фото (пока можно "placeholder")

    // Пустой конструктор для Room
    public Artwork() {}

    // Удобный конструктор
    public Artwork(int genreId, String title, String artist, int year, String description, String imageUrl) {
        this.genreId = genreId;
        this.title = title;
        this.artist = artist;
        this.year = year;
        this.description = description;
        this.imageUrl = imageUrl;
    }
}