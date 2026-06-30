package com.example.petfinder;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.zxing.BarcodeFormat;
import com.journeyapps.barcodescanner.BarcodeEncoder;

public class QRCodeActivity extends AppCompatActivity {
    ImageView qrCodeImage;
    Button backButton;
    TextView petInfoText;
    String petInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qrcode);

        // Initialize views
        qrCodeImage = findViewById(R.id.qrCodeImage);
        backButton = findViewById(R.id.backButton);
        petInfoText = findViewById(R.id.petInfoText);

        // Get pet info from the intent
        petInfo = getIntent().getStringExtra("petInfo");

        // Check if pet info is received
        if (petInfo == null || petInfo.isEmpty()) {
            petInfoText.setText("No pet info received!");
            Toast.makeText(this, "Error: No pet info!", Toast.LENGTH_SHORT).show();
            return;
        } else {
            petInfoText.setText(petInfo);  // Show the received pet info
        }

        // Generate QR code with the pet info
        generateQRCode(petInfo);

        // Back button action
        backButton.setOnClickListener(view -> finish());
    }

    // Method to generate QR code
    private void generateQRCode(String text) {
        try {
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            Bitmap bitmap = barcodeEncoder.encodeBitmap(text, BarcodeFormat.QR_CODE, 400, 400);
            qrCodeImage.setImageBitmap(bitmap);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "QR Code generation failed!", Toast.LENGTH_SHORT).show();
        }
    }

}
