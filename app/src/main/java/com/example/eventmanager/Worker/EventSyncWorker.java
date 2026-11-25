package com.example.eventmanager.Worker;

import static android.content.ContentValues.TAG;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.room.Room;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.eventmanager.Database.AppDatabase;
import com.example.eventmanager.Database.FirebaseManager;
import com.example.eventmanager.Entity.Event;
import com.example.eventmanager.Entity.Session;
import com.google.android.gms.tasks.Tasks;

import java.util.List;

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
        Log.d(TAG, "================================");
        Log.d(TAG, "WORKER STARTED");
        Log.d(TAG, "================================");
        try {

            AppDatabase database = Room
            .databaseBuilder(getApplicationContext(), AppDatabase.class, "room_db")
            .allowMainThreadQueries()
            .fallbackToDestructiveMigration()
            .build();

            List<Event> events = database.eventDao().getUnsyncedEvents();
            List<Event> deletedEvents = database.eventDao().getDeletedEvents();
            List<Session> sessions = database.sessionDao().getUnsyncedSessions();


            if (events.isEmpty() && sessions.isEmpty() && deletedEvents.isEmpty()) {
                return Result.success();
            }
            FirebaseManager firebaseManager =
                    new FirebaseManager();

            AppDatabase appDatabase = Room
                    .databaseBuilder(getApplicationContext(), AppDatabase.class, "room_db")
                    .allowMainThreadQueries()
                    .fallbackToDestructiveMigration()
                    .build();

            Tasks.await(
                    firebaseManager.synchronizeEvents(events)
            );

            Tasks.await(
                    firebaseManager.synchronizeSessions(sessions)
            );

            for (Event event : events) {
                database.eventDao().markAsSynced(event.event_id);
            }

            for (Session session : sessions) {
                database.sessionDao().markAsSynced(session.session_id);
            }

            for (Event deletedEvent : deletedEvents) {
                List<Session> linkedSessions = appDatabase.sessionDao().getSessionsByEvent(deletedEvent.event_id);

                firebaseManager.deleteEvent(deletedEvent, linkedSessions);
                appDatabase.eventDao().deleteEvent(deletedEvent);
            }
            List<Session> deletedSessions = database.sessionDao().getDeletedSessions();
            if (deletedSessions.isEmpty()) {
                return Result.success();
            }

            for (Session deletedSession : deletedSessions) {
                firebaseManager.deleteSession(deletedSession);
                appDatabase.sessionDao().deleteSession(deletedSession);
            }
            return Result.success();
        } catch (Exception e) {

            e.printStackTrace();
            return Result.retry();
        }
    }
}
