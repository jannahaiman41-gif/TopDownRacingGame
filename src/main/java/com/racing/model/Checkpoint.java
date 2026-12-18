package com.racing.model;

public class Checkpoint {
    private final int index;
    private final Hitbox hitbox;

    public Checkpoint(int index, double x, double y, double width, double height) {
        this.index = index;
        this.hitbox = new Hitbox(x, y, width, height);
    }

    public int getIndex() { return index; }
    public Hitbox getHitbox() { return hitbox; }
}