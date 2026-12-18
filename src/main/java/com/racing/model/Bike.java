package com.racing.model;

public class Bike extends Vehicle {
    public Bike() {
        super("Bike", 295, 215, 235);
    }

    @Override
    public void onCollision() {
        setSpeed(getSpeed() * 0.20);
        triggerHitSlowdown(1.35);
    }

    @Override
    public String getSpecialEffect() {
        return "Agile handling, but obstacles cost more speed";
    }
}