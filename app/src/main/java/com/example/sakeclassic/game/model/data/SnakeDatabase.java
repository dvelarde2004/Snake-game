package com.example.sakeclassic.game.model.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {User.class}, version = 2) // CAMBIADO DE 1 A 2
public abstract class SnakeDatabase extends RoomDatabase {

    private static SnakeDatabase instance;

    public abstract UserDao userDao();

    public static synchronized SnakeDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            SnakeDatabase.class,
                            "snake_database"
                    ).allowMainThreadQueries()
                    .fallbackToDestructiveMigration() // AÑADE ESTA LÍNEA
                    .build();
        }
        return instance;
    }
}