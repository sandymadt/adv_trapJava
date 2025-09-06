package com.trapadventure;

import javafx.geometry.Rectangle2D;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Shape;

/**
 * Simple spike obstacle formed by a triangle polygon.
 * position x,y is top-left of spike base.
 */
public class Obstacle {
    private Polygon spike;
    private double x, y;
    private double size = 28;

    public Obstacle(double x, double y) {
        this.x = x; this.y = y;
        spike = new Polygon();
        // triangle: left-base, tip, right-base
        spike.getPoints().addAll(
                x, y + size,
                x + size/2.0, y,
                x + size, y + size
        );
        spike.setFill(Color.CRIMSON);
        spike.setTranslateX(0);
        spike.setTranslateY(0);
    }

    public Shape getNode() { return spike; }

    public boolean intersectsPlayer(Player p) {
        Rectangle2D pb = p.getBounds();
        // Quick AABB test with spike bounding box
        double minX = x, minY = y, maxX = x + size, maxY = y + size;
        boolean aabb = !(pb.getMaxX() < minX || pb.getMinX() > maxX || pb.getMaxY() < minY || pb.getMinY() > maxY);
        if (!aabb) return false;
        // For simplicity: treat spike bounding box as deadly (fine for gameplay). More precise collision would use shape intersection.
        return aabb;
    }
}
