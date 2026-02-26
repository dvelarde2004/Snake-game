package com.example.sakeclassic.game.model.engine;

import com.example.sakeclassic.game.model.state.GameEngineListener;
import com.example.sakeclassic.game.model.state.GameEvent;
import com.example.sakeclassic.game.model.state.GameState;

import java.util.Random;

public class GameEngine {

    private final GameState state;
    private final Snake snake;
    private GameEngineListener listener;

    private final Random random = new Random();

    // Constantes para spawn de items
    private static final int MONSTER_MIN_APPLES = 5;
    private static final int MONSTER_MAX_APPLES = 10;
    private static final int LIFE_MIN_APPLES = 15;
    private static final int LIFE_MAX_APPLES = 20;

    // Constantes para efectos
    private static final float SPEED_MULTIPLIER = 1.2f;
    private static final int SPEED_BOOST_DURATION = 10000;
    private static final int INVULNERABILITY_DURATION = 5000;

    // Constantes para animación
    private static final float ANIMATION_SPEED = 1f; // Incremento por frame

    private int nextMonsterApples;
    private int nextLifeApples;

    private boolean isMoving = false;
    private boolean pendingGrowth = false; // Para manejar el crecimiento durante la animación

    public GameEngine() {
        state = new GameState();
        snake = new Snake(state.boardWidth / 2, state.boardHeight / 2);
        state.snakeBody = snake.getBody();
        state.updateVisualPositions();

        calculateNextSpawns();
        spawnItem(ItemType.APPLE);
    }

    private void calculateNextSpawns() {
        nextMonsterApples = MONSTER_MIN_APPLES + random.nextInt(MONSTER_MAX_APPLES - MONSTER_MIN_APPLES + 1);
        nextLifeApples = LIFE_MIN_APPLES + random.nextInt(LIFE_MAX_APPLES - LIFE_MIN_APPLES + 1);
    }

    public void setListener(GameEngineListener listener) {
        this.listener = listener;
    }

    public GameState getState() {
        return state;
    }

    public void update() {
        if (state.isGameOver) return;

        state.updateTime();
        checkExpiredEffects();

        if (!isMoving) {
            // Iniciar nuevo movimiento
            startMovement();
        }

        // Actualizar animación
        if (isMoving) {
            state.animationProgress += ANIMATION_SPEED;

            if (state.animationProgress >= 1.0f) {
                // Completar el movimiento
                state.animationProgress = 1.0f;
                updateVisualPositions();
                completeMovement();
            } else {
                updateVisualPositions();
            }
        }

        if (listener != null) listener.onGameUpdated(state);
    }

    private void startMovement() {
        // Aplicar la dirección solicitada
        state.direction = state.nextDirection;

        int dx = 0, dy = 0;
        switch (state.direction) {
            case UP: dy = -1; break;
            case DOWN: dy = 1; break;
            case LEFT: dx = -1; break;
            case RIGHT: dx = 1; break;
        }

        // Guardar posiciones iniciales para la animación
        for (int i = 0; i < snake.getBody().size(); i++) {
            Point p = snake.getBody().get(i);
            state.visualPositions[i * 2] = p.x;
            state.visualPositions[i * 2 + 1] = p.y;
        }

        // Mover la serpiente lógicamente
        snake.move(dx, dy);
        state.snakeBody = snake.getBody();

        // Iniciar animación
        isMoving = true;
        state.animationProgress = 0;
    }

    private void completeMovement() {
        isMoving = false;

        // Actualizar posiciones visuales a las nuevas posiciones
        state.updateVisualPositions();

        // Comprobar colisiones después del movimiento completo
        checkCollisions();

        // Si hay crecimiento pendiente, aplicarlo
        if (pendingGrowth) {
            applyGrowth();
        }
    }

    private void applyGrowth() {
        snake.grow();
        state.snakeBody = snake.getBody();
        state.updateVisualPositions();
        pendingGrowth = false;
    }

    private void updateVisualPositions() {
        if (!isMoving) return;

        float progress = state.animationProgress;

        for (int i = 0; i < snake.getBody().size(); i++) {
            Point currentPos = snake.getBody().get(i);
            float startX = state.visualPositions[i * 2];
            float startY = state.visualPositions[i * 2 + 1];

            // Interpolar entre posición inicial y final
            float visualX = startX + (currentPos.x - startX) * progress;
            float visualY = startY + (currentPos.y - startY) * progress;

            state.visualPositions[i * 2] = visualX;
            state.visualPositions[i * 2 + 1] = visualY;
        }
    }

    private void checkExpiredEffects() {
        if (state.isSpeedBoosted && state.currentTime >= state.speedBoostEndTime) {
            state.isSpeedBoosted = false;
        }

        if (state.isInvulnerable && state.currentTime >= state.invulnerableEndTime) {
            state.isInvulnerable = false;
        }
    }

