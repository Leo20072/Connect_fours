package com.example.connect_fours;

import android.graphics.Canvas;

public class Disc extends GameEntity {

    private float targetY; // היעד הסופי של הנפילה

    public Disc(float x, float y, float radius, int color) {
        super(x, y, radius, color);
    }

    @Override
    public void draw(Canvas canvas) {
        canvas.drawCircle(x, y, radius, paint);
    }

    public void setTargetY(float targetY) {
        this.targetY = targetY;
    }

    public float getTargetY() {
        return targetY;
    }
}