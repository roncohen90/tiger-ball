package com.roncohen.tigerball;

/**
 * Global constants and scaling utilities for screen independence.
 */
public class Constants {
    // Reference resolution used during initial development
    public static final float REF_WIDTH = 1280f;
    public static final float REF_HEIGHT = 720f;

    // Actual scale factors calculated at runtime
    public static float SCALE_X = 1.0f;
    public static float SCALE_Y = 1.0f;

    /**
     * Scales a horizontal value based on screen width.
     */
    public static float scaleX(float val) {
        return val * SCALE_X;
    }

    /**
     * Scales a vertical value based on screen height.
     */
    public static float scaleY(float val) {
        return val * SCALE_Y;
    }
}