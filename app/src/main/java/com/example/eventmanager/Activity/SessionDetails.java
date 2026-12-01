package com.example.eventmanager.Activity;

import android.app.Dialog;
import android.app.TimePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.DialogFragment;
import androidx.room.Room;

import com.example.eventmanager.Database.AppDatabase;
import com.example.eventmanager.Database.FirebaseManager;
import com.example.eventmanager.Entity.Event;
import com.example.eventmanager.Entity.Session;
import com.example.eventmanager.R;
import com.example.eventmanager.Scheduler.SyncScheduler;

import java.util.Calendar;
import java.util.List;

public class SessionDetails extends AppCompatActivity {

    AppDatabase appDatabase;
    Spinner sessionTypeSpinner;
    EditText nameInput;
    EditText speakerInput;
    TextView sessionTime;
    EditText descriptionInput;
    EditText roomInput;
    long event_id;
    String[] SessionTypes = {"Workshop", "Presentation", "Panel Discussion", "Networking", "Keynote", "Others"};
    Toolbar myToolBar;
    Session retrievedSession;
    FirebaseManager firebaseManager;
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item){
        if (item.getItemId() == R.id.itemEventList){
            Intent i = new Intent(this, EventListActivity.class);
            startActivity(i);

            return true;
        }
        if (item.getItemId() == R.id.itemEventForm){
            Intent i = new Intent(this, MainActivity.class);
            startActivity(i);

            return true;
        }
        else {
            return super.onOptionsItemSelected(item);
        }
    }
    public static class TimePickerFragment extends DialogFragment
            implements TimePickerDialog.OnTimeSetListener {

        @NonNull
        @Override
        public Dialog onCreateDialog(Bundle savedInstanceState) {

            // Get current time
            Calendar calendar = Calendar.getInstance();

            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);

            // Create time picker
            return new TimePickerDialog(
                    requireActivity(),
                    this,
                    hour,
                    minute,
                    true // 24-hour format
            );
        }
        @Override
        public void onTimeSet(android.widget.TimePicker view,
                              int hourOfDay,
                              int minute) {
            ((SessionDetails) requireActivity())
                    .updateEventTime(hourOfDay, minute);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_session_details);
        myToolBar = findViewById(R.id.toolbar);
        setSupportActionBar(myToolBar);
        appDatabase = Room
                .databaseBuilder(getApplicationContext(), AppDatabase.class, "room_db")
                .allowMainThreadQueries()
                .build();
        nameInput = findViewById(R.id.SessionNameInput);
        speakerInput = findViewById(R.id.speakerInput);
        descriptionInput = findViewById(R.id.sessionDescriptionInput);
        roomInput = findViewById(R.id.RoomInput);
        sessionTime = findViewById(R.id.timeInput);
        sessionTypeSpinner = findViewById(R.id.sessionTypeSpinner);
        firebaseManager = new FirebaseManager();
        sessionTime.setOnClickListener(v -> showTimePicker());

        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                SessionTypes
        );


        sessionTypeSpinner.setAdapter(typeAdapter);

        Long session_id = getIntent().getLongExtra("session_id", 1);

        List<Session> sessions = appDatabase.sessionDao().getSession(session_id);

        if (sessions == null || sessions.isEmpty()) {
            Toast.makeText(this, "Session not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        retrievedSession = sessions.get(0);
        loadSession(retrievedSession);
        Button deleteButton = findViewById(R.id.deleteSessionButton);
        deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new AlertDialog.Builder(SessionDetails.this)
                        .setTitle("Confirm Event Creation")
                        .setMessage("Are you sure you want to delete this session?\n\n" +
                                "Details:\n" +
                                "Name: " + nameInput.getText().toString().trim() + "\n" +
                                "Description: " + descriptionInput.getText().toString().trim() + "\n" +
                                "Room: " + roomInput.getText().toString().trim() + "\n" +
                                "Speaker: " + speakerInput.getText().toString().trim() + "\n" +
                                "Time: " + sessionTime.getText().toString().trim() + "\n" +
                                "Type: " + sessionTypeSpinner.getSelectedItem().toString().trim()
                        )
                        .setPositiveButton("Confirm", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int i) {
                                appDatabase.sessionDao().markAsDeleted(retrievedSession.session_id);
                                appDatabase.sessionDao().markAsUnsynced(retrievedSession.session_id);

                                SyncScheduler.runSyncNow(SessionDetails.this);

                                Toast.makeText(
                                        SessionDetails.this,
                                        "Deleted session.",
                                        Toast.LENGTH_SHORT
                                ).show();

                                Intent intent = new Intent(SessionDetails.this, SessionList.class);
                                intent.putExtra("event_id", retrievedSession.event_id);
                                startActivity(intent);
                            }
                        })

                        .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int i) {
                                loadSession(retrievedSession);
                                dialog.dismiss();
                            }
                        }
                    )
                .show();
            }
        });

        Button editButton = findViewById(R.id.editSessionButton);
        editButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                new AlertDialog.Builder(SessionDetails.this)
                        .setTitle("Confirm Event Creation")
                        .setMessage("Are you sure you want to edit this session?\n\n" +
                                "Details:\n" +
                                "Name: " + nameInput.getText().toString().trim() + "\n" +
                                "Description: " + descriptionInput.getText().toString().trim() + "\n" +
                                "Room: " + roomInput.getText().toString().trim() + "\n" +
                                "Speaker: " + speakerInput.getText().toString().trim() + "\n" +
                                "Time: " + sessionTime.getText().toString().trim() + "\n" +
                                "Type: " + sessionTypeSpinner.getSelectedItem().toString().trim()
                        )
                        .setPositiveButton("Confirm", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int i) {
                                String name = nameInput.getText().toString().trim();
                                String time = sessionTime.getText().toString().trim();

                                if (name.isEmpty() || time.isEmpty()) {
                                    Toast.makeText(
                                            SessionDetails.this,
                                            "Name and Time cannot be empty!",
                                            Toast.LENGTH_SHORT
                                    ).show();
                                    return;
                                }

                                retrievedSession.name = nameInput.getText().toString().trim();
                                retrievedSession.Description = descriptionInput.getText().toString().trim();
                                retrievedSession.Room = roomInput.getText().toString().trim();
                                retrievedSession.Speaker = speakerInput.getText().toString().trim();
                                retrievedSession.time = sessionTime.getText().toString().trim();
                                retrievedSession.Type = sessionTypeSpinner.getSelectedItem().toString().trim();
                                retrievedSession.needsSync = true;

                                appDatabase.sessionDao().updateSession(retrievedSession);
                                SyncScheduler.runSyncNow(SessionDetails.this);

                                Toast.makeText(
                                        SessionDetails.this,
                                        "Edited Session.",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        })

                        .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int i) {
                                loadSession(retrievedSession);
                                dialog.dismiss();
                            }
                        })
                        .show();
            }
        });

        Button returnButton = findViewById(R.id.returnToSessionListButton);
        returnButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(SessionDetails.this, SessionList.class);
                i.putExtra("event_id", retrievedSession.event_id);
                startActivity(i);
            }
        });
    }

    public void showTimePicker() {
        DialogFragment fragment = new SessionFormActivity.TimePickerFragment();
        fragment.show(getSupportFragmentManager(), "timePicker");
    }
    public void updateEventTime(int hour, int minute) {

        String time = String.format(
                java.util.Locale.getDefault(),
                "%02d:%02d",
                hour,
                minute
        );

        sessionTime.setText(time);
    }
    public void loadSession(Session session){
        nameInput.setText(session.name);
        roomInput.setText(session.Room);
        speakerInput.setText(session.Speaker);
        sessionTime.setText(session.time);
        descriptionInput.setText(session.Description);

        for (int i = 0; i < SessionTypes.length; i++){
            if (session.Type == SessionTypes[i]){
                sessionTypeSpinner.setSelection(i);
                break;
            }
        }
    }
}