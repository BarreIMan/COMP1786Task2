package com.example.eventmanager.Dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.eventmanager.Entity.Event;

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

    @Query("SELECT * FROM events WHERE Name = :eventName AND Date = :date")
    List<Event> getEvent(String eventName, String date);

    @Query("SELECT * FROM events ORDER BY Name")
    List<Event> getAllEvents();

    @Query("SELECT * FROM events WHERE needs_sync = 1")
    List<Event> getUnsyncedEvents();

    @Query("UPDATE events SET needs_sync = 0 WHERE event_id = :id")
    void markAsSynced(long id);
}
