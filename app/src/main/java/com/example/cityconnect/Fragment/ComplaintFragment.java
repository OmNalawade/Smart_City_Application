package com.example.cityconnect.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cityconnect.ComplaintAdapter;
import com.example.cityconnect.Models.Complaint;
import com.example.cityconnect.R;
import com.example.cityconnect.database.AppDatabase;

import java.util.List;

public class ComplaintFragment extends Fragment {

    private TextView tvViewAllHistory;
    private TextView tvCountPending, tvCountProgress, tvCountResolved;
    private CardView cardPending, cardInProgress, cardResolved;
    private RecyclerView rvComplaintHistory;
    private ComplaintAdapter adapter;

    public ComplaintFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_complaint, container, false);

        // 1. Initialize views
        tvViewAllHistory = view.findViewById(R.id.tvViewAllHistory);
        cardPending = view.findViewById(R.id.cardStatusPending);
        cardInProgress = view.findViewById(R.id.cardStatusInProgress);
        cardResolved = view.findViewById(R.id.cardStatusResolved);

        // 2. Initialize the count TextViews (Check IDs in fragment_complaint.xml)
        tvCountPending = view.findViewById(R.id.tvCountPending);
        tvCountProgress = view.findViewById(R.id.tvCountProgress);
        tvCountResolved = view.findViewById(R.id.tvCountResolved);

        // 3. Initialize RecyclerView
        rvComplaintHistory = view.findViewById(R.id.rvComplaintHistory);
        rvComplaintHistory.setLayoutManager(new LinearLayoutManager(getContext()));

        setupListeners();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh data whenever user returns to this screen
        loadDataFromDatabase();
    }

    private void loadDataFromDatabase() {
        new Thread(() -> {
            try {
                // Fetch data using the Singleton Database instance
                AppDatabase db = AppDatabase.getInstance(getContext());
                List<Complaint> complaintList = db.complaintDao().getAllComplaints();

                // Get counts for dashboard
                int pendingCount = db.complaintDao().getCountByStatus("Pending");
                int progressCount = db.complaintDao().getCountByStatus("In Progress");
                int resolvedCount = db.complaintDao().getCountByStatus("Resolved");

                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        // Update UI Texts
                        tvCountPending.setText(String.valueOf(pendingCount));
                        tvCountProgress.setText(String.valueOf(progressCount));
                        tvCountResolved.setText(String.valueOf(resolvedCount));

                        // Pass list to Adapter
                        adapter = new ComplaintAdapter(complaintList);
                        rvComplaintHistory.setAdapter(adapter);
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void setupListeners() {
        if (tvViewAllHistory != null) {
            tvViewAllHistory.setOnClickListener(v ->
                    Toast.makeText(getContext(), "Showing all history...", Toast.LENGTH_SHORT).show());
        }

        cardPending.setOnClickListener(v -> filterHistory("Pending"));
        cardInProgress.setOnClickListener(v -> filterHistory("In Progress"));
        cardResolved.setOnClickListener(v -> filterHistory("Resolved"));
    }

    private void filterHistory(String status) {
        Toast.makeText(getContext(), "Filtering by: " + status, Toast.LENGTH_SHORT).show();
    }
}