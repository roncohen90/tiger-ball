package com.roncohen.tigerball;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;

/**
 * Obstacle class. Kind 3 is invisible (used for barrel collision walls).
 */
public class Brick {
    private int kind; // 1: Green, 2: Blue, 3: Invisible
    private float x, y, w, h;
    private Bitmap bitmap1, bitmap2;

    public Brick(float x, float y, float w, float h, Bitmap b1, Bitmap b2, int kind) {
        this.x = x; this.y = y;
        this.w = w; this.h = h;
        this.kind = kind;
        if (kind != 3) { // Only scale bitmaps for visible bricks
            this.bitmap1 = Bitmap.createScaledBitmap(b1, (int) w, (int) h, true);
            this.bitmap2 = Bitmap.createScaledBitmap(b2, (int) w, (int) h, true);
        }
    }

    public void draw(Canvas canvas) {
        Paint p = new Paint();
        if (kind == 1) canvas.drawBitmap(bitmap1, x, y, p);
        else if (kind == 2) canvas.drawBitmap(bitmap2, x, y, p);
        // Kind 3 is not drawn
    }

    public boolean iscrash(Ball ball) {
        float bCx = ball.getCx(), bCy = ball.getCy(), bR = ball.getR();
        // AABB Collision Detection
        if (bCx + bR > x && bCx - bR < x + w && bCy + bR > y && bCy - bR < y + h) {
            resolveCollision(ball);
            return true;
        }
        return false;
    }

    private void resolveCollision(Ball ball) {
        float bCx = ball.getCx(), bCy = ball.getCy(), bR = ball.getR();
        float oL = (bCx + bR) - x;
        float oR = (x + w) - (bCx - bR);
        float oT = (bCy + bR) - y;
        float oB = (y + h) - (bCy - bR);

        float min = Math.min(Math.min(oL, oR), Math.min(oT, oB));
        float reflect = 0.60f;

        // בכל פגיעה בלבנה נפעיל את המעיכה
        if (Math.abs(ball.getDy()) > 5 || Math.abs(ball.getDx()) > 5) {
            ball.setStretchY(0.8f);
        }

        if (min == oT) { ball.setCy(y - bR); ball.setDy(-ball.getDy() * reflect); }
        else if (min == oB) { ball.setCy(y + h + bR); ball.setDy(-ball.getDy() * reflect); }
        else if (min == oL) { ball.setCx(x - bR); ball.setDx(-ball.getDx() * reflect); }
        else if (min == oR) { ball.setCx(x + w + bR); ball.setDx(-ball.getDx() * reflect); }
    }

    // Basic Getters
    public float getX() { return x; }
    public float getY() { return y; }
    public float getW() { return w; }
    public float getH() { return h; }
}