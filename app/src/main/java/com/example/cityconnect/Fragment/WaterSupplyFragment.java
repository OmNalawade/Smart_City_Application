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
import com.google.android.material.textfield.TextInputEditText;

public class WaterSupplyFragment extends Fragment {

    private AutoCompleteTextView issueTypeDropdown;
    private TextInputEditText etDescription;
    private View btnUploadPhoto;
    private Button btnSubmit;
    private com.google.android.material.imageview.ShapeableImageView ivwaterPreview;

    private FusedLocationProviderClient fusedLocationClient;
    private double latitude = 0.0, longitude = 0.0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_water_supply, container, false);

        issueTypeDropdown = view.findViewById(R.id.issueTypeDropdown);
        etDescription = view.findViewById(R.id.etDescription);
        btnUploadPhoto = view.findViewById(R.id.btnUploadPhoto);
        btnSubmit = view.findViewById(R.id.btnSubmitComplaint);
        ivwaterPreview = view.findViewById(R.id.ivwaterPreview);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());

        setupDropdown();
        setupPhotoPicker();

        btnSubmit.setOnClickListener(v -> validateAndSubmit());

        return view;
    }

    private void setupDropdown() {
        String[] issues = {"Pipe Leakage", "No Water Supply", "Dirty Water", "Low Pressure", "Broken Meter"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, issues);
        issueTypeDropdown.setAdapter(adapter);
    }

    // --- PHOTO HANDLING ---

    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    if (extras != null) {
                        Bitmap imageBitmap = (Bitmap) extras.get("data");
                        ivwaterPreview.setImageBitmap(imageBitmap);
                        ivwaterPreview.setVisibility(View.VISIBLE); // Show the preview
                        Toast.makeText(getContext(), "Photo Attached", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    private final ActivityResultLauncher<String> cameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    openCamera();
                } else {
                    Toast.makeText(getContext(), "Camera permission is required", Toast.LENGTH_SHORT).show();
                }
            });

    private void setupPhotoPicker() {
        btnUploadPhoto.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
            }
        });
    }

    private void openCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        // Direct launch is safer on modern Android than resolveActivity checks
        try {
            cameraLauncher.launch(takePictureIntent);
        } catch (Exception e) {
            Toast.makeText(getContext(), "Unable to open camera", Toast.LENGTH_SHORT).show();
        }
    }

    // --- LOCATION & SUBMISSION ---

    private void validateAndSubmit() {
        String selectedIssue = issueTypeDropdown.getText().toString();
        String description = etDescription.getText().toString().trim();

        if (selectedIssue.isEmpty()) {
            Toast.makeText(getContext(), "Please select an issue type", Toast.LENGTH_SHORT).show();
            return;
        }
        if (description.isEmpty()) {
            etDescription.setError("Please describe the issue");
            return;
        }

        fetchLocationAndUpload(selectedIssue, description);
    }

    private void fetchLocationAndUpload(String issue, String desc) {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {

            fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
                if (location != null) {
                    latitude = location.getLatitude();
                    longitude = location.getLongitude();
                    Toast.makeText(getContext(), "Complaint Submitted!", Toast.LENGTH_LONG).show();
                    etDescription.setText("");
                    issueTypeDropdown.setText("");
                } else {
                    Toast.makeText(getContext(), "Turn on LOCATION and try again.", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        }
    }

    private final ActivityResultLauncher<String> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    validateAndSubmit();
                } else {
                    Toast.makeText(getContext(), "Location permission required", Toast.LENGTH_SHORT).show();
                }
            });
}