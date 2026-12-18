package com.racing.model;

public class SportsCar extends Vehicle {
    public SportsCar() {
        super("Sports Car", 340, 260, 170);
    }

    @Override
    public void onCollision() {
        setSpeed(getSpeed() * 0.45);
        triggerControlLoss(0.55);
        triggerHitSlowdown(0.95);
    }

    @Override
    public String getSpecialEffect() {
        return "Loses more control after hitting an obstacle";
    }
}
