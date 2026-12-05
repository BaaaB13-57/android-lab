package com.example.myapplication;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationListener;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.UiSettings;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PointOfInterest;
import java.io.IOException;
import java.util.List;

public class MapsActivity extends AppCompatActivity implements 
        OnMapReadyCallback, 
        LocationListener, 
        GoogleMap.OnPoiClickListener {

    private static final int GPS_PERMISSION_REQUEST_CODE = 2002;
    private GoogleMap googleMapInstance;
    private UiSettings mapUiSettings;
    private TextView locationInfoTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);
        locationInfoTextView = findViewById(R.id.location_info_text);
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.google_map_fragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        googleMapInstance = googleMap;
        mapUiSettings = googleMapInstance.getUiSettings();
        mapUiSettings.setZoomControlsEnabled(true);
        mapUiSettings.setCompassEnabled(true);
        mapUiSettings.setScrollGesturesEnabled(true);
        mapUiSettings.setZoomGesturesEnabled(true);
        mapUiSettings.setTiltGesturesEnabled(true);
        mapUiSettings.setRotateGesturesEnabled(true);
        mapUiSettings.setIndoorLevelPickerEnabled(true);
        googleMapInstance.setMapType(GoogleMap.MAP_TYPE_SATELLITE);
        googleMapInstance.setTrafficEnabled(true);
        googleMapInstance.setIndoorEnabled(true);
        googleMapInstance.setOnPoiClickListener(this);
        LatLng defaultLocation = new LatLng(7.6736450324877294, 36.83693743308046);
        googleMapInstance.addMarker(new MarkerOptions().position(defaultLocation).title("Marker in Jimma"));
        googleMapInstance.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 15f));
        enableMyLocation();
    }

    private void enableMyLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) 
                == PackageManager.PERMISSION_GRANTED) {
            if (googleMapInstance != null) {
                googleMapInstance.setMyLocationEnabled(true);
                mapUiSettings.setMyLocationButtonEnabled(true);
            }
        } else {
            ActivityCompat.requestPermissions(
                this,
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                GPS_PERMISSION_REQUEST_CODE
            );
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == GPS_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                enableMyLocation();
            }
        }
    }

    public void searchLocation(String locationName) {
        if (locationName == null || locationName.trim().isEmpty()) return;
        Geocoder geocoder = new Geocoder(this);
        try {
            List<Address> addressList = geocoder.getFromLocationName(locationName, 1);
            if (addressList != null && !addressList.isEmpty()) {
                Address address = addressList.get(0);
                LatLng latLng = new LatLng(address.getLatitude(), address.getLongitude());
                googleMapInstance.addMarker(new MarkerOptions().position(latLng).title(locationName));
                googleMapInstance.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 14f));
                Toast.makeText(this, "Found: " + address.getAddressLine(0), Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Geocoding failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onPoiClick(@NonNull PointOfInterest poi) {
        Toast.makeText(this, "POI: " + poi.name + "\nID: " + poi.placeId, Toast.LENGTH_SHORT).show();
        if (locationInfoTextView != null) {
            locationInfoTextView.setText(String.format("POI: %s (Lat: %s, Lng: %s)", 
                poi.name, poi.latLng.latitude, poi.latLng.longitude));
        }
    }

    @Override
    public void onLocationChanged(@NonNull Location location) {
        if (locationInfoTextView != null) {
            locationInfoTextView.setText(String.format("Lat: %f, Lng: %f", 
                location.getLatitude(), location.getLongitude()));
        }
    }
}
