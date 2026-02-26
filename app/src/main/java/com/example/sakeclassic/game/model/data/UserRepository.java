package com.example.sakeclassic.game.model.data;

import android.content.Context;

import java.util.List;

public class UserRepository {

    private final UserDao userDao;

    public UserRepository(Context context) {
        userDao = SnakeDatabase.getInstance(context).userDao();
    }

    public User getOrCreateUser(String username) {
        User user = userDao.getUserByName(username);

        if (user == null) {
            user = new User(username, 0);
            long id = userDao.insertUser(user);
            user.id = (int) id;
        }

        return user;
    }

    public void updateBestScore(User user, int newScore) {
        if (newScore > user.bestScore) {
            user.bestScore = newScore;
            userDao.updateUser(user);
        }
    }

    // Nuevo método para actualizar todas las estadísticas al finalizar una partida
    public void updateStatistics(User user, int points, int strawberries, int monsters, int lives, long playTime) {
        user.totalPoints += points;
        user.totalStrawberries += strawberries;
        user.totalMonsters += monsters;
        user.totalLives += lives;
        user.totalPlayTime += playTime;

        userDao.updateUser(user);
    }

    public java.util.List<User> getRanking() {
        return userDao.getAllUsersByScore();
    }

    // Nuevos métodos para obtener rankings por diferentes estadísticas
    public java.util.List<User> getRankingByTotalPoints() {
        return userDao.getAllUsersByTotalPoints();
    }

    public java.util.List<User> getRankingByPlayTime() {
        return userDao.getAllUsersByPlayTime();
    }

    public java.util.List<User> getRankingByStrawberries() {
        return userDao.getAllUsersByStrawberries();
    }

    public List<User> getRankingByMonsters() {
        return userDao.getAllUsersByMonsters();
    }

    public List<User> getRankingByLives() {
        return userDao.getAllUsersByLives();
    }
}