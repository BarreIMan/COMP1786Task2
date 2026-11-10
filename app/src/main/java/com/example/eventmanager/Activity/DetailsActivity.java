package com.example.eventmanager.Activity;

import android.app.DatePickerDialog;
import android.app.Dialog;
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
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.DialogFragment;
import androidx.room.Room;

import com.example.eventmanager.Database.AppDatabase;
import com.example.eventmanager.Model.Event;
import com.example.eventmanager.R;

import java.sql.Array;
import java.time.LocalDate;
import java.util.List;

public class DetailsActivity extends AppCompatActivity {
    Toolbar myToolBar;
    private AppDatabase appDatabase;
    String[] EventTypes = {"Conference", "Workshop", "Seminar", "Social", "Other"};
    String[] EventStatus = {"Upcoming", "Completed", "Cancelled"};
    TextView eventDate;
    EditText eventNameInput;
    EditText eventLocationInput;
    EditText eventOrganiserInput;
    Spinner eventTypeSpinner;
    Spinner eventStatusSpinner;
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

        //OnCreate
        event_id = getIntent().getLongExtra("event_id", -1);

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
                appDatabase.eventDao().deleteEvent(retrievedEvent);

                Toast.makeText(
                        DetailsActivity.this,
                        "Deleted event.",
                        Toast.LENGTH_SHORT
                ).show();

                Intent i = new Intent(DetailsActivity.this, MainActivity.class);
                startActivity(i);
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

                retrievedEvent.Name = name;
                retrievedEvent.Location = location;
                retrievedEvent.Organiser = organiser;
                retrievedEvent.Date = date;
                retrievedEvent.Type = type;
                retrievedEvent.Status = status;

                appDatabase.eventDao().updateEvent(retrievedEvent);

                Toast.makeText(
                        DetailsActivity.this,
                        "Edited Event.",
                        Toast.LENGTH_SHORT
                ).show();
                loadDetails();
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