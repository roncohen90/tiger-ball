package com.roncohen.tigerball;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PointF;
import android.graphics.RectF;

/**
 * Represents the player-controlled ball with physics and collision detection.
 */
public class Ball {
    private float cx, cy;           // Center coordinates
    private float radius;           // Ball radius
    private float dx, dy;           // Velocity vectors
    private float ddy;              // Gravity constant
    private Bitmap bitmap;
    private boolean inMove, isfail; // Movement and game state flags
    private int screenWidth, screenHeight;
    private int monefail;// Lives counter
    private float stretchY = 1.0f; // מקדם מתיחה

    public Ball(float cy, float cx, float radius, Bitmap bitmap, int screenWidth, int screenHeight) {
        this.screenHeight = screenHeight;
        this.screenWidth = screenWidth;
        this.cx = cx;
        this.cy = cy;
        this.radius = radius;
        this.bitmap = Bitmap.createScaledBitmap(bitmap, (int)(2 * radius), (int)(2 * radius), true);
        this.inMove = false;
        this.isfail = false;
        this.monefail = 3;
    }

    /**
     * Launches the ball with a specified velocity.
     */
    public void moveOn(float dx, float dy) {
        this.dx = dx;
        this.dy = dy;
        this.ddy = Constants.scaleY(0.80f); // Gravity scaled to screen
        this.inMove = true;
    }

    public void moveOff() { this.inMove = false; }
    public boolean isInMove() { return inMove; }

    public void draw(Canvas canvas) {
        // החזרת הכדור לצורתו המקורית בהדרגה (Interpolation)
        if (stretchY < 1.0f) {
            stretchY += 0.05f; // מהירות החזרה לצורה המקורית
        } else if (stretchY > 1.0f) {
            stretchY = 1.0f;
        }

        // חישוב הרדיוס המעוות - אנחנו שומרים על שטח הפנים של הכדור
        // כשהוא נהיה נמוך יותר (Y קטן), הוא חייב להיות רחב יותר (X גדל)
        float drawRadiusY = radius * stretchY;
        float drawRadiusX = radius * (2.0f - stretchY);

        RectF destRect = new RectF(cx - drawRadiusX, cy - drawRadiusY, cx + drawRadiusX, cy + drawRadiusY);
        canvas.drawBitmap(bitmap, null, destRect, new Paint());
    }

    /**
     * Physics update loop. Handles gravity, friction, and screen boundaries.
     */
    public void move(long dt) {
        if (isfail) return;

        float dtSeconds = (float) dt / 1000f;
        final float SPEED_MULT = 15f; // Simulation speed multiplier

        // Update positions
        cx += dx * dtSeconds * SPEED_MULT;
        cy += dy * dtSeconds * SPEED_MULT;

        // Apply friction and gravity
        dx *= 0.99f;
        dy += ddy * dtSeconds * SPEED_MULT;

        // Screen boundary collisions
        handleWallCollisions();
        handleFloorCollisions();

        // Horizontal stop threshold
        if (Math.abs(dx) < 0.2f) dx = 0;
    }

    private void handleWallCollisions() {
        if (cx <= radius) {
            cx = radius; dx = -dx * 0.5f;
            setStretchY(0.85f); // מעיכה קלה בפגיעה בקיר
        }
        if (cx >= screenWidth - radius) {
            cx = screenWidth - radius; dx = -dx * 0.5f;
            setStretchY(0.85f); // מעיכה קלה בפגיעה בקיר
        }
        if (cy <= radius) {
            cy = radius; dy = -dy;
            setStretchY(0.85f); // מעיכה קלה בפגיעה בתקרה
        }
    }

