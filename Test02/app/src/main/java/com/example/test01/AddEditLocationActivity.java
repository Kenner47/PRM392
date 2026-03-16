package com.example.test01;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

public class AddEditLocationActivity extends AppCompatActivity {

    public static final String EXTRA_LOCATION = "com.example.test01.EXTRA_LOCATION";

    private EditText editTextName;
    private EditText editTextDescription;
    private int locationId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_location);

        editTextName = findViewById(R.id.edit_text_location_name);
        editTextDescription = findViewById(R.id.edit_text_location_description);
        Button buttonSave = findViewById(R.id.button_save);

        Intent intent = getIntent();
        if (intent.hasExtra(EXTRA_LOCATION)) {
            setTitle("Edit Location");
            Location location = (Location) intent.getSerializableExtra(EXTRA_LOCATION);
            locationId = location.getId();
            editTextName.setText(location.getName());
            editTextDescription.setText(location.getDescription());
        } else {
            setTitle("Add Location");
        }

        buttonSave.setOnClickListener(v -> {
            String name = editTextName.getText().toString();
            String description = editTextDescription.getText().toString();

            Location resultLocation = new Location(name, description, R.drawable.ic_launcher_background);
            if (locationId != -1) {
                resultLocation.setId(locationId);
            }

            Intent resultIntent = new Intent();
            resultIntent.putExtra(EXTRA_LOCATION, resultLocation);
            setResult(RESULT_OK, resultIntent);
            finish();
        });
    }
}
