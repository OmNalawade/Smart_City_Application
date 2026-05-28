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

public class TransportFragment extends Fragment {

    private AutoCompleteTextView transportIssueDropdown;
    private TextInputEditText etTransportVehicleId, etTransportDescription;
    private LinearLayout btnUploadPhoto;
    private ShapeableImageView ivTransportPreview;
    private Button btnSubmit;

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
                        ivTransportPreview.setImageBitmap(imageBitmap);
                        ivTransportPreview.setVisibility(View.VISIBLE);
                        Toast.makeText(getContext(), "Photo Attached", Toast.LENGTH_SHORT).show();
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
                else Toast.makeText(getContext(), "Location permission required to track issue", Toast.LENGTH_SHORT).show();
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_transport, container, false);

        // --- INITIALIZE VIEWS ---
        transportIssueDropdown = view.findViewById(R.id.transportIssueDropdown);
        etTransportVehicleId = view.findViewById(R.id.etTransportVehicleId);
        etTransportDescription = view.findViewById(R.id.etTransportDescription);
        btnUploadPhoto = view.findViewById(R.id.btnTransportUploadPhoto);
        ivTransportPreview = view.findViewById(R.id.ivTransportPreview);
        btnSubmit = view.findViewById(R.id.btnSubmitTransportComplaint);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());

        setupDropdown();

        // Listeners
        btnUploadPhoto.setOnClickListener(v -> checkCameraPermission());
        btnSubmit.setOnClickListener(v -> validateAndSubmit());

        return view;
    }

    private void setupDropdown() {
        String[] transportIssues = {
                "Bus Late Arrival",
                "Reckless Driving",
                "Too Much Crowd",
                "Over Speeding",
                "Unclean Vehicle",
                "Staff Misbehavior",
                "Route Not Followed"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, transportIssues);
        transportIssueDropdown.setAdapter(adapter);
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
        if (transportIssueDropdown.getText().toString().isEmpty()) {
            Toast.makeText(getContext(), "Please select a transport service", Toast.LENGTH_SHORT).show();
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
        // This is the simulation point for Firebase/API integration
        Toast.makeText(getContext(), "Complaint Submitted!", Toast.LENGTH_LONG).show();
        resetFields();
    }

    private void resetFields() {
        if (transportIssueDropdown != null) transportIssueDropdown.setText("", false);
        if (etTransportVehicleId != null) etTransportVehicleId.setText("");
        if (etTransportDescription != null) etTransportDescription.setText("");

        if (ivTransportPreview != null) {
            ivTransportPreview.setImageDrawable(null);
            ivTransportPreview.setVisibility(View.GONE);
        }

        latitude = 0.0;
        longitude = 0.0;
    }
}