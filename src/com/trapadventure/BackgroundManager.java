package com.trapadventure;

import javafx.scene.Group;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.io.File;

/**
 * Parallax background with up to three layers.
 * Uses files in assets/ if present, otherwise draws color rectangles.
 */
public class BackgroundManager {
    private ImageView sky, mountains, trees;
    private Group world;
    private int width, height;

    public BackgroundManager(Group world, int width, int height) {
        this.world = world;
        this.width = width;
        this.height = height;

        // Attempt to load images from assets/
        String base = "assets" + File.separator;
        File fSky = new File(base + "sky.png");
        File fMount = new File(base + "mountain.webp");
        File fTrees = new File(base + "trees.png");

        if (fSky.exists()) {
            sky = new ImageView(new Image(fSky.toURI().toString()));
            sky.setFitWidth(width * 3); // extra width for scrolling
            sky.setPreserveRatio(true);
            world.getChildren().add(sky);
        } else {
            Rectangle r = new Rectangle(width * 3, height);
            r.setFill(Color.LIGHTSKYBLUE);
            world.getChildren().add(r);
        }

        if (fMount.exists()) {
            mountains = new ImageView(new Image(fMount.toURI().toString()));
            mountains.setFitWidth(width * 3);
            mountains.setPreserveRatio(true);
            mountains.setTranslateY(60);
            world.getChildren().add(mountains);
        } else {
            Rectangle m = new Rectangle(width * 3, 200);
            m.setTranslateY(100);
            m.setFill(Color.SLATEGRAY);
            world.getChildren().add(m);
        }

        if (fTrees.exists()) {
            trees = new ImageView(new Image(fTrees.toURI().toString()));
            trees.setFitWidth(width * 3);
            trees.setPreserveRatio(true);
            trees.setTranslateY(200);
            world.getChildren().add(trees);
        } else {
            Rectangle t = new Rectangle(width * 3, 160);
            t.setTranslateY(270);
            t.setFill(Color.DARKGREEN);
            world.getChildren().add(t);
        }
    }

    // playerX is world coordinate of player; parallax uses fractions
    public void update(double playerX) {
        // if images exist, move them; otherwise rectangles are also ImageView/Rectangle stored earlier in world children
        double mountOffset = -playerX * 0.2;
        double treesOffset = -playerX * 0.45;
        // first child is sky (or rectangle)
        if (world.getChildren().size() > 0) {
            // safe try-catch if nodes count changes
            try {
                world.getChildren().get(0).setTranslateX(-playerX * 0.05); // sky slow
                world.getChildren().get(1).setTranslateX(mountOffset);
                world.getChildren().get(2).setTranslateX(treesOffset);
            } catch (Exception ignored) {}
        }
    }
}
