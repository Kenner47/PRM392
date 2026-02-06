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

public class MainActivity extends AppCompatActivity {

    private static final int ADD_LOCATION_REQUEST = 1;
    private static final int EDIT_LOCATION_REQUEST = 2;

    private RecyclerView recyclerView;
    private LocationAdapter adapter;
    private List<Location> locationList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.locations_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        locationList = new ArrayList<>();
        // Sample data
        locationList.add(new Location("Phở Hà Nội", "Món ăn đặc trưng của Hà Nội", R.drawable.ic_launcher_background));
        locationList.add(new Location("Bún Bò Huế", "Món ăn cay nồng của xứ Huế", R.drawable.ic_launcher_background));
        locationList.add(new Location("Mì Quảng", "Đặc sản không thể bỏ lỡ tại Quảng Nam", R.drawable.ic_launcher_background));

        adapter = new LocationAdapter(this, locationList);
        recyclerView.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fab_add_location);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditLocationActivity.class);
            startActivityForResult(intent, ADD_LOCATION_REQUEST);
        });

        adapter.setOnItemClickListener(new LocationAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(int position) {
                // Edit on item click
                Intent intent = new Intent(MainActivity.this, AddEditLocationActivity.class);
                intent.putExtra(AddEditLocationActivity.EXTRA_LOCATION, locationList.get(position));
                intent.putExtra(AddEditLocationActivity.EXTRA_POSITION, position);
                startActivityForResult(intent, EDIT_LOCATION_REQUEST);
            }

            @Override
            public void onDeleteClick(int position) {
                // Delete on icon click
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Delete Location")
                        .setMessage("Are you sure you want to delete this location?")
                        .setPositiveButton(android.R.string.yes, (dialog, which) -> {
                            locationList.remove(position);
                            adapter.notifyItemRemoved(position);
                        })
                        .setNegativeButton(android.R.string.no, null)
                        .setIcon(android.R.drawable.ic_dialog_alert)
                        .show();
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && data != null) {
            Location returnedLocation = (Location) data.getSerializableExtra(AddEditLocationActivity.EXTRA_LOCATION);
            if (requestCode == ADD_LOCATION_REQUEST) {
                locationList.add(returnedLocation);
                adapter.notifyItemInserted(locationList.size() - 1);
            } else if (requestCode == EDIT_LOCATION_REQUEST) {
                int position = data.getIntExtra(AddEditLocationActivity.EXTRA_POSITION, -1);
                if (position != -1) {
                    locationList.set(position, returnedLocation);
                    adapter.notifyItemChanged(position);
                }
            }
        }
    }
}
