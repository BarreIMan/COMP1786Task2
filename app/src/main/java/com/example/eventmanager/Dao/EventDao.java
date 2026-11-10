package com.example.eventmanager.Dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.eventmanager.Model.Event;

import java.util.List;

@Dao
public interface EventDao {
    @Insert
    long insertEvent(Event event);
    @Delete
    int deleteEvent(Event event);
    @Update
    int updateEvent(Event event); // This looks a little too simple to be true

    @Query("SELECT * FROM events WHERE event_id = :id")
    List<Event> getEvent(long id);

    @Query("SELECT * FROM events ORDER BY Name")
    List<Event> getAllEvents();
}
