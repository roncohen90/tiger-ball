package com.roncohen.tigerball;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;

/**
 * Goal container. Physics are handled by invisible Bricks in the collection.
 */
public class Barrel {
    private float x, y, w, h;
    private Bitmap bitmap;

    public Barrel(float x, float y, float w, float h, Bitmap bmp) {
        this.x = x; this.y = y;
        this.w = w; this.h = h;
        this.bitmap = Bitmap.createScaledBitmap(bmp, (int) w, (int) h, true);
    }

    public void draw(Canvas canvas) {
        canvas.drawBitmap(bitmap, x, y, new Paint());
    }

    public boolean iscrash(Ball ball) { return false; } // Handled by collection walls

    public float getX() { return x; }
    public float getY() { return y; }
    public float getW() { return w; }
    public float getH() { return h; }
}