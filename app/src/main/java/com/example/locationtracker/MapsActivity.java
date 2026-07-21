package com.example.locationtracker;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;
    private FirebaseFirestore db;
    private String userRealName;
    private LatLng currentUserLocation;
    private Marker userMarker;

    // MACHANG COORDINATES
    private final LatLng MACHANG = new LatLng(5.7725, 102.2234);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);

        // ✅ STEP 4: ADD ABOUT BUTTON FUNCTIONALITY
        Button aboutButton = findViewById(R.id.aboutButton);
        aboutButton.setOnClickListener(v -> {
            Intent intent = new Intent(MapsActivity.this, AboutActivity.class);
            startActivity(intent);
        });

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("USER_REAL_NAME")) {
            userRealName = intent.getStringExtra("USER_REAL_NAME");
            Toast.makeText(this, "Welcome, " + userRealName + "!", Toast.LENGTH_LONG).show();
        }

        db = FirebaseFirestore.getInstance();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // 1. Add the 5 Machang Clinics
        LatLng hospitalMachang = new LatLng(5.7725, 102.2234);
        LatLng kkMachang = new LatLng(5.7656, 102.2236);
        LatLng kkPulaiChondong = new LatLng(5.8735, 102.2356);
        LatLng kkTemangan = new LatLng(5.7050, 102.1481);
        LatLng kkPangkalKalong = new LatLng(5.8450, 102.2340);

        mMap.addMarker(new MarkerOptions().position(hospitalMachang).title("Hospital Machang"));
        mMap.addMarker(new MarkerOptions().position(kkMachang).title("Klinik Kesihatan Machang"));
        mMap.addMarker(new MarkerOptions().position(kkPulaiChondong).title("Klinik Kesihatan Pulai Chondong"));
        mMap.addMarker(new MarkerOptions().position(kkTemangan).title("Klinik Kesihatan Temangan"));
        mMap.addMarker(new MarkerOptions().position(kkPangkalKalong).title("Klinik Kesihatan Pangkal Kalong"));

        // 2. FORCE THE MAP TO STAY ON MACHANG
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(MACHANG, 11.5f));

        // 3. Check Location Permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true); // Shows the blue dot
            getCurrentLocation(); // Adds a custom marker and sends to server
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    1);
        }
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        currentUserLocation = new LatLng(location.getLatitude(), location.getLongitude());

                        // Add a custom marker for the user
                        if (userMarker != null) {
                            userMarker.remove();
                        }
                        userMarker = mMap.addMarker(new MarkerOptions()
                                .position(currentUserLocation)
                                .title("You are here")
                                .snippet("Current Location"));

                        // The map STAYS on Machang showing clinics.
                        // User location shows as a marker AND a blue dot.
                        // Click the "My Location" button on the top-right of the map to zoom to yourself.

                        // Send location to server
                        sendLocationToServer(location);
                    } else {
                        Toast.makeText(this, "Unable to get location. Showing Machang.", Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void sendLocationToServer(Location location) {
        Map<String, Object> locationData = new HashMap<>();
        locationData.put("userName", userRealName);
        locationData.put("latitude", location.getLatitude());
        locationData.put("longitude", location.getLongitude());
        locationData.put("timestamp", new Date());

        db.collection("Locations")
                .add(locationData)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Location sent to server!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to send location", Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                        == PackageManager.PERMISSION_GRANTED) {
                    mMap.setMyLocationEnabled(true);
                    getCurrentLocation();
                }
            } else {
                Toast.makeText(this, "Location permission required.", Toast.LENGTH_LONG).show();
            }
        }
    }
}