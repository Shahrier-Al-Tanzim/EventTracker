package com.example.eventtrackerapp.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.eventtrackerapp.model.Event;

import java.util.List;

@Dao
public interface EventDao {

    // Replace if it already exists (useful for Firebase syncing)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Event event);

    @Query("SELECT * FROM Event")
    List<Event> getAllEvents();

    @Delete
    void delete(Event event);

    @Update
    void update(Event event);
}