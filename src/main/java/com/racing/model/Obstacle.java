package com.racing.model;

public class Obstacle extends TrackObject {

    public enum ObstacleType {
        CONE("Cone"),
        ROCK("Rock"),
        BARREL("Barrel");

        private final String label;

        ObstacleType(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }

        public static ObstacleType fromLabel(String label) {
            for (ObstacleType type : values()) {
                if (type.label.equalsIgnoreCase(label)) {
                    return type;
                }
            }
            return BARREL;
        }
    }

    private final ObstacleType type;
    private double hitFlashTimer = 0;

    public Obstacle(double x, double y, double size, ObstacleType type) {
        super(x, y, size, size);
        this.type = type;
    }

    public Obstacle(double x, double y, double size, String label) {
        this(x, y, size, ObstacleType.fromLabel(label));
    }

    @Override
    public void applyEffect(Vehicle vehicle) {
        if (!vehicle.wasOverlappingObstacle(this) && !vehicle.isOnCooldown(this)) {
            vehicle.onCollision();
            vehicle.setCooldown(this, 0.75);
            this.hitFlashTimer = 0.25;
        }
        vehicle.recordOverlappingObstacle(this);
    }

    public void update(double dt) {
        if (hitFlashTimer > 0) {
            hitFlashTimer = Math.max(0, hitFlashTimer - dt);
        }
    }

    public void reset() {
        hitFlashTimer = 0;
    }

    public boolean isRecentlyHit() {
        return hitFlashTimer > 0;
    }

    public ObstacleType getType() {
        return type;
    }

    public String getLabel() {
        return type.getLabel();
    }
}