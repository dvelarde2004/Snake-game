package com.example.sakeclassic.game.ui.controllers;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.GestureDetector;
import android.view.MotionEvent;

import com.example.sakeclassic.R;
import com.example.sakeclassic.game.model.data.PreferenceManager;
import com.example.sakeclassic.game.model.data.User;
import com.example.sakeclassic.game.model.data.UserRepository;
import com.example.sakeclassic.game.model.engine.GameEngine;
import com.example.sakeclassic.game.model.state.GameEngineListener;
import com.example.sakeclassic.game.model.state.GameEvent;
import com.example.sakeclassic.game.model.state.GameState;
import com.example.sakeclassic.game.ui.views.GameView;
import com.example.sakeclassic.game.ui.screens.SnakeGameOverActivity;

public class SnakeGameActivity extends Activity implements GameEngineListener {

    private GameEngine engine;
    private GameView gameView;

    private final Handler handler = new Handler();
    private int tickRate = 150; // Velocidad base

    private GestureDetector gestureDetector;

    // Para el récord
    private UserRepository userRepo;
    private PreferenceManager prefManager;
    private User currentUser;
    private int highScore;

    private final Runnable gameLoop = new Runnable() {
        @Override
        public void run() {
            engine.update();

            // Ajustar velocidad según el booster
            int nextTick = tickRate;
            if (engine.getState().isSpeedBoostActive()) {
                nextTick = (int)(tickRate / 1.2f); // 1.2x más rápido
            }

            handler.postDelayed(this, nextTick);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.snake_activity_game);

        gameView = findViewById(R.id.gameView);

        engine = new GameEngine();
        engine.setListener(this);

        // Cargar el usuario actual y su récord
        prefManager = new PreferenceManager(this);
        userRepo = new UserRepository(this);
        String username = prefManager.getUsername();
        currentUser = userRepo.getOrCreateUser(username);
        highScore = currentUser.bestScore;

        // Cargar velocidad guardada
        int savedSpeed = prefManager.getGameSpeed();
        tickRate = savedSpeed;

        // Pasar el récord al GameState para que el HUD pueda mostrarlo
        engine.getState().highScore = highScore;

        setupGestureDetection();
        startLoop();
    }

    private void setupGestureDetection() {
        gestureDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            private static final int SWIPE_THRESHOLD = 100;
            private static final int SWIPE_VELOCITY_THRESHOLD = 100;

            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                float diffX = e2.getX() - e1.getX();
                float diffY = e2.getY() - e1.getY();

                if (Math.abs(diffX) > Math.abs(diffY)) {
                    if (Math.abs(diffX) > SWIPE_THRESHOLD && Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {
                        if (diffX > 0) {
                            engine.changeDirection(GameState.Direction.RIGHT);
                        } else {
                            engine.changeDirection(GameState.Direction.LEFT);
                        }
                        return true;
                    }
                } else {
                    if (Math.abs(diffY) > SWIPE_THRESHOLD && Math.abs(velocityY) > SWIPE_VELOCITY_THRESHOLD) {
                        if (diffY > 0) {
                            engine.changeDirection(GameState.Direction.DOWN);
                        } else {
                            engine.changeDirection(GameState.Direction.UP);
                        }
                        return true;
                    }
                }
                return false;
            }
        });
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        gestureDetector.onTouchEvent(event);
        return super.onTouchEvent(event);
    }

    private void startLoop() {
        handler.postDelayed(gameLoop, tickRate);
    }

    @Override
    public void onGameUpdated(GameState state) {
        runOnUiThread(() -> {
            // Actualizar el récord si se supera durante la partida
            if (state.score > state.highScore) {
                state.highScore = state.score;
            }
            gameView.update(state);
        });
    }

    @Override
    public void onGameEvent(GameEvent event, GameState state) {
        if (event == GameEvent.GAME_OVER) {
            handler.removeCallbacks(gameLoop);

            // Calcular tiempo de partida
            long playTime = state.currentTime - state.startTime;

            // Actualizar estadísticas
            userRepo.updateStatistics(
                    currentUser,
                    state.score,                    // Puntos totales de la partida
                    state.strawberriesEaten,        // Fresas cogidas
                    state.monstersEaten,            // Monstruos cogidos
                    state.livesEaten,               // Vidas cogidas
                    playTime                         // Tiempo jugado
            );

            // Actualizar bestScore si es mayor
            if (state.score > currentUser.bestScore) {
                userRepo.updateBestScore(currentUser, state.score);
            }

            Intent intent = new Intent(this, SnakeGameOverActivity.class);
            intent.putExtra("score", state.score);
            intent.putExtra("playTime", playTime); // AÑADIDO: enviar el tiempo
            startActivity(intent);
            finish();
        }
    }
}