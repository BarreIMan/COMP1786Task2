package com.example.eventmanager.Activity;

import android.app.AlertDialog;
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
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.DialogFragment;
import androidx.room.Room;

import com.example.eventmanager.Database.AppDatabase;
import com.example.eventmanager.Entity.Event;
import com.example.eventmanager.Entity.Session;
import com.example.eventmanager.R;
import com.example.eventmanager.Scheduler.SyncScheduler;

import java.util.Calendar;

public class SessionFormActivity extends AppCompatActivity {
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
            ((SessionFormActivity) requireActivity())
                    .updateEventTime(hourOfDay, minute);
        }
    }

        @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_session_form);

        myToolBar = findViewById(R.id.toolbar);
        setSupportActionBar(myToolBar);
        appDatabase = Room
                .databaseBuilder(getApplicationContext(), AppDatabase.class, "room_db")
                .allowMainThreadQueries()
                .fallbackToDestructiveMigration()
                .build();


        nameInput = findViewById(R.id.SessionNameInput);
        speakerInput = findViewById(R.id.speakerInput);
        descriptionInput = findViewById(R.id.sessionDescriptionInput);
        roomInput = findViewById(R.id.RoomInput);
        sessionTime = findViewById(R.id.timeInput);
        event_id = getIntent().getLongExtra("event_id", 1);
        sessionTypeSpinner = findViewById(R.id.sessionTypeSpinner);

        sessionTime.setOnClickListener(v -> showTimePicker());

        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                SessionTypes
        );


        sessionTypeSpinner.setAdapter(typeAdapter);

        Button confirmButton = findViewById(R.id.confirmSessionCreateButton);

        confirmButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onConfirm();
            }
        });

        Button returnButton = findViewById(R.id.returnToSessionListButton);
        returnButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(SessionFormActivity.this, SessionList.class);
                i.putExtra("event_id", event_id);
                startActivity(i);
            }
        });

    }


    public void onConfirm() {

        String name = nameInput.getText().toString().trim();
        String type = sessionTypeSpinner.getSelectedItem().toString().trim();
        String speaker = speakerInput.getText().toString().trim();
        String time = sessionTime.getText().toString().trim();
        String room = roomInput.getText().toString().trim();
        String description = descriptionInput.getText().toString().trim();

        // Validate required fields
        if (name.isEmpty() || time == "Click me to change time") {

            Toast.makeText(
                    this,
                    "Please fill in all required fields (name, time)!",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Show confirmation dialog
        new AlertDialog.Builder(this)
                .setTitle("Confirm Session Creation")
                .setMessage("Are you sure you want to create this session?\n\n"
                        + "Details:\n"
                        + "Name: " + name +
                        "\nType: " + type +
                        "\nSpeaker: " + speaker +
                        "\nTime: " + time +
                        "\nRoom: " + room +
                        "\nDescription: " + description
                )
                .setPositiveButton("Confirm", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int i) {

                        Session session = createSession(
                                name, type, speaker, time, room, description
                        );

                        appDatabase.sessionDao().insertSession(session);
                        SyncScheduler.runSyncNow(SessionFormActivity.this);

                        Toast.makeText(
                                SessionFormActivity.this,
                                "Session created successfully!",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int i) {
                        dialog.dismiss();
                    }
                })
                .show();
    }

    public Session createSession(String name, String type, String Speaker, String time, String Room, String Description){
        Session session = new Session();

        session.name = name;
        session.Type = type;
        session.time = time;
        session.Speaker = Speaker;
        session.Room = Room;
        session.Description = Description;
        session.event_id = event_id;

        return session;
    }

    public void showTimePicker() {
        DialogFragment fragment = new TimePickerFragment();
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
}