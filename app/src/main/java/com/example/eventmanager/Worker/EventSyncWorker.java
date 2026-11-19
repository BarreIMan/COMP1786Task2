package com.example.eventmanager.Worker;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Room;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.eventmanager.Database.AppDatabase;
import com.example.eventmanager.Database.FirebaseManager;
import com.example.eventmanager.Entity.Event;
import com.google.android.gms.tasks.Tasks;

public class EventSyncWorker extends Worker {

    public EventSyncWorker(
            @NonNull Context context,
            @NonNull WorkerParameters params
    ) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {

        try {

            AppDatabase database = Room
            .databaseBuilder(getApplicationContext(), AppDatabase.class, "room_db")
            .allowMainThreadQueries()
            .fallbackToDestructiveMigration()
            .build();

            var events = database.eventDao().getUnsyncedEvents();

            if (events.isEmpty()) {
                return Result.success();
            }
            FirebaseManager firebaseManager =
                    new FirebaseManager();

            Tasks.await(
                    firebaseManager.synchronizeEvents(events)
            );

            for (Event event : events) {
                database.eventDao().markAsSynced(event.event_id);
            }

            return Result.success();
        } catch (Exception e) {

            e.printStackTrace();
            return Result.retry();
        }
    }
}
