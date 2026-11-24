package com.example.eventmanager.Entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.google.firebase.database.Exclude;

@Entity(tableName = "events")
public class Event {
    @PrimaryKey(autoGenerate = true)
    public long event_id;
    public String Name;
    public String Location;
    public String Type;
    public String Organiser;
    public String Date;
    public String Status;
    public String Email;
    public String Phone;
    public String Description;
    @Exclude
    @ColumnInfo(name = "needs_sync")
    public boolean needsSync = true;
    @Exclude
    @ColumnInfo(name = "deleted")
    public boolean deleted = false;
}
