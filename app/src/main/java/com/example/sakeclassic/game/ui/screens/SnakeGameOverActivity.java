package com.example.sakeclassic.game.ui.screens;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import com.example.sakeclassic.R;

import java.util.concurrent.TimeUnit;

public class SnakeGameOverActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.snake_activity_game_over);

        int score = getIntent().getIntExtra("score", 0);
        long playTime = getIntent().getLongExtra("playTime", 0); // Recibir el tiempo

        TextView txtScore = findViewById(R.id.txtScore);
        TextView txtTime = findViewById(R.id.txtTime); // Nuevo TextView para el tiempo
        Button btnRetry = findViewById(R.id.btnRetry);
        Button btnMenu = findViewById(R.id.btnMenu);

        // Formatear el tiempo
        long minutes = TimeUnit.MILLISECONDS.toMinutes(playTime);
        long seconds = TimeUnit.MILLISECONDS.toSeconds(playTime) % 60;
        String timeStr = String.format("Time: %d:%02d", minutes, seconds);

        txtScore.setText("Score: " + score);
        txtTime.setText(timeStr);

        btnRetry.setOnClickListener(v ->
                startActivity(new Intent(this, com.example.sakeclassic.game.ui.controllers.SnakeGameActivity.class))
        );

        btnMenu.setOnClickListener(v ->
                startActivity(new Intent(this, SnakeMainMenuActivity.class))
        );
    }
}