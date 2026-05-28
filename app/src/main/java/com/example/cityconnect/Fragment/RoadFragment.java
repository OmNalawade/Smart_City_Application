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
import android.widget.LinearLayout;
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

public class RoadFragment extends Fragment {

    private AutoCompleteTextView roadIssueDropdown;
    private TextInputEditText etRoadLandmark, etRoadDescription;
    private LinearLayout btnUploadPhoto;
    private ShapeableImageView ivRoadPreview;
    private Button btnSubmit;

    private FusedLocationProviderClient fusedLocationClient;
    private double latitude = 0.0, longitude = 0.0;

    // --- 1. CAMERA LAUNCHER ---
    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    if (extras != null) {
                        Bitmap imageBitmap = (Bitmap) extras.get("data");
                        ivRoadPreview.setImageBitmap(imageBitmap);
                        ivRoadPreview.setVisibility(View.VISIBLE);
                        Toast.makeText(getContext(), "Photo Attached", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    // --- 2. PERMISSION LAUNCHERS ---
    private final ActivityResultLauncher<String> cameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) openCamera();
                else Toast.makeText(getContext(), "Camera permission required", Toast.LENGTH_SHORT).show();
            });

    private final ActivityResultLauncher<String> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) validateAndSubmit();
                else Toast.makeText(getContext(), "Location permission required", Toast.LENGTH_SHORT).show();
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_road, container, false);

        // --- 3. INITIALIZE VIEWS ---
        roadIssueDropdown = view.findViewById(R.id.roadIssueDropdown);
        etRoadLandmark = view.findViewById(R.id.etRoadLandmark);
        etRoadDescription = view.findViewById(R.id.etRoadDescription);
        btnUploadPhoto = view.findViewById(R.id.btnRoadUploadPhoto);
        ivRoadPreview = view.findViewById(R.id.ivRoadPreview);
        btnSubmit = view.findViewById(R.id.btnSubmitRoadComplaint);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());

        setupDropdown();

        // Listeners
        btnUploadPhoto.setOnClickListener(v -> checkCameraPermission());
        btnSubmit.setOnClickListener(v -> validateAndSubmit());

        return view;
    }

    private void setupDropdown() {
        String[] roadIssues = {
                "Pothole Repair",
                "Water Logging",
                "Broken Road Divider",
                "Illegal Speed Breaker",
                "Missing Manhole Cover",
                "Damaged Footpath"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, roadIssues);
        roadIssueDropdown.setAdapter(adapter);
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

    private void validateAndSubmit() {
        if (roadIssueDropdown.getText().toString().isEmpty()) {
            Toast.makeText(getContext(), "Please select a road issue", Toast.LENGTH_SHORT).show();
            return;
        }

        // Landmark is technically optional in the logic, but good for field teams
        fetchLocationAndUpload();
    }

    private void fetchLocationAndUpload() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
                if (location != null) {
                    latitude = location.getLatitude();
                    longitude = location.getLongitude();
                }
                submitToBackend();
            }).addOnFailureListener(e -> submitToBackend());
        } else {
            Toast.makeText(getContext(), "Turn on LOCATION and try again.", Toast.LENGTH_SHORT).show();

            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        }
    }

    private void submitToBackend() {
        // This is where you connect to Firebase/MySQL
        // For now, it simulates a successful submission
        Toast.makeText(getContext(), "Complaint Submitted!", Toast.LENGTH_LONG).show();
        resetFields();
    }

    private void resetFields() {
        if (roadIssueDropdown != null) roadIssueDropdown.setText("", false);
        if (etRoadLandmark != null) etRoadLandmark.setText("");
        if (etRoadDescription != null) etRoadDescription.setText("");

        if (ivRoadPreview != null) {
            ivRoadPreview.setImageDrawable(null);
            ivRoadPreview.setVisibility(View.GONE);
        }

        latitude = 0.0;
        longitude = 0.0;
    }
}