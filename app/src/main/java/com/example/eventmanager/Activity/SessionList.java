package com.example.eventmanager.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import com.example.eventmanager.Database.AppDatabase;
import com.example.eventmanager.Entity.Session;
import com.example.eventmanager.Model.SessionAdapter;
import com.example.eventmanager.R;

import java.util.List;

public class SessionList extends AppCompatActivity implements SessionAdapter.OnShowClickListener {
    private AppDatabase appDatabase;
    Toolbar myToolBar;
    private RecyclerView recyclerView;
    private SessionAdapter adapter;
    List<Session> sessions;
    long event_id;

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
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_session_list);

        event_id = getIntent().getLongExtra("event_id", 1);
        appDatabase = Room
                .databaseBuilder(getApplicationContext(), AppDatabase.class, "room_db")
                .allowMainThreadQueries()
                .build();

        myToolBar = findViewById(R.id.toolbar);
        setSupportActionBar(myToolBar);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        sessions = appDatabase.sessionDao().getSessionsByEvent(event_id);

        adapter = new SessionAdapter(sessions, this);
        recyclerView.setAdapter(adapter);

        Button AddSession = findViewById(R.id.AddSessionButton);
        AddSession.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(SessionList.this, SessionFormActivity.class);
                i.putExtra("event_id", event_id);

                startActivity(i);
            }
        });

        Button ReturnToEventDetails = findViewById(R.id.returnToEventDetailsButton);
        ReturnToEventDetails.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(SessionList.this, DetailsActivity.class);
                i.putExtra("event_id", event_id);

                startActivity(i);
            }
        });

        EditText searchInput = findViewById(R.id.sessionSearch);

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
    }
    @Override
    public void onShowClick(Session session) {
        // Opens the SessionDetails Form activity here
        Intent i = new Intent(SessionList.this, SessionDetails.class);
        i.putExtra("session_id", session.session_id);
        startActivity(i);
    }
}