    private void handleFloorCollisions() {
        float floorLevel = screenHeight - Constants.scaleY(100f);
        if (cy >= floorLevel - radius) {
            // אם הפגיעה חזקה, נפעיל מעיכה משמעותית
            if (Math.abs(dy) > 10) {
                setStretchY(0.7f); // פחיסה ל-70% גובה
            }

            cy = floorLevel - radius;
            dy = -dy * 0.5f;

            if (Math.abs(dy) < 45 && Math.abs(dx) < 2) {
                resetToStart();
            }
        }
    }

    /**
     * Resets ball to the starting position and decrements lives.
     */
    public void resetToStart() {
        dy = 0;
        dx = 0;
        moveOff();
        monefail--;

        if (monefail <= 0) {
            monefail = 0; // מניעת מספרים שליליים
            isfail = true; // סימון שהמשחק נגמר
        } else {
            // מיקום התחלה חדש וגבוה (80% מהמסך)
            this.cx = Constants.scaleX(100f);
            this.cy = screenHeight * 0.8f;
        }
    }

    /**
     * Checks if the ball entered the barrel cleanly from the top.
     */
    public boolean checkBarrelEntry(Barrel barrel) {
        if (barrel == null) return false;

        float barrelCenterX = barrel.getX() + (barrel.getW() / 2);
        float barrelTopY = barrel.getY();

        // 1. הקשחת הבדיקה: רק אם מרכז הכדור ממש מעל הפתח (30% מרוחב החבית במקום 45%)
        float distanceX = Math.abs(this.cx - barrelCenterX);
        float entryThreshold = barrel.getW() * 0.30f;

        if (distanceX < entryThreshold) {
            // 2. הכדור חייב להיות בקו הפתח או מעט מתחתיו
            if (this.cy >= barrelTopY - this.radius && this.cy <= barrelTopY + 20) {

                // --- אפקט שאיבה נעים לעין ---
                // במקום לקפוץ למרכז, אנחנו נותנים לו מהירות קטנה פנימה
                this.dx = (barrelCenterX - this.cx) * 0.1f; // משיכה עדינה למרכז
                this.dy = 5; // נפילה איטית פנימה

                // אנחנו לא עושים moveOff() כאן כדי שנראה אותו נופל פנימה
                return true;
            }
        }
        if (distanceX < entryThreshold) {
            if (this.cy >= barrelTopY - this.radius && this.cy <= barrelTopY + 50) {
                // "שאיבה" חזקה יותר למטה ולמרכז
                this.dx = (barrelCenterX - this.cx) * 0.2f;
                this.dy = 15f; // מהירות נפילה ברורה יותר פנימה
                return true;
            }
        }
        return false;
    }
    /**
     * Calculates a point along the trajectory path based on gravity and velocity.
     * This is used only for visual prediction (the dotted line).
     *
     */
    public PointF getTrajectoryPoint(float startX, float startY, float launchDx, float launchDy, int step) {
        // t represents time increments for the dots (0.1s per dot)
        float t = step * 0.1f;
        float SPEED_MULT = 15f;
        float gravity = Constants.scaleY(0.80f);

        // Standard kinematic formula: s = v0*t + 0.5*a*t^2
        float x = startX + (launchDx * t * SPEED_MULT);
        float y = startY + (launchDy * t * SPEED_MULT) + (0.5f * gravity * t * t * SPEED_MULT);

        return new PointF(x, y);
    }

    // Getters and Setters
    public float getCx() { return cx; }
    public void setCx(float cx) { this.cx = cx; }
    public float getCy() { return cy; }
    public void setCy(float cy) { this.cy = cy; }
    public float getR() { return radius; }
    public float getDx() { return dx; }
    public void setDx(float dx) { this.dx = dx; }
    public float getDy() { return dy; }
    public void setDy(float dy) { this.dy = dy; }
    public int getMonefail() { return monefail; }
    public void setMonefail(int monefail) { this.monefail = monefail; }
    public boolean isfail() { return isfail; }
    public void setIsfail(boolean isfail) { this.isfail = isfail; }
    public void setStretchY(float value) {
        this.stretchY = value;
    }
}