package com.roncohen.tigerball;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.*;
import android.view.*;

public class CustomView extends SurfaceView implements Runnable {
    private Context context;
    private volatile boolean playing, gameoverdo, hedo;
    private Thread gameThread;
    private long deltaTime, lastTime;
    private final long FRAME_TIME = 1000 / 60;

    private Paint paint = new Paint();
    private SurfaceHolder holder;
    private int screenWidth, screenHeight, numLevel = 1, moneHelp = 3;
    private Ball ball;
    private BricksCollection bricksCollection;
    private Bitmap background, bmpBall, bmpB1, bmpB2, bmpBarrel;

    // משתנים לגרירה וזריקה
    private boolean isDragging = false;
    private float startX, startY, currentX, currentY;

    private float[] cloudsX = {-200f, -500f, -800f}; // מיקומים התחלתיים שונים

    public CustomView(Context context, int w, int h) {
        super(context);
        this.context = context;
        this.screenWidth = w; this.screenHeight = h;
        this.holder = getHolder();

        initResources(w, h);
        resetBall();
        startGame();
    }

    private void initResources(int w, int h) {
        Constants.SCALE_X = (float) w / Constants.REF_WIDTH;
        Constants.SCALE_Y = (float) h / Constants.REF_HEIGHT;

        background = Bitmap.createScaledBitmap(BitmapFactory.decodeResource(getResources(), R.drawable.background), w, h, true);
        bmpBall = BitmapFactory.decodeResource(getResources(), R.drawable.ball);
        bmpB1 = BitmapFactory.decodeResource(getResources(), R.drawable.brick1);
        bmpB2 = BitmapFactory.decodeResource(getResources(), R.drawable.brick2);
        bmpBarrel = BitmapFactory.decodeResource(getResources(), R.drawable.barrel);
    }

    private void resetBall() {
        float initialX = Constants.scaleX(100f);
        float initialY = screenHeight * 0.8f;

        if (ball == null) {
            // פעם ראשונה שהמשחק עולה - יוצרים כדור חדש
            ball = new Ball(initialY, initialX, screenWidth / 30f, bmpBall, screenWidth, screenHeight);
        } else {
            // הכדור כבר קיים (מעבר שלב) - רק מאפסים מיקום ותנועה בלי לגעת בחיים
            ball.setCx(initialX);
            ball.setCy(initialY);
            ball.setDx(0);
            ball.setDy(0);
            ball.moveOff();
        }
    }

    private void startGame() {
        bricksCollection = new BricksCollection(screenWidth, screenHeight, numLevel, bmpB1, bmpB2, bmpBarrel);
    }

    @Override
    public void run() {
        lastTime = System.currentTimeMillis();
        while (playing) {
            long now = System.currentTimeMillis();
            if (now - lastTime >= FRAME_TIME) {
                deltaTime = now - lastTime;
                update();
                render();
                lastTime = now;
            }
        }
    }

    private void update() {
        if (ball.isInMove()) {
            ball.move(deltaTime);
        }

        // 1. קודם בודקים אם הכדור בתהליך כניסה לחבית
        if (ball.isInMove() && bricksCollection.checkGoal(ball)) {

            // ברגע שהוא מזוהה כנכנס, אנחנו "מכבים" את הפיזיקה של ההתנגשות
            // ורק בודקים אם הוא הגיע לעומק הרצוי כדי להקפיץ את הדיאלוג
            if (ball.getCy() > bricksCollection.getBarrelY() + 35) {
                if (!hedo) {
                    ball.moveOff();
                    handleWin();
                }
            }
            // חשוב: ברגע שהוא מזוהה כקולע, אנחנו יוצאים מהפונקציה ולא בודקים התנגשות בלבנים!
            return;
        }

        // 2. רק אם הוא לא בתהליך כניסה, בודקים התנגשויות רגילות
        bricksCollection.checkCollisions(ball);
    }

    private void render() {
        if (!holder.getSurface().isValid()) return;
        Canvas canvas = holder.lockCanvas();

        // 1. ציור הרקע הקבוע
        canvas.drawBitmap(background, 0, 0, paint);

        // 2. בונוס: ציור עננים דינמיים (מופיעים מאחורי הלבנים והכדור)
        drawClouds(canvas);

        // 3. ציור הלבנים והחבית
        bricksCollection.draw(canvas);

        // 4. ציור מסלול מנוקד בזמן גרירה
        if (isDragging && !ball.isInMove()) {
            drawTrajectory(canvas);
        }

        // 5. ציור הכדור (כולל אפקט המעיכה)
        ball.draw(canvas);

        // 6. ציור ממשק המשתמש (חיים, שלב, פצצות)
        drawUI(canvas);

        holder.unlockCanvasAndPost(canvas);
    }

