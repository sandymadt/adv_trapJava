package com.trapadventure;

import javafx.geometry.Rectangle2D;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/**
 * Platform has a Rectangle node. Coordinates are world coordinates (no parent transforms applied).
 */
public class Platform {
    private Rectangle node;
    private double x,y,w,h;

    public Platform(double x, double y, double w, double h) {
        this.x = x; this.y = y; this.w = w; this.h = h;
        node = new Rectangle(w, h);
        node.setFill(Color.SADDLEBROWN);
        node.setTranslateX(x);
        node.setTranslateY(y);
    }

    public Rectangle getNode() { return node; }

    // Check collision with player's bbox and adjust player if standing on platform or hitting from sides/top.
    public boolean checkCollisionWithPlayer(Player p) {
        Rectangle2D pb = p.getBounds();
        Rectangle2D plat = new Rectangle2D(x, y, w, h);
        // If player's feet are overlapping platform (within small tolerance) and player was falling, snap on top.
        double feetY = pb.getMinY() + pb.getHeight();
        double prevFeetY = feetY - 1; // rough previous
        // Only treat as stand if bottom intersects top of platform and player's vertical position is above platform top slightly
        if (pb.intersects(plat)) {
            // Determine overlap
            double overlapX = Math.max(0, Math.min(pb.getMaxX(), plat.getMaxX()) - Math.max(pb.getMinX(), plat.getMinX()));
            double overlapY = Math.max(0, Math.min(pb.getMaxY(), plat.getMaxY()) - Math.max(pb.getMinY(), plat.getMinY()));
            // If overlapY < overlapX, vertical collision -> resolve vertically
            if (overlapY < overlapX) {
                // if player's center was above platform center -> land on it
                if (pb.getMinY() < plat.getMinY()) {
                    // snap player on top
                    double newY = y - p.getHeight();
                    // set player's world y directly by manipulating node translate
                    p.getNode().setTranslateY(newY);
                    // update internal state of player
                    // need reflection: we will set onGround externally using platform checks in update loop
                } else {
                    // hit head -> push below
                    double newY = y + h + 0.1;
                    p.getNode().setTranslateY(newY);
                }
            } else {
                // horizontal collision: push left or right
                if (pb.getMinX() < plat.getMinX()) {
                    // push left
                    p.getNode().setTranslateX(x - p.getWidth() - 0.1);
                } else {
                    p.getNode().setTranslateX(x + w + 0.1);
                }
            }
            // Sync player's internal coords with node positions
            // Player class reads node's translate in update cycle, but to be safe:
            // set internal x/y used by player via reflection is messy; but our Player.update overrides node location
            // We'll instead rely on check in MainFX that tests intersection feet to mark onGround
            return true;
        }
        return false;
    }

    // Return true if player's feet are standing on this platform (simple test)
    public boolean isPlayerStandingOn(Player p) {
        Rectangle2D pb = p.getBounds();
        Rectangle2D plat = new Rectangle2D(x, y, w, h);
        // player's feet within small epsilon above platform top and x overlap
        double epsilon = 6;
        boolean xOverlap = (pb.getMaxX() > plat.getMinX()+2) && (pb.getMinX() < plat.getMaxX()-2);
        boolean feetNear = Math.abs(pb.getMaxY() - plat.getMinY()) < epsilon;
        return xOverlap && feetNear && p.getY() <= plat.getMinY();
    }

    // For exit platform: check if center of player intersects platform top region
    public boolean checkReachedExit(Player p) {
        Rectangle2D pb = p.getBounds();
        Rectangle2D plat = new Rectangle2D(x, y, w, h);
        return pb.intersects(plat) && (p.getY() + p.getHeight() - 4) <= (y + h);
    }
}
