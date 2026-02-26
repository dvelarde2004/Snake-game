package com.example.sakeclassic.game.model.engine;

public class GameItem {
    public int x;
    public int y;
    public ItemType type;

    public GameItem(int x, int y, ItemType type) {
        this.x = x;
        this.y = y;
        this.type = type;
    }

    public boolean equals(int px, int py) {
        return this.x == px && this.y == py;
    }
}