    private void checkCollisions() {
        Point head = snake.getBody().get(0);

        // Colisión con paredes
        if (head.x < 0 || head.x >= state.boardWidth || head.y < 0 || head.y >= state.boardHeight) {
            handleWallCollision();
            return;
        }

        // Colisión con el propio cuerpo
        for (int i = 1; i < snake.getBody().size(); i++) {
            if (head.equals(snake.getBody().get(i).x, snake.getBody().get(i).y)) {
                handleBodyCollision();
                return;
            }
        }

        // Colisión con items
        checkItemCollisions(head);
    }

    private void handleWallCollision() {
        if (state.isInvulnerableActive()) {
            state.extraLives = 0;
            state.isInvulnerable = false;
            Point head = snake.getBody().get(0);
            head.x = Math.max(0, Math.min(state.boardWidth - 1, head.x));
            head.y = Math.max(0, Math.min(state.boardHeight - 1, head.y));
            state.updateVisualPositions();
        } else if (state.extraLives > 0) {
            state.extraLives = 0;
            state.isInvulnerable = true;
            state.invulnerableEndTime = state.currentTime + INVULNERABILITY_DURATION;
            Point head = snake.getBody().get(0);
            head.x = Math.max(0, Math.min(state.boardWidth - 1, head.x));
            head.y = Math.max(0, Math.min(state.boardHeight - 1, head.y));
            state.updateVisualPositions();
        } else {
            gameOver();
        }
    }

    private void handleBodyCollision() {
        if (state.isInvulnerableActive()) {
            return;
        } else if (state.extraLives > 0) {
            state.extraLives = 0;
            state.isInvulnerable = true;
            state.invulnerableEndTime = state.currentTime + INVULNERABILITY_DURATION;
        } else {
            gameOver();
        }
    }

    private void checkItemCollisions(Point head) {
        boolean ateApple = false;

        for (int i = state.items.size() - 1; i >= 0; i--) {
            GameItem item = state.items.get(i);
            if (head.equals(item.x, item.y)) {
                consumeItem(item);
                state.items.remove(i);

                if (item.type == ItemType.APPLE) {
                    ateApple = true;
                }
            }
        }

        if (ateApple) {
            spawnItem(ItemType.APPLE);
        }
    }

    private void consumeItem(GameItem item) {
        switch (item.type) {
            case APPLE:
                handleApple();
                break;
            case MONSTER:
                handleMonster();
                break;
            case LIFE:
                handleLife();
                break;
        }
    }

    private void handleApple() {
        state.score += 1;
        state.applesEaten++;
        state.strawberriesEaten++;
        pendingGrowth = true; // Marcar crecimiento pendiente

        if (state.applesEaten >= nextMonsterApples) {
            if (!isItemTypeOnBoard(ItemType.MONSTER)) {
                spawnItem(ItemType.MONSTER);
            }
            nextMonsterApples = state.applesEaten + MONSTER_MIN_APPLES +
                    random.nextInt(MONSTER_MAX_APPLES - MONSTER_MIN_APPLES + 1);
        }

        if (state.extraLives == 0 && state.applesEaten >= nextLifeApples) {
            if (!isItemTypeOnBoard(ItemType.LIFE)) {
                spawnItem(ItemType.LIFE);
            }
            nextLifeApples = state.applesEaten + LIFE_MIN_APPLES +
                    random.nextInt(LIFE_MAX_APPLES - LIFE_MIN_APPLES + 1);
        }
    }

    private void handleMonster() {
        state.score += 2;
        state.monstersEaten++;
        pendingGrowth = true;

        state.isSpeedBoosted = true;
        state.speedBoostEndTime = state.currentTime + SPEED_BOOST_DURATION;
    }

    private void handleLife() {
        state.score += 3;
        state.livesEaten++;
        state.extraLives = 1;
        pendingGrowth = true;
    }

    private boolean isItemTypeOnBoard(ItemType type) {
        for (GameItem item : state.items) {
            if (item.type == type) {
                return true;
            }
        }
        return false;
    }

    private void spawnItem(ItemType type) {
        int x, y;
        do {
            x = random.nextInt(state.boardWidth);
            y = random.nextInt(state.boardHeight);
        } while (isSnakeAt(x, y) || isItemAt(x, y));

        state.items.add(new GameItem(x, y, type));
    }

    private boolean isSnakeAt(int x, int y) {
        for (Point p : snake.getBody()) {
            if (p.equals(x, y)) return true;
        }
        return false;
    }

    private boolean isItemAt(int x, int y) {
        for (GameItem item : state.items) {
            if (item.equals(x, y)) return true;
        }
        return false;
    }

    public void changeDirection(GameState.Direction newDir) {
        state.setDirection(newDir);
    }

    private void gameOver() {
        state.isGameOver = true;
        if (listener != null) listener.onGameEvent(GameEvent.GAME_OVER, state);
    }
}