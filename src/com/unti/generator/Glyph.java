package com.unti.generator;

import java.awt.Color;

public final class Glyph {
    public String text;
    public double x;
    public double y;
    public float fontSize;
    public Color color;
    public double baseRotDeg;
    public double animDelay;
    public int index;
    public double pathPhase;

    public Glyph(
            String text,
            double x,
            double y,
            float fontSize,
            Color color,
            double baseRotDeg,
            double animDelay,
            int index,
            double pathPhase) {
        this.text = text;
        this.x = x;
        this.y = y;
        this.fontSize = fontSize;
        this.color = color;
        this.baseRotDeg = baseRotDeg;
        this.animDelay = animDelay;
        this.index = index;
        this.pathPhase = pathPhase;
    }
}
