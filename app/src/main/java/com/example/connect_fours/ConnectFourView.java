package com.example.connect_fours;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Handler;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;

public class ConnectFourView extends View {

    private static final int ROWS = 6;
    private static final int COLS = 7;
    private int[][] boardLogic = new int[ROWS][COLS];
    private Disc[][] staticDiscs = new Disc[ROWS][COLS];

    private float cellSize;
    private float margin = 20;

    // --- משתנים חדשים למירכוז ---
    private float boardWidth, boardHeight;
    private float translateX, translateY; // כמה להזיז את הלוח כדי שיהיה באמצע

    private Paint boardPaint;
    private boolean isPlayerOneTurn = true;
    private boolean isGameOver = false;

    // משתנים לאנימציה (ללא שינוי)
    private boolean isAnimating = false;
    private Disc fallingDisc = null;
    private int fallingCol, fallingRow;
    private float fallSpeed = 0;
    private float gravity = 2.5f;
    private Handler handler = new Handler();

    public ConnectFourView(Context context) {
        super(context);
        init();
    }

    private void init() {
        boardPaint = new Paint();
        boardPaint.setColor(Color.BLUE);
        boardPaint.setStyle(Paint.Style.FILL);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);

        // 1. חישוב גודל התא כך שהלוח ייכנס במסך (משאירים קצת שוליים בטוחים)
        cellSize = Math.min(w / COLS, h / ROWS);

        // 2. חישוב הגודל הכולל של הלוח
        boardWidth = COLS * cellSize;
        boardHeight = ROWS * cellSize;

        // 3. חישוב הרווחים (השארית חלקי 2 כדי שיהיה שווה משני הצדדים)
        translateX = (w - boardWidth) / 2;
        translateY = (h - boardHeight) / 2;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // שמירת המצב המקורי של הקנבס
        canvas.save();

        // --- הזזת "דף הציור" לאמצע המסך ---
        canvas.translate(translateX, translateY);

        // מכאן והלאה, הכל מצויר כאילו (0,0) זו הפינה השמאלית העליונה של הלוח, לא של המסך!

        // ציור רקע הלוח
        canvas.drawRect(0, 0, boardWidth, boardHeight, boardPaint);

        // ציור הדיסקיות הקבועות
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (staticDiscs[r][c] != null) {
                    staticDiscs[r][c].draw(canvas);
                } else {
                    float cx = c * cellSize + cellSize / 2;
                    float cy = r * cellSize + cellSize / 2;
                    float radius = (cellSize / 2) - margin;
                    Paint emptyPaint = new Paint();
                    emptyPaint.setColor(Color.WHITE);
                    canvas.drawCircle(cx, cy, radius, emptyPaint);
                }
            }
        }

        // ציור הדיסקית הנופלת
        if (fallingDisc != null) {
            fallingDisc.draw(canvas);
        }

        // החזרת הקנבס למצב המקורי (חשוב מאוד!)
        canvas.restore();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (isGameOver || isAnimating) return true;

        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            // --- תיקון הקואורדינטות לפי ההזזה ---
            // אנחנו מחסרים את ה-translate כדי לקבל את המיקום היחסי בתוך הלוח
            float touchX = event.getX() - translateX;
            float touchY = event.getY() - translateY;

            // בדיקה אם הלחיצה הייתה בכלל בתוך גבולות הלוח
            if (touchX >= 0 && touchX <= boardWidth && touchY >= 0 && touchY <= boardHeight) {
                int col = (int) (touchX / cellSize);
                if (col >= 0 && col < COLS) {
                    prepareDrop(col);
                }
            }
            return true;
        }
        return super.onTouchEvent(event);
    }

    // --- שאר הפונקציות נשארות ללא שינוי (prepareDrop, startFallAnimation וכו') ---

    private void prepareDrop(int col) {
        for (int row = ROWS - 1; row >= 0; row--) {
            if (boardLogic[row][col] == 0) {
                startFallAnimation(row, col);
                return;
            }
        }
    }

    private void startFallAnimation(int targetRow, int col) {
        isAnimating = true;
        fallingRow = targetRow;
        fallingCol = col;

        float startX = col * cellSize + cellSize / 2;
        float startY = -cellSize;
        float targetY = targetRow * cellSize + cellSize / 2;
        float radius = (cellSize / 2) - margin;
        int color = isPlayerOneTurn ? Color.RED : Color.YELLOW;

        fallingDisc = new Disc(startX, startY, radius, color);
        fallingDisc.setTargetY(targetY);

        fallSpeed = 0;
        handler.post(animationRunnable);
    }

    private Runnable animationRunnable = new Runnable() {
        @Override
        public void run() {
            if (fallingDisc == null) return;
            fallSpeed += gravity;
            float currentY = fallingDisc.getY();
            float newY = currentY + fallSpeed;

            if (newY >= fallingDisc.getTargetY()) {
                newY = fallingDisc.getTargetY();
                fallingDisc.setY(newY);
                finishFall();
            } else {
                fallingDisc.setY(newY);
                invalidate();
                handler.postDelayed(this, 16);
            }
        }
    };

    private void finishFall() {
        staticDiscs[fallingRow][fallingCol] = fallingDisc;
        int player = isPlayerOneTurn ? 1 : 2;
        boardLogic[fallingRow][fallingCol] = player;

        fallingDisc = null;
        isAnimating = false;
        invalidate();

        if (checkWin(fallingRow, fallingCol, player)) {
            isGameOver = true;
            Toast.makeText(getContext(), "המנצח הוא שחקן " + player + "!", Toast.LENGTH_LONG).show();
        } else {
            isPlayerOneTurn = !isPlayerOneTurn;
        }
    }

    private boolean checkWin(int r, int c, int player) {
        return checkDirection(r, c, 1, 0, player) ||
                checkDirection(r, c, 0, 1, player) ||
                checkDirection(r, c, 1, 1, player) ||
                checkDirection(r, c, 1, -1, player);
    }

    private boolean checkDirection(int r, int c, int dr, int dc, int player) {
        int count = 0;
        for (int i = -3; i <= 3; i++) {
            int nr = r + i * dr;
            int nc = c + i * dc;
            if (nr >= 0 && nr < ROWS && nc >= 0 && nc < COLS && boardLogic[nr][nc] == player) {
                count++;
                if (count == 4) return true;
            } else {
                count = 0;
            }
        }
        return false;
    }
}