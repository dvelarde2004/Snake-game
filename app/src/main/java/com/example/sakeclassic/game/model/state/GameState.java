package com.example.sakeclassic.game.model.state;

import com.example.sakeclassic.game.model.engine.GameItem;
import com.example.sakeclassic.game.model.engine.Point;
import java.util.ArrayList;
import java.util.List;

public class GameState {

    // Tamaño del tablero RECTANGULAR
    public static final int BOARD_COLS = 20;
    public static final int BOARD_ROWS = 28;

    public int highScore;
    public int boardWidth = BOARD_COLS;
    public int boardHeight = BOARD_ROWS;

    public int score;
    public boolean isGameOver;
    public long startTime;
    public long currentTime;

    public List<Point> snakeBody;
    public List<GameItem> items;

    public Direction direction;
    public Direction nextDirection; // Dirección solicitada para el próximo movimiento

    // Variables para animación suave
    public float[] visualPositions; // Posiciones visuales interpoladas (x1,y1,x2,y2,...)
    public float animationProgress; // Progreso de la animación (0-1)

    // Variables para las funcionalidades especiales
    public int extraLives;
    public boolean isSpeedBoosted;
    public long speedBoostEndTime;
    public boolean isInvulnerable;
    public long invulnerableEndTime;

    // Contadores para spawn de items especiales
    public int applesEaten;

    // Contadores de estadísticas para la partida actual
    public int strawberriesEaten;
    public int monstersEaten;
    public int livesEaten;

    public enum Direction {
        UP, DOWN, LEFT, RIGHT
    }

    public GameState() {
        reset();
    }

    public void reset() {
        score = 0;
        highScore = 0;
        isGameOver = false;
        startTime = System.currentTimeMillis();
        currentTime = startTime;

        snakeBody = new ArrayList<>();

        int startX = boardWidth / 2;
        int startY = boardHeight / 2;

        snakeBody.add(new Point(startX, startY));
        snakeBody.add(new Point(startX - 1, startY));
        snakeBody.add(new Point(startX - 2, startY));

        direction = Direction.RIGHT;
        nextDirection = Direction.RIGHT;

        items = new ArrayList<>();

        // Inicializar variables de animación
        visualPositions = new float[snakeBody.size() * 2];
        animationProgress = 0;
        updateVisualPositions();

        // Inicializar variables especiales
        extraLives = 0;
        isSpeedBoosted = false;
        speedBoostEndTime = 0;
        isInvulnerable = false;
        invulnerableEndTime = 0;
        applesEaten = 0;

        // Inicializar contadores de estadísticas
        strawberriesEaten = 0;
        monstersEaten = 0;
        livesEaten = 0;
    }

    public void setDirection(Direction newDir) {
        // Evitar que la serpiente pueda ir en dirección contraria
        if (direction == Direction.UP && newDir == Direction.DOWN) return;
        if (direction == Direction.DOWN && newDir == Direction.UP) return;
        if (direction == Direction.LEFT && newDir == Direction.RIGHT) return;
        if (direction == Direction.RIGHT && newDir == Direction.LEFT) return;

        // Guardar la dirección solicitada para el próximo movimiento
        nextDirection = newDir;
    }

    // Actualizar posiciones visuales basadas en las posiciones lógicas
    public void updateVisualPositions() {
        // Si el tamaño de visualPositions no coincide con snakeBody, redimensionar
        if (visualPositions == null || visualPositions.length != snakeBody.size() * 2) {
            resizeVisualPositions(snakeBody.size());
        }

        for (int i = 0; i < snakeBody.size(); i++) {
            Point p = snakeBody.get(i);
            visualPositions[i * 2] = p.x;
            visualPositions[i * 2 + 1] = p.y;
        }
    }

    // Método para redimensionar visualPositions cuando la serpiente crece
    public void resizeVisualPositions(int newSize) {
        float[] newPositions = new float[newSize * 2];

        // Si había posiciones anteriores, copiarlas
        if (visualPositions != null) {
            int oldSize = Math.min(visualPositions.length / 2, newSize);
            for (int i = 0; i < oldSize; i++) {
                newPositions[i * 2] = visualPositions[i * 2];
                newPositions[i * 2 + 1] = visualPositions[i * 2 + 1];
            }

            // Si el nuevo tamaño es mayor, inicializar las nuevas posiciones con la última posición conocida
            if (newSize > oldSize && oldSize > 0) {
                float lastX = visualPositions[(oldSize - 1) * 2];
                float lastY = visualPositions[(oldSize - 1) * 2 + 1];
                for (int i = oldSize; i < newSize; i++) {
                    newPositions[i * 2] = lastX;
                    newPositions[i * 2 + 1] = lastY;
                }
            }
        } else {
            // Si no había posiciones, inicializar con las posiciones actuales de snakeBody
            for (int i = 0; i < snakeBody.size() && i < newSize; i++) {
                Point p = snakeBody.get(i);
                newPositions[i * 2] = p.x;
                newPositions[i * 2 + 1] = p.y;
            }
        }

        visualPositions = newPositions;
    }

    // Método para actualizar tiempo actual
    public void updateTime() {
        currentTime = System.currentTimeMillis();
    }

    // Método para comprobar si el booster está activo
    public boolean isSpeedBoostActive() {
        return isSpeedBoosted && currentTime < speedBoostEndTime;
    }

    // Método para comprobar si es invulnerable
    public boolean isInvulnerableActive() {
        return isInvulnerable && currentTime < invulnerableEndTime;
    }
}