package com.example.test01;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

public class AddEditLocationActivity extends AppCompatActivity {

    public static final String EXTRA_LOCATION = "com.example.test01.EXTRA_LOCATION";
    public static final String EXTRA_POSITION = "com.example.test01.EXTRA_POSITION";

    private EditText editTextName;
    private EditText editTextDescription;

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
            editTextName.setText(location.getName());
            editTextDescription.setText(location.getDescription());
        } else {
            setTitle("Add Location");
        }

        buttonSave.setOnClickListener(v -> {
            String name = editTextName.getText().toString();
            String description = editTextDescription.getText().toString();

            // For simplicity, we'll just pass back the name and description
            // In a real app, you would also handle the image
            Location resultLocation = new Location(name, description, R.drawable.ic_launcher_background);

            Intent resultIntent = new Intent();
            resultIntent.putExtra(EXTRA_LOCATION, resultLocation);
            if (intent.hasExtra(EXTRA_POSITION)) {
                resultIntent.putExtra(EXTRA_POSITION, intent.getIntExtra(EXTRA_POSITION, -1));
            }
            setResult(RESULT_OK, resultIntent);
            finish();
        });
    }
}