    /**
     * מצייר עננים שזזים מצד לצד ונותן תחושת חיים לרקע
     */
    private void drawClouds(Canvas canvas) {
        int oldAlpha = paint.getAlpha();
        int oldColor = paint.getColor();
        paint.setColor(Color.WHITE);

        // לולאה שמציירת 3 עננים
        for (int i = 0; i < cloudsX.length; i++) {
            // מהירות שונה לכל ענן (בין 1.5 ל-3.0) - הרבה יותר מהיר מקודם!
            float speed = 1.5f + (i * 0.7f);
            cloudsX[i] += speed;

            // אם ענן יצא מהמסך, הוא חוזר משמאל במיקום רנדומלי קצת
            if (cloudsX[i] > screenWidth + 200) {
                cloudsX[i] = -300f;
            }

            // גובה שונה לכל ענן כדי שלא יתנגשו
            float cloudY = Constants.scaleY(100f + (i * 80f));

            // שקיפות משתנה (עננים רחוקים יותר שקופים יותר)
            paint.setAlpha(80 + (i * 30));

            // ציור הענן
            canvas.drawCircle(cloudsX[i], cloudY, Constants.scaleX(40f), paint);
            canvas.drawCircle(cloudsX[i] + Constants.scaleX(35f), cloudY + Constants.scaleY(10f), Constants.scaleX(30f), paint);
            canvas.drawCircle(cloudsX[i] - Constants.scaleX(35f), cloudY + Constants.scaleY(10f), Constants.scaleX(30f), paint);
        }

        paint.setAlpha(oldAlpha);
        paint.setColor(oldColor);
    }

    private void drawTrajectory(Canvas canvas) {
        Paint tPaint = new Paint();
        tPaint.setColor(Color.WHITE);
        tPaint.setAlpha(150);

        // חישוב וקטור הזריקה (מהירות)
        float launchDx = (startX - currentX) * 0.2f;
        float launchDy = (startY - currentY) * 0.2f;

        for (int i = 1; i <= 10; i++) {
            PointF dot = ball.getTrajectoryPoint(ball.getCx(), ball.getCy(), launchDx, launchDy, i);
            canvas.drawCircle(dot.x, dot.y, Constants.scaleX(6f), tPaint);
        }
    }

    private void drawUI(Canvas canvas) {
        paint.setColor(Color.WHITE);
        paint.setFakeBoldText(true);
        paint.setTextSize(Constants.scaleY(48f)); // גודל פונט מעט מוגדל לקריאות

        // 1. מספר החיים (ליד הלב) - העלינו מ-110 ל-100
        canvas.drawText("" + ball.getMonefail(), Constants.scaleX(225f), Constants.scaleY(100f), paint);

        // 2. מספר הפצצות/עזרים (במרכז) - העלינו מ-110 ל-100
        canvas.drawText("" + moneHelp, Constants.scaleX(355f), Constants.scaleY(100f), paint);

        // 3. מספר השלב בלבד (בצד ימין בתוך העיגול/ריבוע הייעודי)
        // מחקנו את המילה "Level:", השארנו רק את המספר, והעלינו מעט למעלה
        paint.setColor(Color.BLACK);
        // המיקום X שונה ל-200 כדי למרכז את המספר בתוך התווית שלו
        canvas.drawText("" + numLevel, screenWidth - Constants.scaleX(160f), Constants.scaleY(100f), paint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float ex = event.getX();
        float ey = event.getY();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:

                if (ball.isInMove()) {
                    ball.resetToStart(); // הפסילה יורדת כאן

                    // ⬅️ הוספה: בדיקה מיידית אם נגמרו החיים בעקבות הלחיצה
                    if (ball.getMonefail() <= 0 && !gameoverdo) {
                        handleGameOver();
                    }
                    return true;
                } else {
                    float dist = (float) Math.sqrt(Math.pow(ex - ball.getCx(), 2) + Math.pow(ey - ball.getCy(), 2));
                    if (dist <= ball.getR() * 2) {
                        isDragging = true;
                        startX = ex;
                        startY = ey;
                        currentX = ex;
                        currentY = ey;
                    }
                }
                break;

            case MotionEvent.ACTION_MOVE:
                if (isDragging) {
                    currentX = ex;
                    currentY = ey;
                }
                break;

            case MotionEvent.ACTION_UP:
                // 1. לוגיקת שיגור הכדור
                if (isDragging) {
                    isDragging = false;
                    float launchDx = (startX - ex) * 0.2f;
                    float launchDy = (startY - ey) * 0.2f;

                    if (Math.abs(launchDx) > 2 || Math.abs(launchDy) > 2) {
                        ball.moveOn(launchDx, launchDy);
                    }
                }

                // 2. זיהוי לחיצה על כפתור הבית/הגדרות (בצד שמאל למעלה)
                // התיבה נמצאת באזור ה-X שבין 50 ל-180
                if (ex > Constants.scaleX(50f) && ex < Constants.scaleX(180f) && ey < Constants.scaleY(150f)) {
                    moveMenu(); // קריאה למתודה שמעבירה למסך הבית
                }

                // 3. זיהוי לחיצה על הפצצה/עזרה (במרכז למעלה)
                // התיבה נמצאת באזור ה-X שבין 300 ל-420
                if (ex > Constants.scaleX(300f) && ex < Constants.scaleX(420f) && ey < Constants.scaleY(150f)) {
                    help(); // קריאה למתודת העזרה שמעבירה שלב
                }
                break;
        }
        return true;
    }
    private void handleWin() {
        hedo = true;
        ball.moveOff();

        ((Activity) context).runOnUiThread(() -> {
            // אם השלב הנוכחי הוא 4, זה הסוף!
            if (numLevel >= 4) {
                showVictoryDialog(); // הפונקציה שכתבנו עם הכוכבים והגביע
            } else {
                // רק אם אנחנו בשלב 1, 2 או 3 - מציעים לעבור לשלב הבא
                new AlertDialog.Builder(context)
                        .setTitle("Nice Shot!")
                        .setMessage("Next Level?")
                        .setCancelable(false)
                        .setPositiveButton("Yes", (d, i) -> {
                            numLevel++;
                            resetBall();
                            startGame();
                            hedo = false;
                        })
                        .setNegativeButton("Menu", (d, i) -> ((Activity) context).finish())
                        .show();
            }
        });
    }

