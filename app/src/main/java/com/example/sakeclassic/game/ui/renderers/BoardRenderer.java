package com.example.sakeclassic.game.ui.renderers;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;

import com.example.sakeclassic.game.model.data.PreferenceManager;
import com.example.sakeclassic.game.model.state.GameState;

public class BoardRenderer {

    private int cellWidth = 0;
    private int cellHeight = 0;

    private final Paint paint1 = new Paint();
    private final Paint paint2 = new Paint();
    private final Paint linePaint = new Paint();
    private final Paint borderPaint = new Paint();

    private PreferenceManager prefManager;

    public BoardRenderer(Context context) {
        prefManager = new PreferenceManager(context);
        loadColors();

        // Paint para líneas entre celdas (blanco semi-transparente)
        linePaint.setColor(0xFFFFFFFF); // Blanco 50% transparente
        linePaint.setStrokeWidth(3);
        linePaint.setStyle(Paint.Style.STROKE);

        // Paint para borde del tablero (blanco más grueso)
        borderPaint.setColor(0xFFFFFFFF); // Blanco sólido
        borderPaint.setStrokeWidth(10);
        borderPaint.setStyle(Paint.Style.STROKE);
    }

    private void loadColors() {
        paint1.setColor(prefManager.getBoardColor1());
        paint2.setColor(prefManager.getBoardColor2());
    }

    public void refreshColors() {
        loadColors();
    }

    public void setCellSize(int w, int h) {
        this.cellWidth = w;
        this.cellHeight = h;
    }

    public void draw(Canvas canvas) {
        int cols = GameState.BOARD_COLS;
        int rows = GameState.BOARD_ROWS;

        // Dibujar celdas
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                Paint p = ((x + y) % 2 == 0) ? paint1 : paint2;

                float left = x * cellWidth;
                float top = y * cellHeight;
                float right = (x + 1) * cellWidth;
                float bottom = (y + 1) * cellHeight;

                canvas.drawRect(left, top, right, bottom, p);
            }
        }

        // Dibujar líneas blancas entre celdas
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                float left = x * cellWidth;
                float top = y * cellHeight;
                float right = (x + 1) * cellWidth;
                float bottom = (y + 1) * cellHeight;

                canvas.drawRect(left, top, right, bottom, linePaint);
            }
        }

        // Dibujar borde grueso alrededor del tablero
        canvas.drawRect(
                0, 0,
                cols * cellWidth, rows * cellHeight,
                borderPaint
        );
    }
}