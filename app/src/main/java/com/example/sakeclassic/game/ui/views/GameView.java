package com.example.sakeclassic.game.ui.views;

import android.content.Context;
import android.graphics.Canvas;
import android.util.AttributeSet;
import android.view.View;

import com.example.sakeclassic.game.model.state.GameState;
import com.example.sakeclassic.game.ui.renderers.BoardRenderer;
import com.example.sakeclassic.game.ui.renderers.HudRenderer;
import com.example.sakeclassic.game.ui.renderers.ItemsRenderer;
import com.example.sakeclassic.game.ui.renderers.SnakeRenderer;

public class GameView extends View {

    private BoardRenderer boardRenderer;
    private SnakeRenderer snakeRenderer;
    private ItemsRenderer itemsRenderer;
    private HudRenderer hudRenderer;

    private GameState state;

    private int cellWidth = 0;
    private int cellHeight = 0;

    private static final int HUD_HEIGHT = 150;

    public GameView(Context context, AttributeSet attrs) {
        super(context, attrs);

        boardRenderer = new BoardRenderer(context);
        snakeRenderer = new SnakeRenderer(getContext());
        itemsRenderer = new ItemsRenderer(context);
        hudRenderer = new HudRenderer(context);
    }

    public void refreshSettings() {
        boardRenderer.refreshColors();
        snakeRenderer.refreshHead();
        snakeRenderer.refreshColor();
        invalidate();
    }

    public void update(GameState state) {
        this.state = state;
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);

        int cols = GameState.BOARD_COLS;
        int rows = GameState.BOARD_ROWS;

        int boardHeight = h - HUD_HEIGHT;

        cellWidth = w / cols;
        cellHeight = boardHeight / rows;

        boardRenderer.setCellSize(cellWidth, cellHeight);
        snakeRenderer.setCellSize(cellWidth, cellHeight);
        itemsRenderer.setCellSize(cellWidth, cellHeight);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (state == null) return;

        // Dibujar HUD primero
        hudRenderer.draw(canvas, state, getWidth(), HUD_HEIGHT);

        // Guardar estado del canvas
        canvas.save();

        // Mover el canvas hacia abajo para el tablero
        canvas.translate(0, HUD_HEIGHT);

        // Dibujar tablero
        boardRenderer.draw(canvas);

        // Dibujar items
        itemsRenderer.draw(canvas, state);

        // Dibujar serpiente
        snakeRenderer.draw(canvas, state);

        // Restaurar estado del canvas
        canvas.restore();
    }
}