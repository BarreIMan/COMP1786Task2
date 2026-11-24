package com.example.eventmanager.Database;

// /database/AppDatabase.java
import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.example.eventmanager.Dao.EventDao;
import com.example.eventmanager.Dao.SessionDao;
import com.example.eventmanager.Entity.Event;
import com.example.eventmanager.Entity.Session;

@Database(entities = {
        Event.class,
        Session.class
        },
        version = 9)
public abstract class AppDatabase extends RoomDatabase {
    public abstract EventDao eventDao();
    public abstract SessionDao sessionDao();
}