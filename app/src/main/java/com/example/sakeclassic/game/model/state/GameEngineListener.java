package com.example.sakeclassic.game.model.state;

public interface GameEngineListener {
    void onGameUpdated(GameState state);
    void onGameEvent(GameEvent event, GameState state);
}
