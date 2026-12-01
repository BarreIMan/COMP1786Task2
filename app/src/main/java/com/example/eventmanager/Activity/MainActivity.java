package com.example.eventmanager.Activity;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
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

import androidx.appcompat.widget.Toolbar;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.DialogFragment;
import androidx.room.Room;

import com.example.eventmanager.Database.AppDatabase;
import com.example.eventmanager.Database.FirebaseManager;
import com.example.eventmanager.Entity.Event;
import com.example.eventmanager.Model.NetworkUtils;
import com.example.eventmanager.R;
import com.example.eventmanager.Scheduler.SyncScheduler;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    Toolbar myToolBar;
    private AppDatabase appDatabase;
    String[] EventTypes = {"Conference", "Workshop", "Seminar", "Social", "Other"};
    String[] EventStatus = {"Upcoming", "Completed", "Cancelled"};
    TextView eventDate;
    EditText eventNameInput;
    EditText eventLocationInput;
    EditText eventOrganiserInput;
    EditText eventEmailContactInput;
    EditText eventPhoneContactInput;
    EditText eventDescriptionInput;
    Spinner eventTypeSpinner;
    Spinner eventStatusSpinner;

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
        else {
            return super.onOptionsItemSelected(item);
        }
    }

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
            // This is just possible SDK Version mismatch, ignore them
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

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            String formattedDate = dob.format(formatter);
            ((MainActivity) getActivity()).updateEventDate(formattedDate);
        }
    }

    public void updateEventDate(String dob) {
        eventDate.setText(dob);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        FirebaseManager manager = new FirebaseManager();
//        manager.testConnection(); // DEBUG

        SyncScheduler.schedulePeriodicSync(this);
        SyncScheduler.runSyncNow(this);

        appDatabase = Room
                .databaseBuilder(getApplicationContext(), AppDatabase.class, "room_db")
                .allowMainThreadQueries()
                .fallbackToDestructiveMigration()
                .build();

        myToolBar = findViewById(R.id.toolbar);
        setSupportActionBar(myToolBar);

        eventNameInput = findViewById(R.id.EventNameInput);
        eventLocationInput = findViewById(R.id.eventLocationInput);
        eventOrganiserInput = findViewById(R.id.eventOrganiserInput);
        eventDate = findViewById(R.id.dateInput);
        eventTypeSpinner = findViewById(R.id.EventTypeSpinner);
        eventPhoneContactInput = findViewById(R.id.contactPhoneNumberInput);
        eventEmailContactInput = findViewById(R.id.contactEmailInput);
        eventDescriptionInput = findViewById(R.id.descriptionInput);

        ArrayAdapter<String> eventTypeAdapter =
                new ArrayAdapter<String>(
                        this,
                        android.R.layout.simple_spinner_dropdown_item,
                        EventTypes
                );

        eventTypeSpinner.setAdapter(eventTypeAdapter);

        eventStatusSpinner = findViewById(R.id.eventStatusSpinner);

        ArrayAdapter<String> eventStatusAdapter =
                new ArrayAdapter<String>(
                        this,
                        android.R.layout.simple_spinner_dropdown_item,
                        EventStatus
                );
        eventStatusSpinner.setAdapter(eventStatusAdapter);

        eventDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DialogFragment newFragment = new DatePickerFragment();
                newFragment.show(getSupportFragmentManager(), "datePicker");
            }
        });

        Button confirmButton = findViewById(R.id.ConfirmButton);
        confirmButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getInputs();
            }
        });

        Button goToEventList = findViewById(R.id.goToEventList);

        goToEventList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(MainActivity.this, EventListActivity.class);
                startActivity(i);
            }
        });
    }

    public void getInputs() {
        String name = eventNameInput.getText().toString().trim();
        String location = eventLocationInput.getText().toString().trim();
        String organiser = eventOrganiserInput.getText().toString().trim();
        String date = eventDate.getText().toString().trim();
        String email = eventEmailContactInput.getText().toString().trim();
        String type = eventTypeSpinner.getSelectedItem().toString().trim();
        String status = eventStatusSpinner.getSelectedItem().toString().trim();
        String phoneNumber = eventPhoneContactInput.getText().toString().trim();
        String description = eventDescriptionInput.getText().toString().trim();

        if (name.isEmpty() || location.isEmpty() ||
                organiser.isEmpty() || date.isEmpty()) {
            Toast.makeText(
                    this,
                    "Please fill in required fields.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (!email.isEmpty()) {
            if (!isValidEmail(email)) {
                Toast.makeText(
                        this,
                        "Please enter a valid email address.",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }
        }

        if (!isValidDate(date)) {
            Toast.makeText(
                    this,
                    "Please enter a valid date.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (!isValidPhoneContact(phoneNumber)) {
            Toast.makeText(
                    this,
                    "Please enter a valid phone number (max 11 characters).",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        List<Event> foundEvent = appDatabase.eventDao().getEvent(name, date);
        if (foundEvent.size() > 0) {
            Toast.makeText(
                    this,
                    "Event already exists.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Confirm Event Creation")
                .setMessage("Are you sure you want to create this event?\n\n"
                        + "Details: \n"
                        + name +
                        "\n" + "Type: " + type +
                        "\n" + "Date: " + date +
                        "\n" + "Location: " + location +
                        "\n" + "Organiser: " + organiser +
                        "\n" + "Status: " + status +
                        "\n" + "Email contact: " + email +
                        "\n" + "Phone Contact" + phoneNumber +
                        "\n" + "Description" + description
                )
                .setPositiveButton("Confirm", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int i) {
                        Event event = createEvent(name, location, organiser, type, date, status, phoneNumber, email, description);
                        long eventId = appDatabase.eventDao().insertEvent(event);
                        SyncScheduler.runSyncNow(MainActivity.this);
                        Toast.makeText(
                                MainActivity.this,
                                "Event created.",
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

    public boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

        return email.matches(emailRegex);
    }
    public boolean isValidDate(String date) {
        String dateRegex = "^\\d{2}-\\d{2}-\\d{4}$";
        return date.matches(dateRegex);
    }

    public boolean isValidPhoneContact(String contact) {
        if (contact.length() > 11){
            return false;
        }
        return true;
    }
    public Event createEvent(String Name, String Location, String Organiser, String Type, String Date, String Status, String Phone, String Email, String Description)
    {
        Event event = new Event();

        event.Date = Date;
        event.Name = Name;
        event.Status = Status;
        event.Location = Location;
        event.Organiser = Organiser;
        event.Type = Type;
        event.Email = Email;
        event.Phone = Phone;
        event.Description = Description;

        return event;
    }
}