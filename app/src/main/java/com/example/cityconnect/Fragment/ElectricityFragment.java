package com.example.cityconnect.Fragment;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.cityconnect.R;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.textfield.TextInputEditText;

public class ElectricityFragment extends Fragment {

    private AutoCompleteTextView electricityIssueDropdown;
    private TextInputEditText etDescription, etConsumerId;
    private View btnUploadPhoto;
    private Button btnSubmit;
    private ShapeableImageView ivElecPreview; // ✅ Correct Type

    private FusedLocationProviderClient fusedLocationClient;
    private double latitude = 0.0, longitude = 0.0;

    // --- 1. FIXED CAMERA LAUNCHER ---
    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    if (extras != null && ivElecPreview != null) { // ✅ Added Null Safety Check
                        Bitmap imageBitmap = (Bitmap) extras.get("data");
                        ivElecPreview.setImageBitmap(imageBitmap);
                        ivElecPreview.setVisibility(View.VISIBLE);
                        Toast.makeText(getContext(), "Photo Attached", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    private final ActivityResultLauncher<String> cameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) openCamera();
                else Toast.makeText(getContext(), "Camera permission denied", Toast.LENGTH_SHORT).show();
            });

    private final ActivityResultLauncher<String> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) validateAndSubmit();
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_electricity, container, false);

        // --- 2. INITIALIZE UI (CRITICAL STEP) ---
        electricityIssueDropdown = view.findViewById(R.id.electricityissueDropdown);
        etDescription = view.findViewById(R.id.electricityDescription);
        etConsumerId = view.findViewById(R.id.etConsumerId);
        btnUploadPhoto = view.findViewById(R.id.btnElecUploadPhoto);
        btnSubmit = view.findViewById(R.id.btnSubmitElecComplaint);
        ivElecPreview = view.findViewById(R.id.ivElecPreview); // ✅ Initialize Preview here

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());

        setupDropdown();

        // Click Listeners
        btnUploadPhoto.setOnClickListener(v -> checkCameraPermission());
        btnSubmit.setOnClickListener(v -> validateAndSubmit());

        return view;
    }

    private void setupDropdown() {
        String[] issues = {"Total Power Outage", "Flickering Lights", "Broken Streetlight", "Sparking Transformer", "Hanging Wires"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, issues);
        electricityIssueDropdown.setAdapter(adapter);
    }

    private void checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            openCamera();
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        try {
            cameraLauncher.launch(intent);
        } catch (Exception e) {
            Toast.makeText(getContext(), "Error opening camera", Toast.LENGTH_SHORT).show();
        }
    }

    // --- 3. IMPROVED SUBMISSION LOGIC ---
    private void validateAndSubmit() {
        if (electricityIssueDropdown.getText().toString().isEmpty()) {
            Toast.makeText(getContext(), "Select an issue type", Toast.LENGTH_SHORT).show();
            return;
        }
        fetchLocationAndUpload();
    }

    private void fetchLocationAndUpload() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
                if (location != null) {
                    latitude = location.getLatitude();
                    longitude = location.getLongitude();
                }
                // ✅ Execute even if location is null (common indoors/emulators)
                submitComplaint();
            }).addOnFailureListener(e -> submitComplaint());
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        }
    }

    private void submitComplaint() {
        // Here you would normally send data to Firebase/Database
        Toast.makeText(getContext(), "Complaint Submitted", Toast.LENGTH_LONG).show();
        resetFields(); // ✅ Clear the UI after Toast
    }

    // --- 4. CLEAR FIELDS LOGIC ---
    private void resetFields() {
        if (etDescription != null) etDescription.setText("");
        if (etConsumerId != null) etConsumerId.setText("");
        if (electricityIssueDropdown != null) {
            electricityIssueDropdown.setText("", false);
        }
        if (ivElecPreview != null) {
            ivElecPreview.setImageDrawable(null);
            ivElecPreview.setVisibility(View.GONE);
        }
        latitude = 0.0;
        longitude = 0.0;
    }
}