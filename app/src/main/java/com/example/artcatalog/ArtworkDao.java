package com.example.artcatalog;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ArtworkDao {

    @Insert
    void insert(Artwork artwork);

    @Query("SELECT * FROM artwork WHERE genreId = :genreId")
    List<Artwork> getArtworksByGenre(int genreId);

    @Delete
    void delete(Artwork artwork);   // ← НОВОЕ

    @Update
    void update(Artwork artwork);
    @Query("SELECT * FROM artwork")
    List<Artwork> getAllArtworks();
}