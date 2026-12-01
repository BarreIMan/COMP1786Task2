package com.example.eventmanager.Activity;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.DialogFragment;
import androidx.room.Room;

import com.example.eventmanager.Database.AppDatabase;
import com.example.eventmanager.Database.FirebaseManager;
import com.example.eventmanager.Entity.Event;
import com.example.eventmanager.Entity.Session;
import com.example.eventmanager.Model.NetworkUtils;
import com.example.eventmanager.R;
import com.example.eventmanager.Scheduler.SyncScheduler;
import com.google.firebase.database.FirebaseDatabase;

import java.time.LocalDate;
import java.util.List;

public class DetailsActivity extends AppCompatActivity {
    Toolbar myToolBar;
    private AppDatabase appDatabase;
    FirebaseManager firebaseManager;
    NetworkUtils networkUtils;
    String[] EventTypes = {"Conference", "Workshop", "Seminar", "Social", "Other"};
    String[] EventStatus = {"Upcoming", "Completed", "Cancelled"};
    TextView eventDate;
    EditText eventNameInput;
    EditText eventLocationInput;
    EditText eventOrganiserInput;
    Spinner eventTypeSpinner;
    Spinner eventStatusSpinner;
    EditText eventEmailContactInput;
    EditText eventPhoneContactInput;
    EditText eventDescriptionInput;
    Event retrievedEvent;
    long event_id;

    public static class DatePickerFragment
            extends DialogFragment
            implements DatePickerDialog.OnDateSetListener {

        // Be cautious when passing month value around
        // Java's LocalDate counts from 1-12 for month while Android Studio counts 0-11
        @NonNull
        @Override
        public Dialog onCreateDialog(
                @Nullable Bundle savedInstanceState)
        {
            LocalDate d = LocalDate.now();
            int year = d.getYear();
            int month = d.getMonthValue();
            int day = d.getDayOfMonth();
            return new DatePickerDialog(getActivity(), this,
                    year, --month, day);
        }

        @Override
        public void onDateSet(DatePicker datePicker, int year, int month, int day)
        {
            LocalDate dob = LocalDate.of(year, ++month, day);
            ((DetailsActivity) getActivity()).updateEventDate(dob);
        }
    }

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

