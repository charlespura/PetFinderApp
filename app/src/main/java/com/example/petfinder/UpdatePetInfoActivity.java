package com.example.petfinder;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class UpdatePetInfoActivity extends AppCompatActivity {
    EditText petName, breed, age, contact, address;
    Button updatePetButton, backButton;
    DatabaseHelper db;
    int petId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_pet_info);

        // Initialize views and database helper
        petName = findViewById(R.id.petName);
        breed = findViewById(R.id.breed);
        age = findViewById(R.id.age);
        contact = findViewById(R.id.contact);
        address = findViewById(R.id.address);
        updatePetButton = findViewById(R.id.updatePetButton);
        backButton = findViewById(R.id.backButton);
        db = new DatabaseHelper(this);

        // Retrieve the pet ID passed from ShowPetActivity
        petId = getIntent().getIntExtra("petId", -1);

        if (petId == -1) {
            Toast.makeText(this, "Invalid pet ID!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Load pet details
        loadPetDetails(petId);

        // Set update button click listener
        updatePetButton.setOnClickListener(view -> {
            String name = petName.getText().toString().trim();
            String petBreed = breed.getText().toString().trim();
            String petAge = age.getText().toString().trim();
            String ownerContact = contact.getText().toString().trim();
            String ownerAddress = address.getText().toString().trim();

            if (name.isEmpty() || petBreed.isEmpty() || petAge.isEmpty() || ownerContact.isEmpty() || ownerAddress.isEmpty()) {
                Toast.makeText(UpdatePetInfoActivity.this, "All fields are required", Toast.LENGTH_SHORT).show();
                return;
            }

            // Update pet info in the database
            boolean isUpdated = updatePetInfo(petId, name, petBreed, petAge, ownerContact, ownerAddress);

            if (isUpdated) {
                Toast.makeText(UpdatePetInfoActivity.this, "Pet info updated!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(UpdatePetInfoActivity.this, ShowPetActivity.class)); // Go back to ShowPetActivity
                finish();
            } else {
                Toast.makeText(UpdatePetInfoActivity.this, "Error updating pet info!", Toast.LENGTH_SHORT).show();
            }
        });

        // Back button click listener
        backButton.setOnClickListener(view -> finish());
    }

    // Method to load pet details
    private void loadPetDetails(int petId) {
        Cursor cursor = db.getPetById(petId);

        if (cursor != null && cursor.moveToFirst()) {
            petName.setText(cursor.getString(cursor.getColumnIndexOrThrow("name")));
            breed.setText(cursor.getString(cursor.getColumnIndexOrThrow("breed")));
            age.setText(cursor.getString(cursor.getColumnIndexOrThrow("age")));
            contact.setText(cursor.getString(cursor.getColumnIndexOrThrow("owner_contact")));
            address.setText(cursor.getString(cursor.getColumnIndexOrThrow("owner_address")));
            cursor.close();
        } else {
            Toast.makeText(this, "Pet details not found!", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    // Method to update pet info in the database
    private boolean updatePetInfo(int petId, String name, String petBreed, String petAge, String ownerContact, String ownerAddress) {
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("breed", petBreed);
        values.put("age", petAge);
        values.put("owner_contact", ownerContact);
        values.put("owner_address", ownerAddress);

        // Update the pet info in the database
        SQLiteDatabase dbWritable = db.getWritableDatabase();
        int rowsAffected = dbWritable.update("pets", values, "id = ?", new String[]{String.valueOf(petId)});

        return rowsAffected > 0;
    }
}
