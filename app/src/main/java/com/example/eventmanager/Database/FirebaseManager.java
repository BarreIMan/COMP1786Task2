package com.example.eventmanager.Database;

import static android.content.ContentValues.TAG;

import android.util.Log;

import com.example.eventmanager.Entity.Event;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FirebaseManager {

    private final FirebaseFirestore db;

    public FirebaseManager() {
        db = FirebaseFirestore.getInstance();
        Log.d(TAG, "FirebaseFirestore instance initialized");
    }

    // DEBUG
    public void testConnection() {

        db.collection("connection_test")
                .document("test")
                .set(java.util.Collections.singletonMap(
                        "message", "Hello Firestore!"
                ))
                .addOnSuccessListener(unused -> {
                    Log.d(TAG, "SUCCESS: Successfully wrote to Firestore!");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "FAILED: Could not write to Firestore", e);
                });
    }
    // Manually update the columns in this method whenever you add a new column because it sure isn't gonna update itself lol
    // Handles both updating Events and deleting them
    public Task<Void> synchronizeEvents(
            List<Event> events
//            List<DeletedEvent> deletedEvents
    ) {

        WriteBatch batch = db.batch();

        for (Event event : events) {

            Map<String, Object> data = new HashMap<>();

            data.put("Name", event.Name);
            data.put("Status", event.Status);
            data.put("Description", event.Description);
            data.put("Location", event.Location);
            data.put("Organiser", event.Organiser);
            data.put("Type", event.Type);
            data.put("Date", event.Date);
            data.put("Email", event.Email);
            data.put("Phone", event.Phone);

            String documentId = String.valueOf(event.event_id);

            batch.set(
                    db.collection("events").document(documentId),
                    data
            );
        }

//        for (DeletedEvent deleted : deletedEvents) {
//
//            String documentId = String.valueOf(deleted.eventId);
//
//            batch.delete(
//                    db.collection("events").document(documentId)
//            );
//        }

        return batch.commit();
    }

}
