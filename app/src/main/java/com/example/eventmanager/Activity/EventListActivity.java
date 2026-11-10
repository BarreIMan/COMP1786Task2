package com.example.eventmanager.Activity;

import android.app.AlertDialog;
import android.app.ListActivity;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.room.Room;

import com.example.eventmanager.Database.AppDatabase;
import com.example.eventmanager.Model.Event;
import com.example.eventmanager.R;

import java.util.ArrayList;
import java.util.List;

public class EventListActivity extends ListActivity {
    private AppDatabase appDatabase;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        appDatabase = Room
                .databaseBuilder(getApplicationContext(), AppDatabase.class, "room_db")
                .allowMainThreadQueries()
                .build();

        // OnCreate
        List<Event> eventList = appDatabase.eventDao().getAllEvents();

        if (eventList == null) {
            eventList = new ArrayList<>();
        }

        setListAdapter(new ArrayAdapter<>(
                this,
                R.layout.list_item,
                eventList
        ));

        ListView lv = getListView();
        lv.setTextFilterEnabled(true);

        // Create Intent to switch to Details Activity
        // Send selected Event to DetailsActivity
        // Delete and Edit will happen inside DetailsActivity
        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                Event event = (Event) parent.getItemAtPosition(position);

                Intent i = new Intent(EventListActivity.this, DetailsActivity.class);
                i.putExtra("event_id", event.event_id);

                startActivity(i);
            }
        });
    }
}