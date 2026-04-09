package com.example.eventtrackerapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventtrackerapp.model.Event;
import com.example.eventtrackerapp.ui.EventAdapter;
import com.example.eventtrackerapp.ui.EventViewModel;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    EventAdapter adapter;
    Button addEventbtn;

    EventViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize ViewModel first
        viewModel = new ViewModelProvider(this).get(EventViewModel.class);

        recyclerView = findViewById(R.id.eventRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize Adapter with the interaction listener
        adapter = new EventAdapter(new ArrayList<>(), new EventAdapter.OnEventInteractionListener() {
            @Override
            public void onUpdateClick(Event event) {
                openEditDialog(event);
            }

            @Override
            public void onDeleteClick(Event event) {
                openDeleteConfirmation(event);
            }
        });
        recyclerView.setAdapter(adapter);

        // Observe LiveData from ViewModel
        viewModel.getEvents().observe(this, events -> {
            adapter.setEventList(events);
        });

        addEventbtn = findViewById(R.id.addEventBtn);
        addEventbtn.setOnClickListener(v -> {
            openAddDialog();
        });
    }

    private void openAddDialog() {
        LayoutInflater inflater = LayoutInflater.from(MainActivity.this);
        View dialogView = inflater.inflate(R.layout.dialog_add_event, null);

        EditText editTitle = dialogView.findViewById(R.id.editTitle);
        EditText editDate = dialogView.findViewById(R.id.editDate);
        EditText editTime = dialogView.findViewById(R.id.editTime);
        EditText editDescription = dialogView.findViewById(R.id.editDescription);

        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        builder.setView(dialogView);
        builder.setTitle("Add Event");

        builder.setPositiveButton("Save", (dialog, which) -> {
            String title = editTitle.getText().toString();
            String date = editDate.getText().toString();
            String time = editTime.getText().toString();
            String description = editDescription.getText().toString();

            Event event = new Event(title, date, time, description);
            viewModel.addEvent(event); // ViewModel handles routing to Firebase/Room
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void openEditDialog(Event event) {
        LayoutInflater inflater = LayoutInflater.from(MainActivity.this);
        View dialogView = inflater.inflate(R.layout.dialog_add_event, null);

        EditText editTitle = dialogView.findViewById(R.id.editTitle);
        EditText editDate = dialogView.findViewById(R.id.editDate);
        EditText editTime = dialogView.findViewById(R.id.editTime);
        EditText editDescription = dialogView.findViewById(R.id.editDescription);

        // Pre-fill existing data
        editTitle.setText(event.getTitle());
        editDate.setText(event.getDate());
        editTime.setText(event.getTime());
        editDescription.setText(event.getDescription());

        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        builder.setView(dialogView);
        builder.setTitle("Edit Event");

        builder.setPositiveButton("Update", (dialog, which) -> {
            event.setTitle(editTitle.getText().toString());
            event.setDate(editDate.getText().toString());
            event.setTime(editTime.getText().toString());
            event.setDescription(editDescription.getText().toString());

            viewModel.updateEvent(event); // ViewModel handles routing
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void openDeleteConfirmation(Event event) {
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        builder.setTitle("Delete Event");
        builder.setMessage("Are you sure you want to delete this event?");

        builder.setPositiveButton("Delete", (dialog, which) -> {
            viewModel.deleteEvent(event); // ViewModel handles routing
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}