package com.racing.model;

public class OilSpill extends TrackObject {
    private final double duration;

    public OilSpill(double x, double y, double width, double height, double duration) {
        super(x, y, width, height);
        this.duration = duration;
    }

    @Override
    public void applyEffect(Vehicle vehicle) {
        if (!vehicle.isOnCooldown(this)) {
            vehicle.triggerOilSpill(duration);
            vehicle.setCooldown(this, duration + 0.4);
        }
    }

    public double getDuration() {
        return duration;
    }
}