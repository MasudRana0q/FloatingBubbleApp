package com.example.myapplication1111;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.PixelFormat;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.Toast;

/**
 * Floating Bubble Service
 * Creates and manages a draggable floating bubble with click detection
 */
public class FloatingBubbleService extends Service {
    
    private WindowManager windowManager;
    private View bubbleView;
    private WindowManager.LayoutParams params;
    private SharedPreferences prefs;
    private CameraManager cameraManager;
    private String cameraId;
    private boolean isFlashlightOn = false;
    
    // Click detection variables
    private int clickCount = 0;
    private Handler clickHandler = new Handler();
    private static final int CLICK_TIMEOUT = 500; // milliseconds
    
    @Override
    public void onCreate() {
        super.onCreate();
        
        try {
            // Initialize preferences and camera manager
            prefs = getSharedPreferences("BubbleSettings", MODE_PRIVATE);
            cameraManager = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
            
            if (cameraManager != null) {
                String[] cameraIds = cameraManager.getCameraIdList();
                if (cameraIds.length > 0) {
                    cameraId = cameraIds[0];
                }
            }
            
            createFloatingBubble();
        } catch (Exception e) {
            // Service will stop if there's an error
            stopSelf();
        }
    }
    
    /**
     * Create and display the floating bubble
     */
    private void createFloatingBubble() {
        try {
            windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
            
            // Inflate bubble layout
            LayoutInflater inflater = (LayoutInflater) getSystemService(LAYOUT_INFLATER_SERVICE);
            bubbleView = inflater.inflate(R.layout.floating_bubble, null);
            
            // Setup window parameters for overlay
            params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ?
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY :
                    WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
            );
            
            params.gravity = Gravity.TOP | Gravity.LEFT;
            params.x = 100;
            params.y = 200;
            
            // Add bubble to window
            windowManager.addView(bubbleView, params);
            
            setupBubbleInteraction();
        } catch (Exception e) {
            stopSelf();
        }
    }
    
    /**
     * Setup touch and click interactions for the bubble
     */
    private void setupBubbleInteraction() {
        try {
            ImageView bubbleIcon = bubbleView.findViewById(R.id.bubbleIcon);
            
            bubbleIcon.setOnTouchListener(new View.OnTouchListener() {
                private int initialX, initialY;
                private float initialTouchX, initialTouchY;
                private boolean isDragging = false;
                
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    try {
                        switch (event.getAction()) {
                            case MotionEvent.ACTION_DOWN:
                                initialX = params.x;
                                initialY = params.y;
                                initialTouchX = event.getRawX();
                                initialTouchY = event.getRawY();
                                isDragging = false;
                                return true;
                                
                            case MotionEvent.ACTION_MOVE:
                                int deltaX = (int) (event.getRawX() - initialTouchX);
                                int deltaY = (int) (event.getRawY() - initialTouchY);
                                
                                // Check if user is dragging
                                if (Math.abs(deltaX) > 15 || Math.abs(deltaY) > 15) {
                                    isDragging = true;
                                    params.x = initialX + deltaX;
                                    params.y = initialY + deltaY;
                                    windowManager.updateViewLayout(bubbleView, params);
                                }
                                return true;
                                
                            case MotionEvent.ACTION_UP:
                                if (!isDragging) {
                                    handleBubbleClick();
                                }
                                return true;
                        }
                    } catch (Exception e) {
                        // Ignore touch errors
                    }
                    return false;
                }
            });
        } catch (Exception e) {
            // Ignore setup errors
        }
    }
    
    /**
     * Handle bubble click with multi-click detection
     */
    private void handleBubbleClick() {
        try {
            clickCount++;
            
            // Remove any pending click actions
            clickHandler.removeCallbacksAndMessages(null);
            
            // Wait for potential additional clicks
            clickHandler.postDelayed(() -> {
                performAction(clickCount);
                clickCount = 0;
            }, CLICK_TIMEOUT);
        } catch (Exception e) {
            // Reset click count on error
            clickCount = 0;
        }
    }
    
    /**
     * Perform action based on click count and user settings
     */
    private void performAction(int clicks) {
        try {
            int actionIndex;
            
            switch (clicks) {
                case 1:
                    actionIndex = prefs.getInt("singleClick", 0);
                    break;
                case 2:
                    actionIndex = prefs.getInt("doubleClick", 1);
                    break;
                case 3:
                default:
                    actionIndex = prefs.getInt("tripleClick", 2);
                    break;
            }
            
            executeAction(actionIndex);
        } catch (Exception e) {
            showToast("Action error: " + e.getMessage());
        }
    }
    
    /**
     * Execute the specified action
     */
    private void executeAction(int actionIndex) {
        try {
            switch (actionIndex) {
                case 0: // Toggle Flashlight
                    toggleFlashlight();
                    break;
                case 1: // Go Back
                    simulateBackButton();
                    break;
                case 2: // Open Camera
                    openCamera();
                    break;
                case 3: // Show Toast
                default:
                    showToast("Bubble clicked!");
                    break;
            }
        } catch (Exception e) {
            showToast("Error: " + e.getMessage());
        }
    }
    
    /**
     * Show toast message
     */
    private void showToast(String message) {
        try {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            // Ignore toast errors
        }
    }
    
    /**
     * Simulate back button press
     */
    private void simulateBackButton() {
        try {
            Runtime.getRuntime().exec("input keyevent 4");
            showToast("Back button pressed");
        } catch (Exception e) {
            showToast("Back button failed");
        }
    }
    
    /**
     * Toggle flashlight on/off
     */
    private void toggleFlashlight() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && cameraManager != null && cameraId != null) {
                cameraManager.setTorchMode(cameraId, !isFlashlightOn);
                isFlashlightOn = !isFlashlightOn;
                showToast("Flashlight " + (isFlashlightOn ? "ON" : "OFF"));
            } else {
                showToast("Flashlight not available");
            }
        } catch (CameraAccessException e) {
            showToast("Flashlight error");
        }
    }
    
    /**
     * Open camera application
     */
    private void openCamera() {
        try {
            Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            cameraIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(cameraIntent);
            showToast("Opening camera");
        } catch (Exception e) {
            showToast("Camera error");
        }
    }
    
    @Override
    public void onDestroy() {
        super.onDestroy();
        
        try {
            // Turn off flashlight if it's on
            if (isFlashlightOn && cameraManager != null && cameraId != null) {
                cameraManager.setTorchMode(cameraId, false);
            }
        } catch (Exception e) {
            // Ignore cleanup errors
        }
        
        try {
            if (bubbleView != null && windowManager != null) {
                windowManager.removeView(bubbleView);
            }
        } catch (Exception e) {
            // Ignore cleanup errors
        }
        
        try {
            if (clickHandler != null) {
                clickHandler.removeCallbacksAndMessages(null);
            }
        } catch (Exception e) {
            // Ignore cleanup errors
        }
    }
    
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}