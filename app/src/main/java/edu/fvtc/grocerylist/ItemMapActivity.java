package edu.fvtc.grocerylist;

import static android.content.pm.PackageManager.PERMISSION_GRANTED;

import static androidx.core.content.ContextCompat.getSystemService;

import static edu.fvtc.grocerylist.MainActivity.API;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Point;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.media.tv.AdResponse;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.snackbar.Snackbar;

import org.w3c.dom.Text;

import java.util.ArrayList;
import java.util.List;

public class ItemMapActivity extends AppCompatActivity implements OnMapReadyCallback {

    Item item;
    List<Item> items;
    LocationRequest locationRequest;
    LocationCallback locationCallback;
    public static final String TAG = "ItemMapActivity";
    final int PERMISSION_REQUEST_LOCATION = 101;
    public static int LOOKUP = 1;
    int itemId;

    SensorManager sensorManager;
    Sensor accelerometer;
    Sensor magnetometer;
    TextView textHeading;
    FusedLocationProviderClient fusedLocationClient;
    GoogleMap gMap;

    List<Address> addresses;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.d(TAG, "onCreate: Begin");
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_map);

        Bundle extras = getIntent().getExtras();
        itemId = extras.getInt("itemid");

        RestClient.execGetOneRequest(API + "/" + itemId, this,
                new VolleyCallback() {
                    @Override
                    public <T> void onSuccess(ArrayList<T> result) {
                        Log.d(TAG, "onSuccess: Successful");
                        items = (ArrayList<Item>) result;
                    }
                },
                Item.class);

        initFindButton();
        initLookUpButton();
        initFromMyLocationButton();
        initsaveButton();
        List<Address> addresses = null;

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        createLocationRequest();
        createLocationCallback();

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);

        Log.d(TAG, "onCreate: 1");

        if (accelerometer != null && magnetometer != null) {
            Log.d(TAG, "onCreate: 2");
            //sensorManager.registerListener(sensorEventListener, accelerometer, SensorManager.SENSOR_DELAY_FASTEST);
            Log.d(TAG, "onCreate: 3");
            //sensorManager.registerListener(sensorEventListener, magnetometer, SensorManager.SENSOR_DELAY_FASTEST);
            Log.d(TAG, "onCreate: 4");
        } else {
            Log.d(TAG, "onCreate: Sensors not found");
        }

        //startLocationUpdates();

        textHeading = findViewById(R.id.textHeading);
       // this.setTitle(getString(R.string.item_map)); df
        Log.d(TAG, "onCreate: End");
    }

    private void initsaveButton() {
        Button btnSave = findViewById(R.id.btnSave);


        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                TextView tvLong = findViewById(R.id.textLongitude);
                TextView tvLat = findViewById(R.id.textLatitude);

                double newLong = Double.parseDouble(tvLong.getText().toString());
                double newLat = Double.parseDouble(tvLat.getText().toString());;

                items.get(0).setLongitude(newLong);
                items.get(0).setLatitude(newLat);


                RestClient.execPutRequest(items.get(0),
                        API + "/" + items.get(0).getId(),
                        ItemMapActivity.this,
                        new VolleyCallback() {
                            @Override
                            public <T> void onSuccess(ArrayList<T> result) {
                                Log.d(TAG, "onSuccess: ");
                            }
                        }, Item.class);
            }
        });
    }

    private void initLookUpButton() {
        Button btnLookUp = findViewById(R.id.btnLookUp);

        btnLookUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                LOOKUP = 1;
                TextView tvAddress = findViewById(R.id.textAddress);
                EditText etAddress = findViewById(R.id.editAddress);
                EditText etCity = findViewById(R.id.editCity);
                EditText etState = findViewById(R.id.editState);
                EditText etZip = findViewById(R.id.editZipcode);

                tvAddress.setVisibility(View.VISIBLE);
                etAddress.setVisibility(View.VISIBLE);
                etCity.setVisibility(View.VISIBLE);
                etState.setVisibility(View.VISIBLE);
                etZip.setVisibility(View.VISIBLE);

                stopLocationUpdates();
            }
        });
    }

    private void initFromMyLocationButton() {
        Button btnFromMyLocation = findViewById(R.id.btnFromMyLocation);

        btnFromMyLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                TextView tvAddress = findViewById(R.id.textAddress);
                EditText etAddress = findViewById(R.id.editAddress);
                EditText etCity = findViewById(R.id.editCity);
                EditText etState = findViewById(R.id.editState);
                EditText etZip = findViewById(R.id.editZipcode);

                etAddress.setText("");
                etCity.setText("");
                etState.setText("");
                etZip.setText("");

                tvAddress.setVisibility(View.INVISIBLE);
                etAddress.setVisibility(View.INVISIBLE);
                etCity.setVisibility(View.INVISIBLE);
                etState.setVisibility(View.INVISIBLE);
                etZip.setVisibility(View.INVISIBLE);

                startLocationUpdates();

            }
        });
    }

    private void initFindButton() {
        Button btnFind = findViewById(R.id.btnFind);

        btnFind.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Geocoder geocoder = new Geocoder(ItemMapActivity.this);
                addresses = null;

                EditText editAddress = findViewById(R.id.editAddress);
                EditText editCity = findViewById(R.id.editCity);
                EditText editState = findViewById(R.id.editState);
                EditText editZip = findViewById(R.id.editZipcode);

                String address = editAddress.getText() + ", " +
                        editCity.getText()  + ", " +
                        editState.getText()  + ", " +
                        editZip.getText();

                try {
                    addresses = geocoder.getFromLocationName(address, 1);
                    TextView textLatitude = findViewById(R.id.textLatitude);
                    TextView textLongitude = findViewById(R.id.textLongitude);
                    //TextView textAccuracy = findViewById(R.id.textAccuracy);

                    textLatitude.setText(String.valueOf(addresses.get(0).getLatitude()));
                    textLongitude.setText(String.valueOf(addresses.get(0).getLongitude()));
                    //textAccuracy.setText(String.valueOf(addresses.get(0).getAccuracy()));
                    Log.d(TAG, "onClick: " + addresses.get(0).getLatitude()
                            + " " + addresses.get(0).getLongitude());

                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        });
    }

    private void createLocationCallback() {
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                super.onLocationResult(locationResult);
                if (locationResult == null) {
                    Log.d(TAG, "onLocationResult: ");
                    return;
                }

                for (Location location : locationResult.getLocations()) {
                    Log.d(TAG, "onLocationResult: Lat: " + location.getLatitude() +
                            "Lon: " + location.getLongitude() +
                            "Accuracy: " + location.getAccuracy());
                    TextView textLatitude = findViewById(R.id.textLatitude);
                    TextView textLongitude = findViewById(R.id.textLongitude);
                    textLatitude.setText(String.valueOf(location.getLatitude()));
                    textLongitude.setText(String.valueOf(location.getLongitude()));


                }
            }
        };
    }

    private void createLocationRequest() {
        Log.d(TAG, "createLocationRequest: ");
        locationRequest = LocationRequest.create();
        locationRequest.setInterval(3000);
        locationRequest.setFastestInterval(3000);
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
    }

    private SensorEventListener sensorEventListener = new SensorEventListener() {
        float[] accelerometerValues;
        float[] magnetometerValues;

        @Override
        public void onSensorChanged(SensorEvent sensorEvent) {
            Log.d(TAG, "onSensorChanged: ");

            if (sensorEvent.sensor.getType() == Sensor.TYPE_ACCELEROMETER)
                accelerometerValues = sensorEvent.values;

            if (sensorEvent.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD)
                magnetometerValues = sensorEvent.values;

            if (accelerometerValues != null && magnetometerValues != null) {
                float R[] = new float[9];
                float I[] = new float[9];

                boolean success = SensorManager.getRotationMatrix(R, I, accelerometerValues, magnetometerValues);
                String direction;
                if (success) {
                    float orientation[] = new float[3];
                    SensorManager.getOrientation(R, orientation);
                    float azimuth = (float) Math.toDegrees(orientation[0]);
                    if (azimuth < 0.0f) {
                        azimuth += 360;
                    }

                    Log.d(TAG, "onSensorChanged: " + azimuth);

                    if (azimuth >= 315 || azimuth < 45)
                        direction = "N";
                    else if (azimuth >= 225 && azimuth < 315)
                        direction = "W";
                    else if (azimuth >= 135 && azimuth < 255)
                        direction = "S";
                    else
                        direction = "E";

                    Log.d(TAG, "onSensorChanged: " + direction);
                    textHeading.setText(direction);

                }

            }
        }

        @Override
        public void onAccuracyChanged(Sensor sensor, int i) {

        }
    };

    private void startLocationUpdates() {
        Log.d(TAG, "startLocationUpdates: ");

        // Check the API version
        if(Build.VERSION.SDK_INT >= 23) {
            // Check for the manifest permission
            if (ContextCompat.checkSelfPermission(ItemMapActivity.this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PERMISSION_GRANTED) {
                if (ActivityCompat.shouldShowRequestPermissionRationale(ItemMapActivity.this, android.Manifest.permission.ACCESS_FINE_LOCATION)) {
                    Snackbar.make(findViewById(R.id.main), "Teams requires this permission to find your location.",
                            Snackbar.LENGTH_INDEFINITE).setAction("OK", new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Log.d(TAG, "onClick: snackBar");
                            ActivityCompat.requestPermissions(ItemMapActivity.this,
                                    new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION}, PERMISSION_REQUEST_LOCATION);
                        }
                    }).show();
                } else {
                    Log.d(TAG, "check Location Request Permission: 1");
                    ActivityCompat.requestPermissions(ItemMapActivity.this,
                            new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, PERMISSION_REQUEST_LOCATION);
                }
            } else {
                Log.d(TAG, "check Location Request Permission: 2");
            }
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, null);
        }
    }

    private void stopLocationUpdates() {
        fusedLocationClient.removeLocationUpdates(locationCallback);
    }

    @Override
    public void onResume()
    {
        super.onResume();

    }

    @Override
    public void onPause()
    {
        super.onPause();
        stopLocationUpdates();
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        try {
            Log.d(TAG, "onMapReady: Begin");
            gMap = googleMap;
            gMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);

            Point point = new Point();
            WindowManager windowManager = getWindowManager();
            windowManager.getDefaultDisplay().getSize(point);

            item = items.get(0);

            if(item != null)
            {
                LatLngBounds.Builder builder = new LatLngBounds.Builder();

                LatLng marker = new LatLng(item.getLatitude(), item.getLongitude());
                builder.include(marker);

                gMap.addMarker(new MarkerOptions()
                        .position(marker));

                gMap.animateCamera(CameraUpdateFactory.newLatLngZoom(marker, 13f));
            }



        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}