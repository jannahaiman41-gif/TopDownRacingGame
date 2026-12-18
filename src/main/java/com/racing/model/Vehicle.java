package com.racing.model;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

public abstract class Vehicle {
    private final String name;
    private final double maxSpeed;
    private final double acceleration;
    private final double handling;

    private double x;
    private double y;
    private double heading;
    private double speed;

    private int currentLap;
    private int currentCheckpointIndex;
    private boolean finished;
    private double finishTime;

    private double boostTimer;
    private double oilSpillTimer;
    private double controlLossTimer;
    private double hitSlowTimer;
    private double slideHeading;
    private double oilDriftSign = 1.0;
    private boolean offTrack;

    private final Map<TrackObject, Double> objectCooldowns = new HashMap<>();
    private final Set<Obstacle> previousOverlappingObstacles = new HashSet<>();
    private final Set<Obstacle> currentOverlappingObstacles = new HashSet<>();

    public Vehicle(String name, double maxSpeed, double acceleration, double handling) {
        this.name = name;
        this.maxSpeed = maxSpeed;
        this.acceleration = acceleration;
        this.handling = handling;
        this.currentLap = 1;
        this.currentCheckpointIndex = 0;
    }

    public abstract void onCollision();
    public abstract String getSpecialEffect();

    public void resetPosition(double startX, double startY, double startHeading) {
        this.x = startX;
        this.y = startY;
        this.heading = startHeading;
        this.speed = 0;
        this.currentLap = 1;
        this.currentCheckpointIndex = 0;
        this.finished = false;
        this.finishTime = 0;
        this.boostTimer = 0;
        this.oilSpillTimer = 0;
        this.controlLossTimer = 0;
        this.hitSlowTimer = 0;
        this.offTrack = false;
        this.objectCooldowns.clear();
        this.previousOverlappingObstacles.clear();
        this.currentOverlappingObstacles.clear();
    }

    public void update(double dt, boolean accel, boolean brake, boolean left, boolean right) {
        updateTimers(dt);

        if (oilSpillTimer <= 0 && controlLossTimer <= 0) {
            double steerDirection = (speed < -5) ? -1.0 : 1.0;
            if (left) heading -= handling * steerDirection * dt;
            if (right) heading += handling * steerDirection * dt;
        } else if (oilSpillTimer > 0) {
            heading += oilDriftSign * 360.0 * dt;
        } else if (controlLossTimer > 0) {
            heading += 95.0 * dt;
        }

        double effectiveMaxSpeed = maxSpeed;
        if (boostTimer > 0) effectiveMaxSpeed *= 1.45;
        if (offTrack) effectiveMaxSpeed *= 0.48;
        if (hitSlowTimer > 0) effectiveMaxSpeed *= 0.42;

        double effectiveAccel = (boostTimer > 0) ? acceleration * 1.5 : acceleration;
        if (hitSlowTimer > 0) effectiveAccel *= 0.40;

        if (oilSpillTimer > 0) {
            double slipDrag = 20.0;
            if (speed > 0) speed = Math.max(0, speed - slipDrag * dt);
            else if (speed < 0) speed = Math.min(0, speed + slipDrag * dt);
        } else if (accel) {
            speed += effectiveAccel * dt;
        } else if (brake) {
            speed -= effectiveAccel * 1.25 * dt;
        } else {
            double drag = offTrack ? 220.0 : 110.0;
            if (speed > 0) speed = Math.max(0, speed - drag * dt);
            else if (speed < 0) speed = Math.min(0, speed + drag * dt);
        }

        double maxReverse = -maxSpeed * 0.35;
        if (speed > effectiveMaxSpeed) {
            speed = Math.max(effectiveMaxSpeed, speed - 260.0 * dt);
        } else if (speed < maxReverse) {
            speed = maxReverse;
        }

        double moveAngleDeg = (oilSpillTimer > 0) ? slideHeading : heading;
        double rad = Math.toRadians(moveAngleDeg);
        x += Math.cos(rad) * speed * dt;
        y += Math.sin(rad) * speed * dt;
    }

