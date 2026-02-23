package com.example.artcatalog;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(
        entities = {Genre.class, Artwork.class},
        version = 2,                    // повысили версию!
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract GenreDao genreDao();
    public abstract ArtworkDao artworkDao();   // новый DAO

}