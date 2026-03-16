package com.example.test01;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private static final int ADD_LOCATION_REQUEST = 1;
    private static final int EDIT_LOCATION_REQUEST = 2;

    private RecyclerView recyclerView;
    private LocationAdapter adapter;
    private List<Location> locationList;
    private AppDatabase db;
    private ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = AppDatabase.getInstance(this);

        recyclerView = findViewById(R.id.locations_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        locationList = new ArrayList<>();
        adapter = new LocationAdapter(this, locationList);
        recyclerView.setAdapter(adapter);

        loadLocations();

        FloatingActionButton fab = findViewById(R.id.fab_add_location);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditLocationActivity.class);
            startActivityForResult(intent, ADD_LOCATION_REQUEST);
        });

        adapter.setOnItemClickListener(new LocationAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(int position) {
                Intent intent = new Intent(MainActivity.this, AddEditLocationActivity.class);
                intent.putExtra(AddEditLocationActivity.EXTRA_LOCATION, locationList.get(position));
                startActivityForResult(intent, EDIT_LOCATION_REQUEST);
            }

            @Override
            public void onDeleteClick(int position) {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Delete Location")
                        .setMessage("Are you sure you want to delete this location?")
                        .setPositiveButton(android.R.string.yes, (dialog, which) -> {
                            deleteLocation(locationList.get(position));
                        })
                        .setNegativeButton(android.R.string.no, null)
                        .setIcon(android.R.drawable.ic_dialog_alert)
                        .show();
            }
        });
    }

    private void loadLocations() {
        executorService.execute(() -> {
            List<Location> locations = db.locationDao().getAll();
            if (locations.isEmpty()) {
                // Pre-populate if empty
                db.locationDao().insert(new Location("Phở Hà Nội", "Món ăn đặc trưng của Hà Nội", R.drawable.ic_launcher_background));
                db.locationDao().insert(new Location("Bún Bò Huế", "Món ăn cay nồng của xứ Huế", R.drawable.ic_launcher_background));
                db.locationDao().insert(new Location("Mì Quảng", "Đặc sản không thể bỏ lỡ tại Quảng Nam", R.drawable.ic_launcher_background));
                locations = db.locationDao().getAll();
            }
            List<Location> finalLocations = locations;
            runOnUiThread(() -> {
                locationList.clear();
                locationList.addAll(finalLocations);
                adapter.notifyDataSetChanged();
            });
        });
    }

    private void deleteLocation(Location location) {
        executorService.execute(() -> {
            db.locationDao().delete(location);
            loadLocations();
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && data != null) {
            Location returnedLocation = (Location) data.getSerializableExtra(AddEditLocationActivity.EXTRA_LOCATION);
            if (requestCode == ADD_LOCATION_REQUEST) {
                executorService.execute(() -> {
                    db.locationDao().insert(returnedLocation);
                    loadLocations();
                });
            } else if (requestCode == EDIT_LOCATION_REQUEST) {
                executorService.execute(() -> {
                    db.locationDao().update(returnedLocation);
                    loadLocations();
                });
            }
        }
    }
}
