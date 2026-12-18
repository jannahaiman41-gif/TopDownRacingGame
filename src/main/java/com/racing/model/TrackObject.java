package com.racing.model;

public abstract class TrackObject {
    private final double x;
    private final double y;
    private final double width;
    private final double height;

    public TrackObject(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public abstract void applyEffect(Vehicle vehicle);

    public void update(double dt) {}

    public void reset() {}

    public Hitbox getHitbox() {
        return new Hitbox(x, y, width, height);
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }
}