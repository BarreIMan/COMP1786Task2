package com.example.eventmanager.Dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.eventmanager.Entity.Event;
import com.example.eventmanager.Entity.Session;

import java.util.List;
@Dao
public interface SessionDao {
    @Insert
    long insertSession(Session session);
    @Delete
    int deleteSession(Session session);
    @Update
    int updateSession(Session session);
    @Query("SELECT * FROM sessions WHERE event_id = :eventId AND deleted != 1")
    List<Session> getSessionsByEvent(long eventId);
    @Query("SELECT * FROM sessions ORDER BY event_id")
    List<Session> getAll();
    @Query("SELECT * FROM sessions WHERE session_id = :id AND deleted != 1")
    List<Session> getSession(Long id);
    @Query("UPDATE sessions SET deleted = 1 WHERE session_id = :id")
    void markAsDeleted(long id);
    @Query("SELECT * FROM sessions WHERE deleted = 1")
    List<Session> getDeletedSessions();
    @Query("SELECT * FROM sessions WHERE needs_sync = 1")
    List<Session> getUnsyncedSessions();
    @Query("UPDATE sessions SET needs_sync = 0 WHERE session_id = :id")
    void markAsSynced(long id);
    @Query("UPDATE sessions SET needs_sync = 1 WHERE session_id = :id")
    void markAsUnsynced(long id);
}
