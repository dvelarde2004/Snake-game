package com.example.sakeclassic.game.model.engine;

public enum ItemType {
    APPLE,      // 1 punto
    MONSTER,    // 2 puntos + velocidad 1.2x por 10s
    LIFE        // 3 puntos + 1 vida extra (solo si vidas = 0)
}