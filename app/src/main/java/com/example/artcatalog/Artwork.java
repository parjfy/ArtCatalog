package com.example.artcatalog;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "artwork",
        foreignKeys = @ForeignKey(
                entity = Genre.class,
                parentColumns = "id",
                childColumns = "genreId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("genreId")}   // ← убирает предупреждение
)
public class Artwork {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int genreId;
    public String title;
    public String artist;
    public int year;
    public String description;
    public String imageName;

    public Artwork() {}

    public Artwork(int genreId, String title, String artist, int year, String description, String imageName) {
        this.genreId = genreId;
        this.title = title;
        this.artist = artist;
        this.year = year;
        this.description = description;
        this.imageName = imageName;
    }
}