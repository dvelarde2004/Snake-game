package com.example.sakeclassic.game.ui.screens;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.Button;
import android.widget.TextView;

import com.example.sakeclassic.R;
import com.example.sakeclassic.game.ui.controllers.SnakeGameActivity;

public class SnakeMainMenuActivity extends Activity {

    private TextView txtTitle;
    private Button btnPlay;
    private Button btnScores;
    private Button btnSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.snake_activity_main_menu);

        txtTitle = findViewById(R.id.txtTitle);
        btnPlay = findViewById(R.id.btnPlay);
        btnScores = findViewById(R.id.btnScores);
        btnSettings = findViewById(R.id.btnSettings);

        // Iniciar animaciones
        startAnimations();

        btnPlay.setOnClickListener(v ->
                startActivity(new Intent(this, SnakeGameActivity.class))
        );

        btnScores.setOnClickListener(v ->
                startActivity(new Intent(this, SnakeScoreActivity.class))
        );

        btnSettings.setOnClickListener(v ->
                startActivity(new Intent(this, SnakeSettingsActivity.class))
        );
    }

    private void startAnimations() {
        // Primero ocultar todos los elementos
        txtTitle.setAlpha(0f);
        btnPlay.setAlpha(0f);
        btnScores.setAlpha(0f);
        btnSettings.setAlpha(0f);

        // Animación para el título
        txtTitle.animate()
                .alpha(1f)
                .setDuration(1000)
                .setStartDelay(0)
                .start();

        // Animación para el botón PLAY
        btnPlay.animate()
                .alpha(1f)
                .setDuration(1000)
                .setStartDelay(200)
                .start();

        // Animación para el botón SCORES
        btnScores.animate()
                .alpha(1f)
                .setDuration(1000)
                .setStartDelay(400)
                .start();

        // Animación para el botón SETTINGS
        btnSettings.animate()
                .alpha(1f)
                .setDuration(1000)
                .setStartDelay(600)
                .start();
    }
}