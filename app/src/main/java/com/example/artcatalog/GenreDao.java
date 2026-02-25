package com.example.artcatalog;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface GenreDao {

    @Insert
    void insert(Genre genre);

    @Query("SELECT * FROM genres")   // ← было "genre", теперь правильно "genres"
    List<Genre> getAll();

    @Query("SELECT COUNT(*) FROM artwork WHERE genreId = :genreId")
    int getArtworksCountByGenre(int genreId);
}