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

    @Query("SELECT * FROM events WHERE event_id = :id AND deleted != 1")
    List<Event> getEvent(long id);

    @Query("SELECT * FROM events WHERE Name = :eventName AND Date = :date AND deleted != 1")
    List<Event> getEvent(String eventName, String date);

    @Query("SELECT * FROM events WHERE deleted != 1 ORDER BY Name" )
    List<Event> getAllEvents();

    @Query("SELECT * FROM events WHERE needs_sync = 1")
    List<Event> getUnsyncedEvents();

    @Query("UPDATE events SET needs_sync = 0 WHERE event_id = :id")
    void markAsSynced(long id);
    @Query("UPDATE events SET needs_sync = 1 WHERE event_id = :id")
    void markAsUnsynced(long id);
    @Query("SELECT * FROM events WHERE deleted = 1")
    List<Event> getDeletedEvents();
    @Query("UPDATE events SET deleted = 1 WHERE event_id = :id")
    void markAsDeleted(long id);
}
