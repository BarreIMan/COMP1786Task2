package com.example.eventmanager.Entity;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import com.google.firebase.database.Exclude;

@Entity(
    tableName = "sessions",
    foreignKeys = {
        @ForeignKey(
            entity = Event.class,
            parentColumns = "event_id",
            childColumns = "event_id",
            onDelete = ForeignKey.CASCADE
        )
    },
    indices = {@Index("event_id")} // This improves performance for some reason
)

public class Session {
    @PrimaryKey(autoGenerate = true)
    public long session_id;
    public long event_id;
    public String name;
    public String time;
    public String Speaker;
    public String Room;
    public String Type;
    public String Description;

    @Exclude
    @ColumnInfo(name = "needs_sync")
    public boolean needsSync = true;
    @ColumnInfo(name = "deleted")
    public boolean deleted = false;
}