    public void updateEventDate(LocalDate dob) {
        eventDate.setText(dob.toString());
    }
    // Grab the stuff from Intent (gets from EventListActivity) and display it
    // On Edit, edit the item via eventDao
    // On Delete, delete the item via eventDao
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_details);

        appDatabase = Room
                .databaseBuilder(getApplicationContext(), AppDatabase.class, "room_db")
                .allowMainThreadQueries()
                .build();

        firebaseManager = new FirebaseManager();
        event_id = getIntent().getLongExtra("event_id", 1);
        networkUtils = new NetworkUtils();
        List<Event> events = appDatabase.eventDao().getEvent(event_id);

        if (events == null || events.isEmpty()) {
            Toast.makeText(this, "Event not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        retrievedEvent = events.get(0);

        myToolBar = findViewById(R.id.toolbar);
        setSupportActionBar(myToolBar);

        eventNameInput = findViewById(R.id.EventNameInput);
        eventLocationInput = findViewById(R.id.eventLocationInput);
        eventOrganiserInput = findViewById(R.id.eventOrganiserInput);
        eventDate = findViewById(R.id.dateInput);
        eventTypeSpinner = findViewById(R.id.EventTypeSpinner);
        eventStatusSpinner = findViewById(R.id.eventStatusSpinner);
        eventPhoneContactInput = findViewById(R.id.contactPhoneNumberInput);
        eventEmailContactInput = findViewById(R.id.contactEmailInput);
        eventDescriptionInput = findViewById(R.id.descriptionInput);

        ArrayAdapter<String> eventTypeAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                EventTypes
        );

        eventTypeSpinner.setAdapter(eventTypeAdapter);

        ArrayAdapter<String> eventStatusAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                EventStatus
        );

        eventStatusSpinner.setAdapter(eventStatusAdapter);

        loadDetails();

        eventDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DialogFragment newFragment = new DetailsActivity.DatePickerFragment();
                newFragment.show(getSupportFragmentManager(), "datePicker");
            }
        });

        Button deleteButton = findViewById(R.id.DeleteButton);

        deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = eventNameInput.getText().toString().trim();
                String location = eventLocationInput.getText().toString().trim();
                String organiser = eventOrganiserInput.getText().toString().trim();
                String date = eventDate.getText().toString().trim();
                String type = eventTypeSpinner.getSelectedItem().toString().trim();
                String status = eventStatusSpinner.getSelectedItem().toString().trim();
                String phoneNumber = eventPhoneContactInput.getText().toString().trim();
                String description = eventDescriptionInput.getText().toString().trim();
                String email = eventEmailContactInput.getText().toString().trim();


                new AlertDialog.Builder(DetailsActivity.this)
                        .setTitle("Confirm Event Delete")
                        .setMessage(
                                "Are you sure you want to delete this event?\n\n" +
                                        "Details:\n" +
                                        "Name: " + name + "\n" +
                                        "Location: " + location + "\n" +
                                        "Organiser: " + organiser + "\n" +
                                        "Date: " + date + "\n" +
                                        "Type: " + type + "\n" +
                                        "Status: " + status + "\n" +
                                        "Phone: " + phoneNumber + "\n" +
                                        "Email: " + email + "\n" +
                                        "Description: " + description
                        )
                        .setPositiveButton("Confirm", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                List<Session> linkedSessions = appDatabase.sessionDao().getSessionsByEvent(retrievedEvent.event_id);

                                for (int i = 0; i < linkedSessions.size(); i++){
                                    appDatabase.sessionDao().markAsDeleted(linkedSessions.get(i).session_id);
                                }
                                appDatabase.eventDao().markAsDeleted(retrievedEvent.event_id);
//                                firebaseManager.deleteEvent(retrievedEvent, linkedSessions);
//                                appDatabase.eventDao().deleteEvent(retrievedEvent);
                                SyncScheduler.runSyncNow(DetailsActivity.this);

                                Toast.makeText(
                                        DetailsActivity.this,
                                        "Deleted Event.",
                                        Toast.LENGTH_SHORT
                                ).show();


                                SyncScheduler.runSyncNow(DetailsActivity.this);

                                Toast.makeText(
                                        DetailsActivity.this,
                                        "Deleted event.",
                                        Toast.LENGTH_SHORT
                                ).show();

                                Intent i = new Intent(DetailsActivity.this, MainActivity.class);
                                startActivity(i);
                            }
                        })
                        .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                        .show();
            }
        });

        Button editButton = findViewById(R.id.EditButton);

        editButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String name = eventNameInput.getText().toString().trim();
                String location = eventLocationInput.getText().toString().trim();
                String organiser = eventOrganiserInput.getText().toString().trim();
                String date = eventDate.getText().toString().trim();
                String type = eventTypeSpinner.getSelectedItem().toString().trim();
                String status = eventStatusSpinner.getSelectedItem().toString().trim();
                String phoneNumber = eventPhoneContactInput.getText().toString().trim();
                String description = eventDescriptionInput.getText().toString().trim();
                String email = eventEmailContactInput.getText().toString().trim();

                // Validate required fields
                if (name.isEmpty() || location.isEmpty() ||
                        organiser.isEmpty() || date.isEmpty() ||
                        type.isEmpty() || status.isEmpty()) {

                    Toast.makeText(
                            DetailsActivity.this,
                            "Please fill in all required fields!",
                            Toast.LENGTH_SHORT
                    ).show();

                    return;
                }

                // Show confirmation dialog
                new AlertDialog.Builder(DetailsActivity.this)
                        .setTitle("Confirm Event Edit")
                        .setMessage(
                                "Are you sure you want to save these changes?\n\n" +
                                        "Details:\n" +
                                        "Name: " + name + "\n" +
                                        "Location: " + location + "\n" +
                                        "Organiser: " + organiser + "\n" +
                                        "Date: " + date + "\n" +
                                        "Type: " + type + "\n" +
                                        "Status: " + status + "\n" +
                                        "Phone: " + phoneNumber + "\n" +
                                        "Email: " + email + "\n" +
                                        "Description: " + description
                        )
                        .setPositiveButton("Confirm", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {

                                retrievedEvent.Name = name;
                                retrievedEvent.Location = location;
                                retrievedEvent.Organiser = organiser;
                                retrievedEvent.Date = date;
                                retrievedEvent.Type = type;
                                retrievedEvent.Status = status;
                                retrievedEvent.Email = email;
                                retrievedEvent.Phone = phoneNumber;
                                retrievedEvent.Description = description;
                                retrievedEvent.needsSync = true;

                                appDatabase.eventDao().updateEvent(retrievedEvent);

//                                if (networkUtils.isInternetAvailable(DetailsActivity.this))
//                                {
//                                    firebaseManager.updateEvent(retrievedEvent);
//                                }
                                SyncScheduler.runSyncNow(DetailsActivity.this);

                                Toast.makeText(
                                        DetailsActivity.this,
                                        "Edited Event.",
                                        Toast.LENGTH_SHORT
                                ).show();

                                loadDetails();
                            }
                        })
                        .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                        .show();
            }
        });

        Button sessionsButton = findViewById(R.id.sessionsButton);
        sessionsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(DetailsActivity.this, SessionList.class);
                i.putExtra("event_id", retrievedEvent.event_id);
                startActivity(i);
            }
        });

        Button goToEventListButton = findViewById(R.id.goToEventListFromEventDetails);
        goToEventListButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(DetailsActivity.this, EventListActivity.class);
                startActivity(i);
            }
        });
    }

    public void loadDetails(){
        List<Event> events = appDatabase.eventDao().getEvent(event_id);
        retrievedEvent = events.get(0);

        eventNameInput.setText(retrievedEvent.Name);
        eventLocationInput.setText(retrievedEvent.Location);
        eventOrganiserInput.setText(retrievedEvent.Organiser);
        eventDate.setText(retrievedEvent.Date);
        eventPhoneContactInput.setText(retrievedEvent.Phone);
        eventEmailContactInput.setText(retrievedEvent.Email);
        eventDescriptionInput.setText(retrievedEvent.Description);

        for (int i = 0; i < EventTypes.length; i++){
            if (retrievedEvent.Type == EventTypes[i]){
                eventTypeSpinner.setSelection(i);
                break;
            }
        }

        for (int i = 0; i < EventStatus.length; i++){
            if (retrievedEvent.Status == EventStatus[i]){
                eventStatusSpinner.setSelection(i);
                break;
            }
        }
    }
}