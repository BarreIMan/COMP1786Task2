package com.example.eventmanager.Model;

import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventmanager.Entity.Event;
import com.example.eventmanager.Entity.Session;
import com.example.eventmanager.R;

import java.util.ArrayList;
import java.util.List;

public class SessionAdapter extends RecyclerView.Adapter<SessionAdapter.SessionViewHolder> {
//    private List<Session> sessions;
private ArrayList<Session> originalList;
    private ArrayList<Session> filteredList;
    private OnShowClickListener onShowClickListener;
    public interface OnShowClickListener{
        void onShowClick(Session session);
    }
    public SessionAdapter(List<Session> sessions, OnShowClickListener onShowClickListener) {
        this.originalList = new ArrayList<>(sessions);
        this.filteredList = new ArrayList<>(sessions);
        this.onShowClickListener = onShowClickListener;
    }

    @NonNull
    @Override
    public SessionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater
                .from(parent.getContext())
                .inflate(R.layout.item_session_card, parent, false);
        return new SessionViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull SessionViewHolder holder, int position) {
        Session session = filteredList.get(position);
        holder.sessionName.setText(session.name);
        holder.sessionDetails.setText(session.session_id + " " + session.time + " " + session.Type);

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

    public static class SessionViewHolder extends RecyclerView.ViewHolder {
        TextView sessionName, sessionDetails;

        public SessionViewHolder(@NonNull View itemView) {
            super(itemView);
            sessionName = itemView.findViewById(R.id.sessionName);
            sessionDetails = itemView.findViewById(R.id.sessionDetails);
        }
    }
    public void filter(String query) {

        filteredList.clear();

        if (query.isEmpty()) {
            filteredList.addAll(originalList);
        }
        else {
            String searchQuery = query.toLowerCase();
            for (Session session : originalList) {

                if (matches(session.name, searchQuery) ||
                    matches(session.Description, searchQuery)
                ) {
                    filteredList.add(session);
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