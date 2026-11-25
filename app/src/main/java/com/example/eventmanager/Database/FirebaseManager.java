
package com.example.eventmanager.Database;

import static android.content.ContentValues.TAG;

import android.util.Log;

import com.example.eventmanager.Entity.Event;
import com.example.eventmanager.Entity.Session;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FirebaseManager {

    private final DatabaseReference db;

    public FirebaseManager() {
        FirebaseDatabase database = FirebaseDatabase.getInstance(
                "https://eventmanager-67957-default-rtdb.asia-southeast1.firebasedatabase.app/"
        );

        db = database.getReference();
    }

    // DEBUG: DO NOT USE
    public void testConnection() {

        Map<String, Object> testData = new HashMap<>();
        testData.put("message", "test db");

        db.child("connection_test")
                .child("test")
                .setValue(testData)
                .addOnSuccessListener(unused -> {
                    Log.d(TAG, "db works");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "db no work", e);
                });
    }

    public void createEvent(Event event) {

        db.child("events")
                .child(String.valueOf(event.event_id))
                .setValue(event);
    }
    public void deleteEvent(Event event, List<Session> sessions) {

        for (int i = 0; i < sessions.size(); i++){
            deleteSession(sessions.get(i));
        }

        db.child("events")
            .child(String.valueOf(event.event_id))
            .removeValue();
    }
    public void deleteSession(Session session){
        db.child("sessions")
                .child(String.valueOf(session.session_id))
                .removeValue();
    }
    public Task<Void> synchronizeEvents(List<Event> events) {

        Map<String, Object> updates = new HashMap<>();

        for (Event event : events) {

            updates.put(
                    "events/" + event.event_id,
                    event
            );
        }

        return db.updateChildren(updates);
    }

    public void createSession(Session session) {

        db.child("sessions")
                .child(String.valueOf(session.session_id))
                .setValue(session);
    }

    public Task<Void> synchronizeSessions(List<Session> sessions) {

        Map<String, Object> updates = new HashMap<>();

        for (Session session : sessions) {

            updates.put(
                    "sessions/" + session.session_id,
                    session
            );
        }

        return db.updateChildren(updates);
    }
}