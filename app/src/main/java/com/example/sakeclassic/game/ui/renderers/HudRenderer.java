package com.example.sakeclassic.game.ui.renderers;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;

import com.example.sakeclassic.R;
import com.example.sakeclassic.game.model.state.GameState;

import java.util.concurrent.TimeUnit;

public class HudRenderer {

    private final Paint textPaint = new Paint();
    private final Paint boosterPaint = new Paint();
    private final Paint recordPaint = new Paint();

    private Bitmap timeIcon;
    private Bitmap strawberryIcon;
    private Bitmap lifeIcon;
    private Bitmap monsterIcon;
    private Bitmap recordIcon;

    private float density;
    private int iconSize;
    private int padding;
    private int extraSpacing; // Espacio extra entre secciones

    public HudRenderer(Context ctx) {
        density = ctx.getResources().getDisplayMetrics().density;
        iconSize = (int)(30 * density);
        padding = (int)(10 * density);
        extraSpacing = (int)(20 * density); // Espacio extra entre secciones

        // Cargar los iconos PNG
        timeIcon = BitmapFactory.decodeResource(ctx.getResources(), R.drawable.time);
        strawberryIcon = BitmapFactory.decodeResource(ctx.getResources(), R.drawable.fresa);
        lifeIcon = BitmapFactory.decodeResource(ctx.getResources(), R.drawable.life);
        monsterIcon = BitmapFactory.decodeResource(ctx.getResources(), R.drawable.monster);

        // Intentar cargar icono de récord (si existe)
        try {
            recordIcon = BitmapFactory.decodeResource(ctx.getResources(), R.drawable.copa);
        } catch (Exception e) {
            recordIcon = null;
        }

        // Escalar los iconos al tamaño deseado
        timeIcon = Bitmap.createScaledBitmap(timeIcon, iconSize, iconSize, true);
        strawberryIcon = Bitmap.createScaledBitmap(strawberryIcon, iconSize, iconSize, true);
        lifeIcon = Bitmap.createScaledBitmap(lifeIcon, iconSize, iconSize, true);
        monsterIcon = Bitmap.createScaledBitmap(monsterIcon, iconSize, iconSize, true);
        if (recordIcon != null) {
            recordIcon = Bitmap.createScaledBitmap(recordIcon, iconSize, iconSize, true);
        }

        // Paint para textos
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(20 * density);
        textPaint.setTypeface(Typeface.DEFAULT_BOLD);
        textPaint.setAntiAlias(true);

        // Paint para booster (amarillo)
        boosterPaint.setColor(Color.YELLOW);
        boosterPaint.setTextSize(20 * density);
        boosterPaint.setTypeface(Typeface.DEFAULT_BOLD);
        boosterPaint.setAntiAlias(true);

        // Paint para récord (dorado)
        recordPaint.setColor(Color.rgb(255, 215, 0));
        recordPaint.setTextSize(20 * density);
        recordPaint.setTypeface(Typeface.DEFAULT_BOLD);
        recordPaint.setAntiAlias(true);
    }

    public void draw(Canvas canvas, GameState state, int screenWidth, int hudHeight) {
        int centerY = hudHeight / 2;
        int currentX = padding;

        // 1. TIEMPO (icono time.png + cronómetro)
        canvas.drawBitmap(timeIcon, currentX, centerY - iconSize/2, null);
        currentX += iconSize + padding;

        long elapsedTime = state.currentTime - state.startTime;
        String timeStr = String.format("%d:%02d",
                TimeUnit.MILLISECONDS.toSeconds(elapsedTime) / 60,
                TimeUnit.MILLISECONDS.toSeconds(elapsedTime) % 60);
        canvas.drawText(timeStr, currentX, centerY + textPaint.getTextSize()/3, textPaint);

        // Espacio extra después del tiempo
        currentX += textPaint.measureText(timeStr) + extraSpacing;

        // 2. PUNTOS (icono fresa.png + puntuación)
        canvas.drawBitmap(strawberryIcon, currentX, centerY - iconSize/2, null);
        currentX += iconSize + padding;

        String scoreStr = String.valueOf(state.score);
        canvas.drawText(scoreStr, currentX, centerY + textPaint.getTextSize()/3, textPaint);

        // Espacio extra después de los puntos
        currentX += textPaint.measureText(scoreStr) + extraSpacing;

        // 3. VIDAS (icono life.png + número de vidas)
        canvas.drawBitmap(lifeIcon, currentX, centerY - iconSize/2, null);
        currentX += iconSize + padding;

        String livesStr = String.valueOf(state.extraLives);
        canvas.drawText(livesStr, currentX, centerY + textPaint.getTextSize()/3, textPaint);

        // Espacio extra después de las vidas
        currentX += textPaint.measureText(livesStr) + extraSpacing;

        // 4. BOOSTER (icono monster.png + tiempo restante) - solo si está activo
        if (state.isSpeedBoostActive()) {
            canvas.drawBitmap(monsterIcon, currentX, centerY - iconSize/2, null);
            currentX += iconSize + padding;

            long boostRemaining = (state.speedBoostEndTime - state.currentTime) / 1000;
            String boostStr = String.format("%ds", boostRemaining);
            canvas.drawText(boostStr, currentX, centerY + textPaint.getTextSize()/3, boosterPaint);

            // Espacio extra después del booster
            currentX += boosterPaint.measureText(boostStr) + extraSpacing;
        } else {
            // Si no hay booster, aún así avanzamos el espacio para mantener alineación
            currentX += iconSize + padding + extraSpacing;
        }

        // 5. RÉCORD (icono + mejor puntuación) - alineado a la derecha
        float recordWidth;
        String recordStr = String.valueOf(state.highScore);

        if (recordIcon != null) {
            recordWidth = iconSize + padding + recordPaint.measureText(recordStr);
        } else {
            recordWidth = 30 * density + padding + recordPaint.measureText(recordStr); // Espacio para el emoji
        }

        // Posicionar el récord al final de la pantalla
        currentX = screenWidth - (int)recordWidth - padding;

        if (recordIcon != null) {
            canvas.drawBitmap(recordIcon, currentX, centerY - iconSize/2, null);
            currentX += iconSize + padding;
        } else {
            recordPaint.setTextSize(25 * density);
            canvas.drawText("🏆", currentX, centerY + recordPaint.getTextSize()/3, recordPaint);
            currentX += 30 * density + padding;
        }

        canvas.drawText(recordStr, currentX, centerY + recordPaint.getTextSize()/3, recordPaint);

        // Dibujar una línea separadora debajo del HUD
        Paint linePaint = new Paint();
        linePaint.setColor(Color.GRAY);
        linePaint.setStrokeWidth(2 * density);
        canvas.drawLine(0, hudHeight - 2, screenWidth, hudHeight - 2, linePaint);
    }
}