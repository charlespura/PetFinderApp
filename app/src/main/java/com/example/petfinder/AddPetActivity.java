package com.example.petfinder;

import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AddPetActivity extends AppCompatActivity {
    EditText petName, breed, age, contact, address;
    Button savePetButton;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_pet);

        db = new DatabaseHelper(this);

        petName = findViewById(R.id.petName);
        breed = findViewById(R.id.breed);
        age = findViewById(R.id.age);
        contact = findViewById(R.id.contact);
        address = findViewById(R.id.address);
        savePetButton = findViewById(R.id.savePetButton);

        savePetButton.setOnClickListener(view -> {
            String name = petName.getText().toString().trim();
            String petBreed = breed.getText().toString().trim();
            String petAge = age.getText().toString().trim();
            String ownerContact = contact.getText().toString().trim();
            String ownerAddress = address.getText().toString().trim();

            if (name.isEmpty() || petBreed.isEmpty() || petAge.isEmpty() || ownerContact.isEmpty() || ownerAddress.isEmpty()) {
                Toast.makeText(AddPetActivity.this, "All fields are required", Toast.LENGTH_SHORT).show();
                return;
            }

            SharedPreferences preferences = getSharedPreferences("UserSession", MODE_PRIVATE);
            int userId = preferences.getInt("userId", -1);

            if (userId == -1) {
                Toast.makeText(AddPetActivity.this, "Error: User not found!", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean isInserted = db.addPet(name, petBreed, petAge, ownerContact, ownerAddress, userId);

            if (isInserted) {
                Toast.makeText(AddPetActivity.this, "Pet info saved!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(AddPetActivity.this, MainActivity.class));
                finish();
            } else {
                Toast.makeText(AddPetActivity.this, "Error saving pet info!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
