package com.example.eventmanager.Activity;

import android.app.AlertDialog;
import android.app.ListActivity;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.eventmanager.Model.Event;
import com.example.eventmanager.R;

import java.util.ArrayList;
import java.util.List;

public class EventListActivity extends ListActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        // OnCreate
        ArrayList<Event> eventList = getIntent().getSerializableExtra("eventList", ArrayList.class);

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
        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                Event event = (Event) parent.getItemAtPosition(position);

                new AlertDialog.Builder(EventListActivity.this)
                        .setTitle("Event Details")
                        .setMessage(
                                event._Name +
                                "\n" + "Type: " + event._Type + "\n" + "Date: " + event._Date +
                                "\n" + "Location: " + event._Location + "\n" + "Organiser: " + event._Organiser)
                        .setNeutralButton("Back", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int i) {}
                        })
                        .show();
            }
        });
    }

}