package com.example.petfinder;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ShowPetActivity extends AppCompatActivity {
    LinearLayout petsContainer;
    Button backButton;
    DatabaseHelper db;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_show_pet);

        db = new DatabaseHelper(this);
        petsContainer = findViewById(R.id.petsContainer);
        backButton = findViewById(R.id.backButton);

        SharedPreferences preferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        int userId = preferences.getInt("userId", -1);

        if (userId == -1) {
            Toast.makeText(this, "Error: User not found!", Toast.LENGTH_SHORT).show();
            return;
        }

        Cursor cursor = db.getAllPets(userId); // Assuming getAllPets() gets all pets for the user

        // Check if cursor is valid
        if (cursor == null || cursor.getCount() == 0) {
            TextView noPetsMessage = new TextView(this);
            noPetsMessage.setText("No pets found! Please add a pet.");
            petsContainer.addView(noPetsMessage);
        } else {
            // Log the number of columns and check the actual column names
            int columnCount = cursor.getColumnCount();
            Log.d("ShowPetActivity", "Column Count: " + columnCount);

            // Log all the column names
            for (int i = 0; i < columnCount; i++) {
                Log.d("ShowPetActivity", "Column " + i + ": " + cursor.getColumnName(i));
            }

            while (cursor.moveToNext()) {
                try {
                    // Check if each column exists before accessing it
                    int petIdColumnIndex = cursor.getColumnIndex("id");
                    int nameColumnIndex = cursor.getColumnIndex("name");
                    int breedColumnIndex = cursor.getColumnIndex("breed");
                    int ageColumnIndex = cursor.getColumnIndex("age");
                    int ownerContactColumnIndex = cursor.getColumnIndex("owner_contact");
                    int ownerAddressColumnIndex = cursor.getColumnIndex("owner_address");

                    if (petIdColumnIndex != -1 && nameColumnIndex != -1 && breedColumnIndex != -1 &&
                            ageColumnIndex != -1 && ownerContactColumnIndex != -1 && ownerAddressColumnIndex != -1) {

                        int petId = cursor.getInt(petIdColumnIndex);
                        String petName = cursor.getString(nameColumnIndex);
                        String breed = cursor.getString(breedColumnIndex);
                        String age = cursor.getString(ageColumnIndex);
                        String ownerContact = cursor.getString(ownerContactColumnIndex);
                        String ownerAddress = cursor.getString(ownerAddressColumnIndex);

                        // Create a container for each pet
                        LinearLayout petContainer = new LinearLayout(this);
                        petContainer.setOrientation(LinearLayout.VERTICAL);
                        petContainer.setPadding(20, 20, 20, 20);

                        // Create TextView for pet info
                        TextView petDetails = new TextView(this);
                        petDetails.setText("Pet Name: " + petName +
                                "\nBreed: " + breed +
                                "\nAge: " + age +
                                "\nOwner Contact: " + ownerContact +
                                "\nOwner Address: " + ownerAddress);
                        petDetails.setPadding(10, 10, 10, 10);

                        // Create a Button for generating QR code
                        Button generateQRButton = new Button(this);
                        generateQRButton.setText("Generate QR Code");
                        generateQRButton.setOnClickListener(view -> {
                            Intent intent = new Intent(ShowPetActivity.this, QRCodeActivity.class);
                            intent.putExtra("petInfo", petDetails.getText().toString());
                            startActivity(intent);
                        });

                        // Create a Button for updating pet info
                        Button updateButton = new Button(this);
                        updateButton.setText("Update Pet Info");
                        updateButton.setOnClickListener(view -> {
                            Intent intent = new Intent(ShowPetActivity.this, UpdatePetInfoActivity.class);
                            intent.putExtra("petId", petId); // Pass the pet ID to UpdatePetInfoActivity
                            startActivity(intent);
                        });

                        // Add TextView and Buttons to the pet container
                        petContainer.addView(petDetails);
                        petContainer.addView(generateQRButton);
                        petContainer.addView(updateButton);

                        // Add pet container to the main container (petsContainer)
                        petsContainer.addView(petContainer);

                    } else {
                        Log.e("ShowPetActivity", "One or more columns not found.");
                    }

                } catch (Exception e) {
                    Log.e("ShowPetActivity", "Error reading data: " + e.getMessage());
                }
            }
        }
        cursor.close();

        // Handle Back Button
        backButton.setOnClickListener(view -> finish());
    }
}