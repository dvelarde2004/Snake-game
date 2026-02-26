package com.example.sakeclassic.game.model.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;

import java.io.ByteArrayOutputStream;

public class PreferenceManager {
    private static final String PREF_NAME = "snake_prefs";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_BOARD_COLOR1 = "board_color1";
    private static final String KEY_BOARD_COLOR2 = "board_color2";
    private static final String KEY_SNAKE_COLOR = "snake_color"; // Nuevo
    private static final String KEY_SPEED = "game_speed";
    private static final String KEY_CUSTOM_HEAD = "custom_head";

    private final SharedPreferences prefs;

    public PreferenceManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void setUsername(String username) {
        prefs.edit().putString(KEY_USERNAME, username).apply();
    }

    public String getUsername() {
        return prefs.getString(KEY_USERNAME, "Player");
    }

    // Colores del tablero
    public void setBoardColors(int color1, int color2) {
        prefs.edit()
                .putInt(KEY_BOARD_COLOR1, color1)
                .putInt(KEY_BOARD_COLOR2, color2)
                .apply();
    }

    public int getBoardColor1() {
        return prefs.getInt(KEY_BOARD_COLOR1, 0xFFADD8E6); // Azul claro por defecto
    }

    public int getBoardColor2() {
        return prefs.getInt(KEY_BOARD_COLOR2, 0xFF87CEEB); // Azul medio por defecto
    }

    // Color de la serpiente
    public void setSnakeColor(int color) {
        prefs.edit().putInt(KEY_SNAKE_COLOR, color).apply();
    }

    public int getSnakeColor() {
        return prefs.getInt(KEY_SNAKE_COLOR, 0xFF66CC66); // Verde por defecto
    }

    // Velocidad del juego
    public void setGameSpeed(int speed) {
        prefs.edit().putInt(KEY_SPEED, speed).apply();
    }

    public int getGameSpeed() {
        return prefs.getInt(KEY_SPEED, 150);
    }

    // Cabeza personalizada
    public void setCustomHead(Bitmap bitmap) {
        if (bitmap == null) {
            prefs.edit().remove(KEY_CUSTOM_HEAD).apply();
            return;
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, baos);
        byte[] bytes = baos.toByteArray();
        String encoded = Base64.encodeToString(bytes, Base64.DEFAULT);
        prefs.edit().putString(KEY_CUSTOM_HEAD, encoded).apply();
    }

    public Bitmap getCustomHead() {
        String encoded = prefs.getString(KEY_CUSTOM_HEAD, null);
        if (encoded == null) return null;

        byte[] bytes = Base64.decode(encoded, Base64.DEFAULT);
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
    }

    public boolean hasCustomHead() {
        return prefs.contains(KEY_CUSTOM_HEAD);
    }
}