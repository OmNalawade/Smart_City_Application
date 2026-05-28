package com.example.cityconnect;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.Fragment;

import com.example.cityconnect.Fragment.ComplaintFragment;
import com.example.cityconnect.Fragment.EmergencyFragment;
import com.example.cityconnect.Fragment.HomesFragment;
import com.example.cityconnect.Fragment.MapFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // ✅ Status bar color
        getWindow().setStatusBarColor(
                ContextCompat.getColor(this, R.color.teal_dark)
        );

        // ✅ White status bar icons
        WindowInsetsControllerCompat controller =
                new WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(false);

        // ✅ Bottom Navigation
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);

        // ❌ REMOVE ALL INSETS / EDGE-TO-EDGE CODE (important)
        // ❌ No ViewCompat
        // ❌ No EdgeToEdge

        // ✅ Remove tint (so icons show properly)
        bottomNav.setItemIconTintList(null);

        // ✅ Default Fragment
        if (savedInstanceState == null) {
            loadFragment(new HomesFragment());
            bottomNav.setSelectedItemId(R.id.nav_home);
        }

        // ✅ Navigation handling
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;

            int id = item.getItemId();

            if (id == R.id.nav_home) {
                selectedFragment = new HomesFragment();
            } else if (id == R.id.nav_chatbot) {
                selectedFragment = new EmergencyFragment();
            } else if (id == R.id.nav_complaints) {
                selectedFragment = new ComplaintFragment();
            } else if (id == R.id.nav_map) {
                selectedFragment = new MapFragment();
            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment);
                return true;
            }
            return false;
        });
    }

    // ✅ Fragment loader
    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}