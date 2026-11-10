package com.example.eventmanager.Model;

import java.io.Serializable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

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

    @Override
    public String toString(){
        return Name;
    }
}
