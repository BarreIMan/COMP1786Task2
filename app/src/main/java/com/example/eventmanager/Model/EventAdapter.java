package com.example.eventmanager.Model;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventmanager.Entity.Event;
import com.example.eventmanager.R;

import java.util.ArrayList;
import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {
//    private List<Event> events;
    private OnShowClickListener onShowClickListener;
    private ArrayList<Event> originalList;
    private ArrayList<Event> filteredList;

    public interface OnShowClickListener{
        void onShowClick(Event Event);
    }
    public EventAdapter(List<Event> events, OnShowClickListener onShowClickListener) {
        this.originalList = new ArrayList<>(events);
        this.filteredList = new ArrayList<>(events);
        this.onShowClickListener = onShowClickListener;
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater
                .from(parent.getContext())
                .inflate(R.layout.item_event_card, parent, false);
        return new EventViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        Event Event = filteredList.get(position);
        String descriptionDetails = Event.Description.toString().trim();
        if (descriptionDetails.isEmpty()){
            descriptionDetails = "No description.";
        }

        holder.EventName.setText(Event.Name);
        holder.EventDetails.setText(
            Event.Location + " * " + Event.Date  + "\n" + Event.Type + "\n"
            + "Organiser: " + Event.Organiser + "\n"
            + "Description: " + descriptionDetails + "\n"
        );

        holder.itemView.setOnClickListener(v -> {
            if (onShowClickListener != null) {
                onShowClickListener.onShowClick(filteredList.get(position));
            }
        });
    }

    @Override
    public int getItemCount() {
        return filteredList.size();
    }

    public static class EventViewHolder extends RecyclerView.ViewHolder {
        TextView EventName, EventDetails;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            EventName = itemView.findViewById(R.id.eventName);
            EventDetails = itemView.findViewById(R.id.eventDetails);
        }
    }

    public void filter(String query) {

        filteredList.clear();

        if (query.isEmpty()) {
            filteredList.addAll(originalList);
        }
        else {
            String searchQuery = query.toLowerCase();
            for (Event event : originalList) {

                if (matches(event.Name, searchQuery) ||
                    matches(event.Description, searchQuery) ||
                    matches(event.Organiser, searchQuery) ||
                    matches(event.Date, searchQuery)
                ) {
                    filteredList.add(event);
                }
            }

        }

        notifyDataSetChanged();
    }
    private boolean matches(String value, String query) {
        return value != null &&
                value.toLowerCase().contains(query);
    }
}