package com.example.eventmanager.Activity;

import android.app.AlertDialog;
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

import androidx.appcompat.widget.Toolbar;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.DialogFragment;
import androidx.room.Room;

import com.example.eventmanager.Database.AppDatabase;
import com.example.eventmanager.Model.Event;
import com.example.eventmanager.R;

import java.time.LocalDate;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    ArrayList<Event> eventList = new ArrayList<Event>();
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
            ((MainActivity) getActivity()).updateEventDate(dob);
        }
    }

    public void updateEventDate(LocalDate dob) {
        eventDate.setText(dob.toString());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        appDatabase = Room
                .databaseBuilder(getApplicationContext(), AppDatabase.class, "room_db")
                .allowMainThreadQueries()
                .build();

        myToolBar = findViewById(R.id.toolbar);
        setSupportActionBar(myToolBar);

        eventNameInput = findViewById(R.id.EventNameInput);
        eventLocationInput = findViewById(R.id.eventLocationInput);
        eventOrganiserInput = findViewById(R.id.eventOrganiserInput);
        eventDate = findViewById(R.id.dateInput);
        eventTypeSpinner = findViewById(R.id.EventTypeSpinner);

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
    }

    public void getInputs()
    {
        String name = eventNameInput.getText().toString().trim();
        String location = eventLocationInput.getText().toString().trim();
        String organiser = eventOrganiserInput.getText().toString().trim();
        String date = eventDate.getText().toString().trim();
        String type = eventTypeSpinner.getSelectedItem().toString().trim();
        String status = eventStatusSpinner.getSelectedItem().toString().trim();

        if (name.isEmpty() || location.isEmpty() ||
                organiser.isEmpty() || date.isEmpty()) {
            Toast.makeText(
                    this,
                    "Please fill in all fields.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (date.equals("Click me to change date")) {
            Toast.makeText(
                    this,
                    "Please fill in all fields.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        Event event = createEvent(name, location, organiser, type, date, status);
//        eventList.add(event);
        long eventId = appDatabase.eventDao().insertEvent(event);

        new AlertDialog.Builder(this)
                .setTitle("Event Created")
                .setMessage("Details: \n"
                        + event.Name +
                        "\n" + "Type: " + event.Type + "\n" + "Date: " + event.Date +
                        "\n" + "Location: " + event.Location + "\n" + "Organiser: " + event.Organiser +
                        "\n" + "Status: " + event.Status
                )

                .setNeutralButton("Back", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int i) {}
                })
                .show();
    }
    public Event createEvent(String Name, String Location, String Organiser, String Type, String Date, String Status)
    {
        Event event = new Event();

        event.Date = Date;
        event.Name = Name;
        event.Status = Status;
        event.Location = Location;
        event.Organiser = Organiser;
        event.Type = Type;

        return event;
    }
}