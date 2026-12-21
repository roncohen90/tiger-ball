package com.roncohen.tigerball;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import java.util.ArrayList;

/**
 * Manages all bricks and goals for the current level.
 * Refactored to include original level layouts with new collision logic.
 */
public class BricksCollection {
    private ArrayList<Brick> bricks;
    private int screenWidth, screenHeight;
    private Bitmap b1, b2, b3;
    private Barrel barrel;

    public BricksCollection(int w, int h, int level, Bitmap bmp1, Bitmap bmp2, Bitmap bmp3) {
        this.bricks = new ArrayList<>();
        this.screenWidth = w;
        this.screenHeight = h;
        this.b1 = bmp1;
        this.b2 = bmp2;
        this.b3 = bmp3;

        loadLevel(level);
    }

    private void loadLevel(int level) {
        switch (level) {
            case 1: initLevel1(); break;
            case 2: initLevel2(); break;
            case 3: initLevel3(); break;
            case 4: initLevel4(); break;
        }
    }

    /**
     * Creates invisible physical walls around the barrel to ensure
     * the ball bounces off the edges correctly.
     */
    private void addBarrelWalls(float bx, float by, float bw, float bh) {
        float wallWidth = 15 * Constants.SCALE_X;
        float topOffset = 20 * Constants.SCALE_Y;

        // קירות צדדיים
        bricks.add(new Brick(bx, by + topOffset, wallWidth, bh - topOffset, b1, b2, 3));
        bricks.add(new Brick(bx + bw - wallWidth, by + topOffset, wallWidth, bh - topOffset, b1, b2, 3));

        // רצפה שקופה - נשים אותה ממש נמוך (90% מגובה החבית)
        bricks.add(new Brick(bx, by + (bh * 0.9f), bw, wallWidth, b1, b2, 3));
    }
    private void initLevel1() {
        int w = (int) Constants.scaleX(150);
        int h = (int) Constants.scaleY(150);
        float currentX = screenWidth / 2f - w / 2f;
        float currentY = screenHeight / 2f - h;

        for (int i = 1; i <= 2; i++) {
            bricks.add(new Brick(currentX, currentY, w, h, b1, b2, 2));
            currentX += w * 2 * Constants.SCALE_X - w / 9f;
            currentY += 0.5F * h;
        }

        // Green vertical bricks
        int w2 = (int) Constants.scaleX(80);
        int h2 = (int) Constants.scaleY(80);
        float gx = screenWidth / 2f + w + w2;
        float gy = screenHeight / 2f - (65 * Constants.SCALE_Y);

        for (int i = 1; i <= 3; i++) {
            bricks.add(new Brick(gx, gy, w2, h2, b1, b2, 1));
            gy += h2 * 1.2F * Constants.SCALE_Y;
        }

        float bw = Constants.scaleX(350);
        float bh = Constants.scaleY(400);
        float bx = screenWidth - bw + (15 * Constants.SCALE_X);
        float by = screenHeight - bh - (50 * Constants.SCALE_Y);

        barrel = new Barrel(bx, by, bw, bh, b3);
        addBarrelWalls(bx, by, bw, bh);
    }

    private void initLevel2() {
        int w1 = (int) Constants.scaleX(150);
        int h1 = (int) Constants.scaleY(150);
        float startX = screenWidth / 4f;
        float startY = screenHeight * 0.65f;

        for (int i = 0; i < 2; i++) {
            bricks.add(new Brick(startX, startY, w1, h1, b1, b2, 2));
            startX += w1 + (40 * Constants.SCALE_X);
        }

        float bw = Constants.scaleX(300);
        float bh = Constants.scaleY(400);
        float bx = screenWidth * 0.6f;
        float by = screenHeight * 0.45f;

        barrel = new Barrel(bx, by, bw, bh, b3);
        addBarrelWalls(bx, by, bw, bh);
    }

    private void initLevel3() {
        int w1 = (int) Constants.scaleX(150);
        int h1 = (int) Constants.scaleY(150);
        float startX = screenWidth / 2f - (100 * Constants.SCALE_X);
        float startY = screenHeight - (1.2f * h1);

        for (int i = 1; i <= 2; i++) {
            bricks.add(new Brick(startX, startY, w1, h1, b1, b2, 2));
            startY -= (h1 * 3.8f);
        }

        float bw = Constants.scaleX(300);
        float bh = Constants.scaleY(400);
        float bx = screenWidth - bw - (20 * Constants.SCALE_X);
        float by = screenHeight - bh - (110 * Constants.SCALE_Y);

        barrel = new Barrel(bx, by, bw, bh, b3);
        addBarrelWalls(bx, by, bw, bh);
    }

    private void initLevel4() {
        int w1 = (int) Constants.scaleX(150);
        int h1 = (int) Constants.scaleY(150);

        for (int i = 1; i <= 3; i++) {
            float xPos = screenWidth / 2f - (100 * Constants.SCALE_X);
            float yPos = screenHeight / 4.5F - (50 * Constants.SCALE_Y);
            bricks.add(new Brick(xPos, yPos, w1, h1, b1, b2, 2));
        }

        float bw = Constants.scaleX(300);
        float bh = Constants.scaleY(400);
        float bx = screenWidth - bw + (15 * Constants.SCALE_X);
        float by = screenHeight - bh - (50 * Constants.SCALE_Y);

        barrel = new Barrel(bx, by, bw, bh, b3);
        addBarrelWalls(bx, by, bw, bh);

        int w2 = (int) Constants.scaleX(80);
        int h2 = (int) Constants.scaleY(80);
        float gx = screenWidth - bw - w2;
        float gy = screenHeight / 2f - (50 * Constants.SCALE_Y);

        for (int i = 1; i <= 5; i++) {
            bricks.add(new Brick(gx, gy, w2, h2, b1, b2, 1));
            gy += h2 * 1.8F * Constants.SCALE_Y;
        }
    }

    public void draw(Canvas canvas) {
        for (Brick b : bricks) b.draw(canvas);
        if (barrel != null) barrel.draw(canvas);
    }

    public boolean checkCollisions(Ball ball) {
        for (Brick b : bricks) {
            if (b.iscrash(ball)) return true;
        }
        return false;
    }

    public boolean checkGoal(Ball ball) {
        return ball.checkBarrelEntry(barrel);
    }
    /**
     * Returns the Y coordinate of the barrel top.
     */
    public float getBarrelY() {
        if (barrel != null) {
            return barrel.getY();
        }
        return 0;
    }

    /**
     * Returns the X coordinate of the barrel.
     */
    public float getBarrelX() {
        if (barrel != null) {
            return barrel.getX();
        }
        return 0;
    }
}