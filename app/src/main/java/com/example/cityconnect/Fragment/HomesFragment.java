package com.example.cityconnect.Fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.cityconnect.R;

public class HomesFragment extends Fragment {

    public HomesFragment() {
        // Required empty constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_homes, container, false);

        // --- 1. Initialize Cards ---
        @SuppressLint({"MissingInflatedId", "LocalSuppress"})
        LinearLayout cardWater = view.findViewById(R.id.cardwater);

        @SuppressLint({"MissingInflatedId", "LocalSuppress"})
        LinearLayout cardElectricity = view.findViewById(R.id.cardelectricity);

        @SuppressLint({"MissingInflatedId", "LocalSuppress"})
        LinearLayout cardRoads = view.findViewById(R.id.cardroads);

        @SuppressLint({"MissingInflatedId", "LocalSuppress"})
        LinearLayout cardTransport = view.findViewById(R.id.cardtransport);

        @SuppressLint({"MissingInflatedId", "LocalSuppress"})
        LinearLayout cardWaste = view.findViewById(R.id.cardwaste);


        // --- 2. Add Ripple Feedback (Java only) ---
        TypedValue outValue = new TypedValue();
        requireContext().getTheme().resolveAttribute(android.R.attr.selectableItemBackground, outValue, true);

        cardWater.setBackgroundResource(outValue.resourceId);
        cardElectricity.setBackgroundResource(outValue.resourceId);
        cardRoads.setBackgroundResource(outValue.resourceId);
        cardTransport.setBackgroundResource(outValue.resourceId);
        cardWaste.setBackgroundResource(outValue.resourceId);


        // --- 3. Click Listeners ---
        cardWater.setOnClickListener(v -> openFragment(new WaterSupplyFragment()));
        cardElectricity.setOnClickListener(v -> openFragment(new ElectricityFragment()));
        cardRoads.setOnClickListener(v -> openFragment(new RoadFragment()));
        cardTransport.setOnClickListener(v -> openFragment(new TransportFragment()));
        cardWaste.setOnClickListener(v -> openFragment(new WasteFragment()));



        return view;
    }

    // ✅ Clean method with built-in aesthetic animation (No XML files needed)
    private void openFragment(Fragment fragment) {
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                // Uses the modern system "Zoom/Slide" transition automatically
                .setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN)
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit();
    }
}