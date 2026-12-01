package com.example.eventmanager.Activity;

import android.app.ListActivity;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import com.example.eventmanager.Database.AppDatabase;
import com.example.eventmanager.Entity.Event;
import com.example.eventmanager.Entity.Session;
import com.example.eventmanager.Model.EventAdapter;
import com.example.eventmanager.R;

import java.util.ArrayList;
import java.util.List;

public class EventListActivity extends AppCompatActivity implements EventAdapter.OnShowClickListener{
    private AppDatabase appDatabase;
    Toolbar myToolBar;
    private RecyclerView recyclerView;
    private EventAdapter adapter;
    List<Event> events;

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        myToolBar = findViewById(R.id.toolbar);
        setSupportActionBar(myToolBar);

        appDatabase = Room
                .databaseBuilder(getApplicationContext(), AppDatabase.class, "room_db")
                .allowMainThreadQueries()
                .build();

        // OnCreate
        events = appDatabase.eventDao().getAllEvents();

        if (events == null) {
            events = new ArrayList<>();
        }

        recyclerView = findViewById(R.id.eventRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new EventAdapter(events, this);
        recyclerView.setAdapter(adapter);

        EditText searchInput = findViewById(R.id.eventSearch);

        searchInput.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                adapter.filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        Button addButton = findViewById(R.id.goToEventFormButton);

        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(EventListActivity.this, MainActivity.class);
                startActivity(i);
            }
        });
    }

    @Override
    public void onShowClick(Event event) {
        // Opens the SessionDetails Form activity here
        Intent i = new Intent(EventListActivity.this, DetailsActivity.class);
        i.putExtra("event_id", event.event_id);
        startActivity(i);
    }
}