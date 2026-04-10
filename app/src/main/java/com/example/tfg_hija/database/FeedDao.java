package com.example.tfg_hija.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.example.tfg_hija.models.FeedItem;
import java.util.List;

@Dao
public interface FeedDao {

    @Query("SELECT * FROM feed_items ORDER BY id DESC")
    List<FeedItem> getAllItems();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertItem(FeedItem item);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<FeedItem> items);

    @Update
    void updateItem(FeedItem item);

    @Query("SELECT * FROM feed_items WHERE id = :id")
    FeedItem getItemById(int id);

    @Query("SELECT COUNT(*) FROM feed_items WHERE isSaved = 1")
    int getSavedCount();
}