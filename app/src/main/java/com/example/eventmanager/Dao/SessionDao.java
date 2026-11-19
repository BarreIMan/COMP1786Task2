package com.example.eventmanager.Dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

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
    @Query("SELECT * FROM sessions WHERE event_id = :eventId")
    List<Session> getSessionsByEvent(long eventId);
    @Query("SELECT * FROM sessions ORDER BY event_id")
    List<Session> getAll();
    @Query("SELECT * FROM sessions WHERE session_id = :id")
    List<Session> getSession(Long id);
}
