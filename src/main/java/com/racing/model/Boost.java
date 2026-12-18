package com.racing.model;

public class Boost extends TrackObject {
    private final double duration;

    public Boost(double x, double y, double width, double height, double duration) {
        super(x, y, width, height);
        this.duration = duration;
    }

    @Override
    public void applyEffect(Vehicle vehicle) {
        if (!vehicle.isOnCooldown(this)) {
            vehicle.activateBoost(duration);
            vehicle.setCooldown(this, 0.8);
        }
    }
}