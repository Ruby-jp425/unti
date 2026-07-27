package com.unti.generator;

public final class PatternDims {
    public final int family;
    public final int symmetry;
    public final int harmonic;
    public final int densityMode;
    public final int paramA;
    public final int paramB;
    public final int twist;

    public PatternDims(
            int family,
            int symmetry,
            int harmonic,
            int densityMode,
            int paramA,
            int paramB,
            int twist) {
        this.family = family;
        this.symmetry = symmetry;
        this.harmonic = harmonic;
        this.densityMode = densityMode;
        this.paramA = paramA;
        this.paramB = paramB;
        this.twist = twist;
    }
}
