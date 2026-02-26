package com.example.sakeclassic.game.model.engine;

public class Point {

    public int x;
    public int y;

    public Point(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public boolean equals(int px, int py) {
        return this.x == px && this.y == py;
    }
}