    private void showVictoryDialog() {
        // חישוב כוכבים לפי כמות הפסילות שנשארו
        String stars = "⭐";
        int livesLeft = ball.getMonefail();

        if (livesLeft >= 3) stars = "⭐⭐⭐";
        else if (livesLeft == 2) stars = "⭐⭐";
        else stars = "⭐";

        new AlertDialog.Builder(context)
                .setTitle("🏆 YOU ARE A CHAMPION! 🏆")
                .setMessage("Final Score: " + stars + "\n\nCongratulations! You've completed all levels.")
                .setCancelable(false)
                .setPositiveButton("Play Again", (d, i) -> {
                    restartGameLogic();
                })
                .setNegativeButton("Exit to Menu", (d, i) -> {
                    // יצירת Intent למעבר למסך הבית
                    Intent intent = new Intent(context, MainActivity.class);

                    // ניקוי המחסנית כדי שלא יהיה אפשר לחזור למשחק עם כפתור ה"חזור"
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

                    context.startActivity(intent);

                    // עכשיו אפשר לסגור את ה-Activity של המשחק בביטחון
                    ((Activity) context).finish();
                })
                .show();
    }
    private void restartGameLogic() {
        numLevel = 1;
        moneHelp = 3;
        hedo = false;
        gameoverdo = false;

        resetBall(); // עכשיו זה רק מזיז את הכדור להתחלה
        ball.setMonefail(3); // איפוס חיים ל-3 ידנית
        ball.setIsfail(false);

        startGame();
    }

    private void handleGameOver() {
        gameoverdo = true;
        ball.setIsfail(true);
        ((Activity) context).runOnUiThread(() -> {
            new AlertDialog.Builder(context)
                    .setTitle("Game Over")
                    .setMessage("No more lives left.")
                    .setPositiveButton("Try Again", (d, i) -> {
                        // איפוס משתני מצב
                        gameoverdo = false;
                        numLevel = 1;
                        moneHelp = 3;

                        // איפוס הכדור הקיים
                        resetBall(); // מחזיר למיקום התחלה
                        ball.setMonefail(3); // מחזיר חיים ל-3
                        ball.setIsfail(false);

                        startGame();
                    })
                    .setNegativeButton("Quit", (d, i) -> ((Activity)context).finish())
                    .setCancelable(false)
                    .show();
        });
    }
    public void help() {
        if (moneHelp > 0 && !hedo) { // בדיקה שיש פצצות ושלא ניצחנו כבר
            moneHelp--;

            // עצירת הכדור כדי שלא ימשיך לזוז ברקע
            ball.moveOff();

            // קריאה ישירה ללוגיקת הניצחון - היא כבר תדע לבדוק אם זה שלב 4 ולהציג גביע
            handleWin();
        }
    }

    public void moveMenu() {
        Intent intent = new Intent(context, MainActivity.class);
        // שמירת השלב הנוכחי לפני היציאה
        android.content.SharedPreferences prefs = context.getSharedPreferences("mydata", Context.MODE_PRIVATE);
        prefs.edit().putInt("numlevel", numLevel).apply();
        context.startActivity(intent);
        ((Activity) context).finish();
    }

    public void pause() { playing = false; }
    public void resume() { playing = true; gameThread = new Thread(this); gameThread.start(); }
}