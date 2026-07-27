package com.unti.generator;

public final class Point2 {
    public final double x;
    public final double y;

    public Point2(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double hypot() {
        return Math.hypot(x, y);
    }
}
