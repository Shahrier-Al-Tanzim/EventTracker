package com.example.eventtrackerapp.ui;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.eventtrackerapp.data.EventRepository;
import com.example.eventtrackerapp.model.Event;
import java.util.List;

public class EventViewModel extends AndroidViewModel {

    private EventRepository repository;
    private LiveData<List<Event>> events;

    public EventViewModel(@NonNull Application application) {
        super(application);
        repository = new EventRepository(application);
        events = repository.getEvents();
    }

    public LiveData<List<Event>> getEvents() {
        return events;
    }

    public void addEvent(Event event) {
        repository.addEvent(event);
    }

    public void deleteEvent(Event event) {
        repository.deleteEvent(event);
    }

    public void updateEvent(Event event) {
        repository.updateEvent(event);
    }
}