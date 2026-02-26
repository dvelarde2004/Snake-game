package com.example.sakeclassic.game.model.engine;

import java.util.ArrayList;
import java.util.List;

public class Snake {

    private final List<Point> body = new ArrayList<>();

    public Snake(int startX, int startY) {
        body.add(new Point(startX, startY));
        body.add(new Point(startX - 1, startY));
        body.add(new Point(startX - 2, startY));
    }

    public List<Point> getBody() {
        return body;
    }

    public void grow() {
        Point tail = body.get(body.size() - 1);
        body.add(new Point(tail.x, tail.y));
    }

    public void move(int dx, int dy) {
        for (int i = body.size() - 1; i > 0; i--) {
            body.get(i).x = body.get(i - 1).x;
            body.get(i).y = body.get(i - 1).y;
        }

        body.get(0).x += dx;
        body.get(0).y += dy;
    }
}
