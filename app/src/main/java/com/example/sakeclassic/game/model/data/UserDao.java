package com.example.sakeclassic.game.model.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface UserDao {

    @Insert
    long insertUser(User user);

    @Update
    void updateUser(User user);

    @Query("SELECT * FROM users WHERE username = :name LIMIT 1")
    User getUserByName(String name);

    @Query("SELECT * FROM users ORDER BY bestScore DESC")
    List<User> getAllUsersByScore();

    // Nuevas queries para ordenar por diferentes estadísticas
    @Query("SELECT * FROM users ORDER BY totalPoints DESC")
    List<User> getAllUsersByTotalPoints();

    @Query("SELECT * FROM users ORDER BY totalPlayTime DESC")
    List<User> getAllUsersByPlayTime();

    @Query("SELECT * FROM users ORDER BY totalStrawberries DESC")
    List<User> getAllUsersByStrawberries();

    @Query("SELECT * FROM users ORDER BY totalMonsters DESC")
    List<User> getAllUsersByMonsters();

    @Query("SELECT * FROM users ORDER BY totalLives DESC")
    List<User> getAllUsersByLives();
}