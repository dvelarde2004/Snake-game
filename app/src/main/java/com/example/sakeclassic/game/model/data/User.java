package com.example.sakeclassic.game.model.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class User {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String username;
    public int bestScore;

    // Nuevas estadísticas
    public int totalPoints;        // Puntos totales acumulados
    public int totalStrawberries;  // Total fresas cogidas
    public int totalMonsters;      // Total monstruos cogidos
    public int totalLives;         // Total vidas extras cogidas
    public long totalPlayTime;     // Tiempo total de juego en milisegundos

    public User(String username, int bestScore) {
        this.username = username;
        this.bestScore = bestScore;
        this.totalPoints = 0;
        this.totalStrawberries = 0;
        this.totalMonsters = 0;
        this.totalLives = 0;
        this.totalPlayTime = 0;
    }
}