    private void updateTimers(double dt) {
        if (boostTimer > 0) boostTimer = Math.max(0, boostTimer - dt);
        if (oilSpillTimer > 0) oilSpillTimer = Math.max(0, oilSpillTimer - dt);
        if (controlLossTimer > 0) controlLossTimer = Math.max(0, controlLossTimer - dt);
        if (hitSlowTimer > 0) hitSlowTimer = Math.max(0, hitSlowTimer - dt);

        Iterator<Map.Entry<TrackObject, Double>> it = objectCooldowns.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<TrackObject, Double> entry = it.next();
            double remaining = entry.getValue() - dt;
            if (remaining <= 0) it.remove();
            else entry.setValue(remaining);
        }
    }

    public void beginObstacleCheck() {
        currentOverlappingObstacles.clear();
    }

    public boolean wasOverlappingObstacle(Obstacle obstacle) {
        return previousOverlappingObstacles.contains(obstacle);
    }

    public void recordOverlappingObstacle(Obstacle obstacle) {
        currentOverlappingObstacles.add(obstacle);
    }

    public void endObstacleCheck() {
        previousOverlappingObstacles.clear();
        previousOverlappingObstacles.addAll(currentOverlappingObstacles);
    }

    public void activateBoost(double durationSeconds) {
        this.boostTimer = durationSeconds;
        double boostedTarget = maxSpeed * 1.3;
        if (this.speed < boostedTarget) {
            this.speed = Math.min(maxSpeed * 1.45, Math.max(this.speed + 90, maxSpeed * 1.15));
        }
    }

    public void triggerOilSpill(double durationSeconds) {
        this.oilSpillTimer = durationSeconds;
        this.slideHeading = this.heading;
        this.oilDriftSign = Math.random() < 0.5 ? 1.0 : -1.0;
    }

    public void triggerControlLoss(double durationSeconds) {
        this.controlLossTimer = durationSeconds;
    }

    public void triggerHitSlowdown(double durationSeconds) {
        this.boostTimer = 0;
        this.hitSlowTimer = Math.max(this.hitSlowTimer, durationSeconds);
    }

    public boolean isOnCooldown(TrackObject obj) {
        return objectCooldowns.containsKey(obj);
    }

    public void setCooldown(TrackObject obj, double seconds) {
        objectCooldowns.put(obj, seconds);
    }

    public Hitbox getHitbox() {
        double size = 26;
        return new Hitbox(x - size / 2.0, y - size / 2.0, size, size);
    }

    public String getName() { return name; }
    public double getMaxSpeed() { return maxSpeed; }
    public double getAcceleration() { return acceleration; }
    public double getHandling() { return handling; }

    public double getX() { return x; }
    public void setX(double x) { this.x = x; }

    public double getY() { return y; }
    public void setY(double y) { this.y = y; }

    public double getHeading() { return heading; }
    public void setHeading(double heading) { this.heading = heading; }

    public double getSpeed() { return speed; }
    public void setSpeed(double speed) {
        double maxAllowed = maxSpeed * 1.5;
        double minAllowed = -maxSpeed * 0.4;
        this.speed = Math.max(minAllowed, Math.min(maxAllowed, speed));
    }

    public int getCurrentLap() { return currentLap; }
    public void incrementLap() { this.currentLap++; }

    public int getCurrentCheckpointIndex() { return currentCheckpointIndex; }
    public void setCurrentCheckpointIndex(int idx) {
        if (idx >= 0) this.currentCheckpointIndex = idx;
    }

    public boolean isFinished() { return finished; }
    public void markFinished(double finishTime) {
        this.finished = true;
        this.finishTime = finishTime;
    }
    public double getFinishTime() { return finishTime; }

    public boolean isBoosted() { return boostTimer > 0; }
    public boolean isOnOilSpill() { return oilSpillTimer > 0; }
    public boolean isSpinningOut() { return oilSpillTimer > 0 || controlLossTimer > 0; }
    public boolean isSlowedByObstacle() { return hitSlowTimer > 0; }
    public void setOffTrack(boolean offTrack) { this.offTrack = offTrack; }
    public boolean isOffTrack() { return offTrack; }
}