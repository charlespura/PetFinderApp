package com.example.petfinder;

import android.Manifest;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.media.Image;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.*;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.LifecycleOwner;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.barcode.*;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import androidx.camera.view.PreviewView;
import java.util.concurrent.Executor;

public class ScanQrCode extends AppCompatActivity {

    private static final int CAMERA_REQUEST_CODE = 100;
    private ListenableFuture<ProcessCameraProvider> cameraProviderFuture;
    private ExecutorService cameraExecutor;
    private PreviewView previewView;
    private TextView qrTextView;
    private Button confirmButton, copyButton;
    private String lastScannedCode = ""; // Stores last scanned QR Code
    private final Handler handler = new Handler(); // For hiding UI after 5 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan_qr_code);

        previewView = findViewById(R.id.previewView);
        qrTextView = findViewById(R.id.qrTextView);
        confirmButton = findViewById(R.id.confirmButton);
        copyButton = findViewById(R.id.copyButton);

        // Check Camera Permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, CAMERA_REQUEST_CODE);
        }

        cameraExecutor = Executors.newSingleThreadExecutor();

        // Copy QR Code to Clipboard
        copyButton.setOnClickListener(v -> copyToClipboard());
    }

    private void startCamera() {
        cameraProviderFuture = ProcessCameraProvider.getInstance(this);
        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();

                // Camera Preview Use Case
                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());

                // Select Back Camera
                CameraSelector cameraSelector = new CameraSelector.Builder()
                        .requireLensFacing(CameraSelector.LENS_FACING_BACK)
                        .build();

                // QR Code Scanner Options
                BarcodeScannerOptions options = new BarcodeScannerOptions.Builder()
                        .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                        .build();
                BarcodeScanner scanner = BarcodeScanning.getClient(options);

                // Image Analysis Use Case for Processing QR Codes
                ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_YUV_420_888)
                        .build();

                Executor executor = ContextCompat.getMainExecutor(this);
                imageAnalysis.setAnalyzer(executor, image -> processImage(image, scanner));

                // Bind Use Cases
                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle((LifecycleOwner) this, cameraSelector, preview, imageAnalysis);

            } catch (Exception e) {
                Log.e("CameraX", "Use case binding failed", e);
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void processImage(ImageProxy image, BarcodeScanner scanner) {
        android.media.Image mediaImage = image.getImage();
        if (mediaImage != null) {
            InputImage inputImage = InputImage.fromMediaImage(mediaImage, image.getImageInfo().getRotationDegrees());

            scanner.process(inputImage)
                    .addOnSuccessListener(barcodes -> handleQrCodeResult(barcodes))
                    .addOnFailureListener(e -> Log.e("QR Scan", "QR Code scanning failed", e))
                    .addOnCompleteListener(task -> image.close());
        }
    }

    private void handleQrCodeResult(List<Barcode> barcodes) {
        for (Barcode barcode : barcodes) {
            lastScannedCode = barcode.getRawValue();
            Log.d("QR Scan", "Scanned QR Code: " + lastScannedCode);

            // Update UI
            runOnUiThread(() -> {
                qrTextView.setText("QR Code: " + lastScannedCode);
                qrTextView.setVisibility(View.VISIBLE);
                confirmButton.setVisibility(View.VISIBLE);
                copyButton.setVisibility(View.VISIBLE);

                // Hide QR code after 5 seconds
                handler.postDelayed(() -> {
                    qrTextView.setVisibility(View.GONE);
                    confirmButton.setVisibility(View.GONE);
                    copyButton.setVisibility(View.GONE);
                }, 5000);
            });
        }
    }

    private void copyToClipboard() {
        if (!lastScannedCode.isEmpty()) {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("QR Code", lastScannedCode);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "QR Code copied!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "No QR Code to copy", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (cameraExecutor != null) {
            cameraExecutor.shutdown();
        }
    }
}
