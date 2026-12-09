package com.gamehub.snakegame;

import java.awt.Point;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

public class SnakeModel {
    public static final int COLS = 25;
    public static final int ROWS = 25;

    private final LinkedList<Point> body = new LinkedList<>();
    private final Random random = new Random();
    private Point food;
    private Direction direction;
    private Direction nextDirection;
    private int score;
    private boolean gameOver;
    private boolean paused;

    public SnakeModel() {
        reset();
    }

    public void reset() {
        body.clear();
        int startX = COLS / 2;
        int startY = ROWS / 2;
        body.add(new Point(startX, startY));
        body.add(new Point(startX - 1, startY));
        body.add(new Point(startX - 2, startY));

        direction = Direction.RIGHT;
        nextDirection = Direction.RIGHT;
        score = 0;
        gameOver = false;
        paused = false;
        spawnFood();
    }

    public void setDirection(Direction newDir) {
        if (newDir != null && !direction.isOpposite(newDir)) {
            this.nextDirection = newDir;
        }
    }

    public void togglePause() {
        if (!gameOver) {
            paused = !paused;
        }
    }

    public void step() {
        if (gameOver || paused) return;

        direction = nextDirection;
        Point head = body.getFirst();
        int nx = head.x;
        int ny = head.y;

        switch (direction) {
            case UP -> ny--;
            case DOWN -> ny++;
            case LEFT -> nx--;
            case RIGHT -> nx++;
        }

        // Đi xuyên 4 cạnh bàn cờ (không giới hạn tường)
        nx = (nx + COLS) % COLS;
        ny = (ny + ROWS) % ROWS;

        Point newHead = new Point(nx, ny);
        boolean willEat = newHead.equals(food);

        for (int i = 0; i < body.size() - (willEat ? 0 : 1); i++) {
            if (body.get(i).equals(newHead)) {
                gameOver = true;
                return;
            }
        }

        body.addFirst(newHead);
        if (willEat) {
            score += 10;
            spawnFood();
        } else {
            body.removeLast();
        }
    }

    private void spawnFood() {
        while (true) {
            Point candidate = new Point(random.nextInt(COLS), random.nextInt(ROWS));
            if (!body.contains(candidate)) {
                food = candidate;
                return;
            }
        }
    }

    public List<Point> getBody() { return body; }
    public Point getFood() { return food; }
    public Direction getDirection() { return direction; }
    public int getScore() { return score; }
    public boolean isGameOver() { return gameOver; }
    public boolean isPaused() { return paused; }
}