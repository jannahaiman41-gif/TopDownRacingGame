package com.racing.model;

public class Truck extends Vehicle {
    public Truck() {
        super("Truck", 245, 160, 125);
    }

    @Override
    public void onCollision() {
        setSpeed(getSpeed() * 0.72);
        triggerHitSlowdown(0.60);
    }

    @Override
    public String getSpecialEffect() {
        return "Heavy frame: obstacles slow it down much less";
    }
}