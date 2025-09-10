package com.example.myapplication1111;

import android.os.Handler;

/**
 * Helper class to detect single, double, and triple clicks
 * with configurable timeout between clicks
 */
public class ClickDetector {
    
    private int clickCount = 0;
    private Handler handler = new Handler();
    private static final int CLICK_TIMEOUT = 500; // milliseconds
    private ClickListener listener;
    
    public interface ClickListener {
        void onSingleClick();
        void onDoubleClick();
        void onTripleClick();
    }
    
    public ClickDetector(ClickListener listener) {
        this.listener = listener;
    }
    
    /**
     * Call this method when a click is detected
     */
    public void onClick() {
        clickCount++;
        
        // Remove any pending callbacks
        handler.removeCallbacksAndMessages(null);
        
        // Wait for potential additional clicks
        handler.postDelayed(() -> {
            switch (clickCount) {
                case 1:
                    if (listener != null) listener.onSingleClick();
                    break;
                case 2:
                    if (listener != null) listener.onDoubleClick();
                    break;
                case 3:
                default:
                    if (listener != null) listener.onTripleClick();
                    break;
            }
            clickCount = 0;
        }, CLICK_TIMEOUT);
    }
    
    /**
     * Clean up resources
     */
    public void destroy() {
        handler.removeCallbacksAndMessages(null);
        listener = null;
    }
}