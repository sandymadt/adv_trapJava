package com.trapadventure;

import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/**
 * Player uses a human sprite (PNG) loaded from assets/player.png.
 */
public class Player {
    private ImageView sprite;

    // physics
    private double x, y;
    private double vx = 0, vy = 0;
    private boolean onGround = false;

    // input flags
    private boolean left = false, right = false;
    private boolean jumpRequested = false;

    // constants
    private static final double MOVE_SPEED = 220; // px/s
    private static final double JUMP_V = -520;
    private static final double GRAVITY = 1500;
    private static final double WIDTH = 32;
    private static final double HEIGHT = 48;

    public Player(double startX, double startY) {
        this.x = startX;
        this.y = startY;

        // Load sprite
        Image img = new Image("file:assets/player.png");
        sprite = new ImageView(img);
        sprite.setFitWidth(WIDTH);
        sprite.setFitHeight(HEIGHT);

        sprite.setTranslateX(x);
        sprite.setTranslateY(y);
    }

    public ImageView getNode() {
        return sprite;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getWidth() { return WIDTH; }
    public double getHeight() { return HEIGHT; }

    public void setLeft(boolean on) { this.left = on; }
    public void setRight(boolean on) { this.right = on; }
    public void requestJump() { this.jumpRequested = true; }

    public void setOnGround(boolean val) {
        this.onGround = val;
        if (onGround) vy = 0;
    }

    public void update(double dt) {
        // horizontal movement
        double ax = 0;
        if (left && !right) ax = -MOVE_SPEED;
        if (right && !left) ax = MOVE_SPEED;
        vx = ax;

        // apply jump
        if (jumpRequested && onGround) {
            vy = JUMP_V;
            onGround = false;
        }
        jumpRequested = false;

        // gravity
        vy += GRAVITY * dt;

        // integrate
        x += vx * dt;
        y += vy * dt;

        // floor safety
        if (y > 2000) {
            y = 480; vy = 0; onGround = true;
        }

        sprite.setTranslateX(x);
        sprite.setTranslateY(y);

        // flip horizontally if moving left
        if (vx < 0) {
            sprite.setScaleX(-1);
        } else if (vx > 0) {
            sprite.setScaleX(1);
        }
    }

    public Rectangle2D getBounds() {
        return new Rectangle2D(x, y, WIDTH, HEIGHT);
    }
}
