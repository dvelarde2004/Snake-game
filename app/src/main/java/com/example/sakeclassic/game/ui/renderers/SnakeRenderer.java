package com.example.sakeclassic.game.ui.renderers;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;

import com.example.sakeclassic.R;
import com.example.sakeclassic.game.model.data.PreferenceManager;
import com.example.sakeclassic.game.model.engine.Point;
import com.example.sakeclassic.game.model.state.GameState;

public class SnakeRenderer {

    private int cellWidth = 0;
    private int cellHeight = 0;

    private Bitmap headBitmap;
    private Bitmap defaultHeadBitmap;

    private final Paint bodyPaint = new Paint();
    private PreferenceManager prefManager;
    private int currentColor;

    public SnakeRenderer(Context context) {
        prefManager = new PreferenceManager(context);

        defaultHeadBitmap = BitmapFactory.decodeResource(context.getResources(), R.drawable.snake_head);
        loadCustomHead();
        loadColor();

        bodyPaint.setAntiAlias(true);
        bodyPaint.setStyle(Paint.Style.FILL);
    }

    private void loadColor() {
        currentColor = prefManager.getSnakeColor();
        bodyPaint.setColor(currentColor);
    }

    private void loadCustomHead() {
        if (prefManager.hasCustomHead()) {
            headBitmap = prefManager.getCustomHead();
        } else {
            headBitmap = defaultHeadBitmap;
        }
    }

    public void refreshHead() {
        loadCustomHead();
        if (cellWidth > 0 && cellHeight > 0) {
            headBitmap = Bitmap.createScaledBitmap(headBitmap, cellWidth, cellHeight, false);
        }
    }

    public void refreshColor() {
        loadColor();
    }

    public void setCellSize(int w, int h) {
        this.cellWidth = w;
        this.cellHeight = h;
        headBitmap = Bitmap.createScaledBitmap(headBitmap, w, h, false);
    }

    public void draw(Canvas canvas, GameState state) {
        if (state.snakeBody == null || state.snakeBody.isEmpty()) return;

        drawBody(canvas, state);
        drawHead(canvas, state);
    }

    private void drawHead(Canvas canvas, GameState state) {
        Point head = state.snakeBody.get(0);

        float x = head.x * cellWidth;
        float y = head.y * cellHeight;

        Matrix matrix = new Matrix();
        matrix.postTranslate(x, y);

        float cx = x + cellWidth / 2f;
        float cy = y + cellHeight / 2f;

        switch (state.direction) {
            case UP:
                matrix.postRotate(-90, cx, cy);
                break;
            case DOWN:
                matrix.postRotate(90, cx, cy);
                break;
            case LEFT:
                matrix.postRotate(180, cx, cy);
                break;
            case RIGHT:
                break;
        }

        canvas.drawBitmap(headBitmap, matrix, null);
    }

    private void drawBody(Canvas canvas, GameState state) {
        for (int i = 1; i < state.snakeBody.size(); i++) {
            Point p = state.snakeBody.get(i);

            float x = p.x * cellWidth;
            float y = p.y * cellHeight;

            if (state.visualPositions != null && i * 2 + 1 < state.visualPositions.length) {
                x = state.visualPositions[i * 2] * cellWidth;
                y = state.visualPositions[i * 2 + 1] * cellHeight;
            }

            float overlap = 2;
            RectF rect = new RectF(
                    x - overlap,
                    y - overlap,
                    x + cellWidth + overlap,
                    y + cellHeight + overlap
            );

            float radius = Math.min(cellWidth, cellHeight) * 0.1f;
            canvas.drawRoundRect(rect, radius, radius, bodyPaint);
        }

        if (state.snakeBody.size() > 2) {
            for (int i = 1; i < state.snakeBody.size() - 1; i++) {
                Point current = state.snakeBody.get(i);
                Point next = state.snakeBody.get(i + 1);
                Point prev = state.snakeBody.get(i - 1);

                if ((current.x != prev.x && current.y != next.y) ||
                        (current.y != prev.y && current.x != next.x)) {

                    float centerX = current.x * cellWidth + cellWidth / 2f;
                    float centerY = current.y * cellHeight + cellHeight / 2f;

                    if (state.visualPositions != null && i * 2 + 1 < state.visualPositions.length) {
                        centerX = state.visualPositions[i * 2] * cellWidth + cellWidth / 2f;
                        centerY = state.visualPositions[i * 2 + 1] * cellHeight + cellHeight / 2f;
                    }

                    float circleRadius = Math.min(cellWidth, cellHeight) * 0.35f;
                    canvas.drawCircle(centerX, centerY, circleRadius, bodyPaint);
                }
            }
        }
    }
}