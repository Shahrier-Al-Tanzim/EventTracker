package com.example.eventtrackerapp.data;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.eventtrackerapp.model.Event;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.List;

public class EventRepository {

    private AppDatabase db;
    private DatabaseReference firebaseRef;
    private MutableLiveData<List<Event>> eventsLiveData = new MutableLiveData<>();

    public EventRepository(Context context) {
        // Use the singleton instance from your AppDatabase class
        db = AppDatabase.getInstance(context);
        firebaseRef = FirebaseDatabase.getInstance("https://eventtracker-ff142-default-rtdb.firebaseio.com/").getReference("events");
        loadLocalEvents(); // Load immediately for offline use
        syncFromFirebase(); // Listen for live online changes
    }

    private void loadLocalEvents() {
        List<Event> events = db.eventDao().getAllEvents();
        eventsLiveData.setValue(events);
    }

    private void syncFromFirebase() {
        firebaseRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot data : snapshot.getChildren()) {
                    Event event = data.getValue(Event.class);
                    if (event != null) {
                        db.eventDao().insert(event); // Update local cache
                    }
                }
                loadLocalEvents(); // Refresh UI
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle possible errors
            }
        });
    }

    public LiveData<List<Event>> getEvents() {
        return eventsLiveData;
    }

    public void addEvent(Event event) {
        // 1. Generate a unique Firebase String ID
        String eventId = firebaseRef.push().getKey();
        if (eventId != null) {
            event.setId(eventId);
            // 2. Save to Firebase
            firebaseRef.child(eventId).setValue(event);
        }
        // 3. Save locally instantly
        db.eventDao().insert(event);
        loadLocalEvents();
    }

    public void updateEvent(Event event) {
        // Update Firebase
        firebaseRef.child(event.getId()).setValue(event);
        // Update Room locally
        db.eventDao().update(event);
        loadLocalEvents();
    }

    public void deleteEvent(Event event) {
        // Remove from Firebase
        firebaseRef.child(event.getId()).removeValue();
        // Remove from Room locally
        db.eventDao().delete(event);
        loadLocalEvents();
    }
}