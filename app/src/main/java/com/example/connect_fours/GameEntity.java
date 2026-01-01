package com.example.connect_fours;

import android.graphics.Canvas;
import android.graphics.Paint;

public abstract class GameEntity {
    protected float x, y;
    protected float radius;
    protected Paint paint;

    public GameEntity(float x, float y, float radius, int color) {
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.paint = new Paint();
        this.paint.setColor(color);
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setAntiAlias(true);
    }

    public abstract void draw(Canvas canvas);

    // הוספנו גטרים וסטרטרים נחוצים לאנימציה
    public float getY() { return y; }
    public void setY(float y) { this.y = y; }
}
