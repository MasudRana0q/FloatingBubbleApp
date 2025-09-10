package com.example.myapplication1111;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.Toast;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

/**
 * Main Activity for Floating Bubble App
 * Provides UI to control floating bubble service and configure click actions
 */
public class MainActivity extends Activity {
    
    private static final int OVERLAY_PERMISSION_REQUEST_CODE = 1001;
    private static final int CAMERA_PERMISSION_REQUEST_CODE = 1002;
    private Switch bubbleSwitch;
    private Spinner singleClickSpinner, doubleClickSpinner, tripleClickSpinner;
    private SharedPreferences prefs;
    
    // Available actions for bubble clicks
    private final String[] actions = {
        "Toggle Flashlight",
        "Go Back", 
        "Open Camera",
        "Show Toast"
    };
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        try {
            setContentView(R.layout.activity_main);
            
            // Initialize SharedPreferences for storing user settings
            prefs = getSharedPreferences("BubbleSettings", MODE_PRIVATE);
            
            initializeViews();
            setupSpinners();
            setupBubbleSwitch();
            loadSavedSettings();
            requestPermissions();
            
        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    
    /**
     * Request necessary permissions
     */
    private void requestPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) 
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, 
                new String[]{Manifest.permission.CAMERA}, 
                CAMERA_PERMISSION_REQUEST_CODE);
        }
    }
    
    /**
     * Initialize all UI components
     */
    private void initializeViews() {
        try {
            bubbleSwitch = findViewById(R.id.bubbleSwitch);
            singleClickSpinner = findViewById(R.id.singleClickSpinner);
            doubleClickSpinner = findViewById(R.id.doubleClickSpinner);
            tripleClickSpinner = findViewById(R.id.tripleClickSpinner);
            Button saveButton = findViewById(R.id.saveButton);
            
            saveButton.setOnClickListener(v -> saveSettings());
        } catch (Exception e) {
            Toast.makeText(this, "UI Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    
    /**
     * Setup dropdown spinners with available actions
     */
    private void setupSpinners() {
        try {
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
                android.R.layout.simple_spinner_item, actions);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            
            singleClickSpinner.setAdapter(adapter);
            doubleClickSpinner.setAdapter(adapter);
            tripleClickSpinner.setAdapter(adapter);
        } catch (Exception e) {
            Toast.makeText(this, "Spinner Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    
    /**
     * Setup bubble service toggle switch
     */
    private void setupBubbleSwitch() {
        try {
            bubbleSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    // Check if overlay permission is granted
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && 
                        !Settings.canDrawOverlays(this)) {
                        requestOverlayPermission();
                        bubbleSwitch.setChecked(false);
                    } else {
                        startBubbleService();
                    }
                } else {
                    stopBubbleService();
                }
            });
        } catch (Exception e) {
            Toast.makeText(this, "Switch Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    
    /**
     * Request overlay permission for floating bubble
     */
    private void requestOverlayPermission() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
                startActivityForResult(intent, OVERLAY_PERMISSION_REQUEST_CODE);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Permission Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    
    /**
     * Start floating bubble service
     */
    private void startBubbleService() {
        try {
            Intent serviceIntent = new Intent(this, FloatingBubbleService.class);
            startService(serviceIntent);
            Toast.makeText(this, "Floating bubble enabled", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Service Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    
    /**
     * Stop floating bubble service
     */
    private void stopBubbleService() {
        try {
            Intent serviceIntent = new Intent(this, FloatingBubbleService.class);
            stopService(serviceIntent);
            Toast.makeText(this, "Floating bubble disabled", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Stop Service Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    
    /**
     * Save user settings to SharedPreferences
     */
    private void saveSettings() {
        try {
            SharedPreferences.Editor editor = prefs.edit();
            editor.putInt("singleClick", singleClickSpinner.getSelectedItemPosition());
            editor.putInt("doubleClick", doubleClickSpinner.getSelectedItemPosition());
            editor.putInt("tripleClick", tripleClickSpinner.getSelectedItemPosition());
            editor.apply();
            
            Toast.makeText(this, "Settings saved", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Save Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    
    /**
     * Load previously saved settings
     */
    private void loadSavedSettings() {
        try {
            singleClickSpinner.setSelection(prefs.getInt("singleClick", 0));
            doubleClickSpinner.setSelection(prefs.getInt("doubleClick", 1));
            tripleClickSpinner.setSelection(prefs.getInt("tripleClick", 2));
        } catch (Exception e) {
            Toast.makeText(this, "Load Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        try {
            if (requestCode == OVERLAY_PERMISSION_REQUEST_CODE) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && 
                    Settings.canDrawOverlays(this)) {
                    bubbleSwitch.setChecked(true);
                    startBubbleService();
                } else {
                    Toast.makeText(this, "Overlay permission required", Toast.LENGTH_LONG).show();
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "Result Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Camera permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
}