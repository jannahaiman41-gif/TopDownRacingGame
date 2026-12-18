package com.racing.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Track {
    public static final double WIDTH = 1100;
    public static final double HEIGHT = 640;

    public static final double OUTER_X = 70;
    public static final double OUTER_Y = 50;
    public static final double OUTER_W = 960;
    public static final double OUTER_H = 540;
    public static final double OUTER_ARC = 140;

    public static final double INNER_X = 240;
    public static final double INNER_Y = 195;
    public static final double INNER_W = 620;
    public static final double INNER_H = 250;
    public static final double INNER_ARC = 70;

    private final Hitbox innerBarrier = new Hitbox(275, 225, 550, 190);
    private final Hitbox finishLine = new Hitbox(545, 445, 16, 145);

    private final List<Checkpoint> checkpoints = new ArrayList<>();
    private final List<TrackObject> trackObjects = new ArrayList<>();

    public Track() {
        setupCheckpoints();
        setupTrackObjects();
    }

    private void setupCheckpoints() {
        checkpoints.add(new Checkpoint(0, 860, 310, 170, 24));
        checkpoints.add(new Checkpoint(1, 720, 50, 24, 145));
        checkpoints.add(new Checkpoint(2, 340, 50, 24, 145));
        checkpoints.add(new Checkpoint(3, 70, 310, 170, 24));
        checkpoints.add(new Checkpoint(4, 320, 445, 24, 145));
    }

    private void setupTrackObjects() {
        trackObjects.add(new Boost(925, 380, 46, 36, 2.0));
        trackObjects.add(new Obstacle(960, 235, 28, Obstacle.ObstacleType.CONE));
        trackObjects.add(new OilSpill(885, 145, 48, 38, 1.0));

        trackObjects.add(new Obstacle(660, 85, 28, Obstacle.ObstacleType.CONE));
        trackObjects.add(new Boost(525, 108, 52, 34, 2.0));
        trackObjects.add(new Obstacle(390, 135, 28, Obstacle.ObstacleType.CONE));
        trackObjects.add(new OilSpill(255, 85, 48, 38, 1.0));

        trackObjects.add(new Boost(125, 235, 46, 36, 2.0));
        trackObjects.add(new Obstacle(165, 385, 28, Obstacle.ObstacleType.CONE));

        trackObjects.add(new OilSpill(240, 495, 48, 38, 1.0));
        trackObjects.add(new Obstacle(720, 475, 28, Obstacle.ObstacleType.CONE));
        trackObjects.add(new Boost(740, 535, 52, 34, 2.0));
    }

    public boolean isOnRoad(double px, double py) {
        boolean insideOuter = isInsideRoundedRect(px, py, OUTER_X, OUTER_Y, OUTER_W, OUTER_H, OUTER_ARC / 2.0);
        boolean insideInner = isInsideRoundedRect(px, py, INNER_X, INNER_Y, INNER_W, INNER_H, INNER_ARC / 2.0);
        return insideOuter && !insideInner;
    }

    private boolean isInsideRoundedRect(double px, double py, double rx, double ry, double rw, double rh, double r) {
        if (px < rx || px > rx + rw || py < ry || py > ry + rh) return false;
        double cx = Math.max(rx + r, Math.min(px, rx + rw - r));
        double cy = Math.max(ry + r, Math.min(py, ry + rh - r));
        double dx = px - cx;
        double dy = py - cy;
        return (dx * dx + dy * dy) <= (r * r);
    }

    public void constrainVehicle(Vehicle v) {
        double margin = 20;
        boolean hitWall = false;

        if (v.getX() < margin) { v.setX(margin); hitWall = true; }
        if (v.getX() > WIDTH - margin) { v.setX(WIDTH - margin); hitWall = true; }
        if (v.getY() < margin) { v.setY(margin); hitWall = true; }
        if (v.getY() > HEIGHT - margin) { v.setY(HEIGHT - margin); hitWall = true; }

        Hitbox hb = v.getHitbox();
        if (hb.intersects(innerBarrier)) {
            double leftOverlap = (hb.getX() + hb.getWidth()) - innerBarrier.getX();
            double rightOverlap = (innerBarrier.getX() + innerBarrier.getWidth()) - hb.getX();
            double topOverlap = (hb.getY() + hb.getHeight()) - innerBarrier.getY();
            double bottomOverlap = (innerBarrier.getY() + innerBarrier.getHeight()) - hb.getY();

            double minOverlap = Math.min(Math.min(leftOverlap, rightOverlap), Math.min(topOverlap, bottomOverlap));
            if (minOverlap == leftOverlap) v.setX(v.getX() - leftOverlap);
            else if (minOverlap == rightOverlap) v.setX(v.getX() + rightOverlap);
            else if (minOverlap == topOverlap) v.setY(v.getY() - topOverlap);
            else v.setY(v.getY() + bottomOverlap);

            hitWall = true;
        }

        if (hitWall) {
            v.setSpeed(v.getSpeed() * 0.4);
        }

        v.setOffTrack(!isOnRoad(v.getX(), v.getY()));
    }

    public double getP1StartX() { return 465; }
    public double getP1StartY() { return 485; }
    public double getP2StartX() { return 465; }
    public double getP2StartY() { return 545; }

    public Hitbox getInnerBarrier() { return innerBarrier; }
    public Hitbox getFinishLine() { return finishLine; }
    public List<Checkpoint> getCheckpoints() { return Collections.unmodifiableList(checkpoints); }
    public List<TrackObject> getTrackObjects() { return Collections.unmodifiableList(trackObjects); }
}