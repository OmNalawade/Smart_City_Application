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

public class WasteFragment extends Fragment {

    private AutoCompleteTextView wasteCategoryDropdown;
    private TextInputEditText etWasteDescription;
    private LinearLayout btnWasteUploadPhoto;
    private ShapeableImageView ivWastePreview;
    private Button btnSubmitWasteComplaint;

    private FusedLocationProviderClient fusedLocationClient;
    private double latitude = 0.0, longitude = 0.0;

    // --- CAMERA RESULT LAUNCHER ---
    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    if (extras != null) {
                        Bitmap imageBitmap = (Bitmap) extras.get("data");
                        ivWastePreview.setImageBitmap(imageBitmap);
                        ivWastePreview.setVisibility(View.VISIBLE);
                        Toast.makeText(getContext(), "Waste Spot Captured", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    // --- PERMISSION LAUNCHERS ---
    private final ActivityResultLauncher<String> cameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) openCamera();
                else Toast.makeText(getContext(), "Camera permission required for reporting", Toast.LENGTH_SHORT).show();
            });

    private final ActivityResultLauncher<String> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) validateAndSubmit();
                else Toast.makeText(getContext(), "Location permission required to track waste spot", Toast.LENGTH_SHORT).show();
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_waste, container, false);

        // --- INITIALIZE VIEWS (Matching your XML IDs) ---
        wasteCategoryDropdown = view.findViewById(R.id.wasteCategoryDropdown);
        etWasteDescription = view.findViewById(R.id.etWasteDescription);
        btnWasteUploadPhoto = view.findViewById(R.id.btnWasteUploadPhoto);
        ivWastePreview = view.findViewById(R.id.ivWastePreview);
        btnSubmitWasteComplaint = view.findViewById(R.id.btnSubmitWasteComplaint);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());

        setupDropdown();

        // Listeners
        btnWasteUploadPhoto.setOnClickListener(v -> checkCameraPermission());
        btnSubmitWasteComplaint.setOnClickListener(v -> validateAndSubmit());

        return view;
    }

    private void setupDropdown() {
        String[] wasteIssues = {
                "Garbage Bin Overflow",
                "Illegal Dumping",
                "Dead Animal Removal",
                "Open Drainage Issue",
                "Public Littering",
                "Bio-medical Waste",
                "E-Waste Pickup Request"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, wasteIssues);
        wasteCategoryDropdown.setAdapter(adapter);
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
            Toast.makeText(getContext(), "Unable to open camera", Toast.LENGTH_SHORT).show();
        }
    }

    private void validateAndSubmit() {
        if (wasteCategoryDropdown.getText().toString().isEmpty()) {
            Toast.makeText(getContext(), "Please select a waste category", Toast.LENGTH_SHORT).show();
            return;
        }
        if (etWasteDescription.getText().toString().trim().isEmpty()) {
            Toast.makeText(getContext(), "Please describe the waste issue", Toast.LENGTH_SHORT).show();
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
                submitToBackend();
            }).addOnFailureListener(e -> submitToBackend());
        } else {
            Toast.makeText(getContext(), "Turn on LOCATION and try again.", Toast.LENGTH_SHORT).show();
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        }
    }

    private void submitToBackend() {
        // Logic for Room/Firebase goes here
        Toast.makeText(getContext(), "Complaint Submitted!", Toast.LENGTH_LONG).show();
        resetFields();
    }

    private void resetFields() {
        if (wasteCategoryDropdown != null) wasteCategoryDropdown.setText("", false);
        if (etWasteDescription != null) etWasteDescription.setText("");

        if (ivWastePreview != null) {
            ivWastePreview.setImageDrawable(null);
            ivWastePreview.setVisibility(View.GONE);
        }

        latitude = 0.0;
        longitude = 0.0;
    }
}