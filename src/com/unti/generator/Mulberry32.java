package com.unti.generator;

public final class Mulberry32 {
    private int t;

    public Mulberry32(long seed) {
        this.t = (int) seed;
    }

    public double next() {
        t = t + 0x6d2b79f5;
        int r = mul(t ^ (t >>> 15), 1 | t);
        r = (r + mul(r ^ (r >>> 7), 61 | r)) ^ r;
        return Integer.toUnsignedLong(r ^ (r >>> 14)) / 4294967296.0;
    }

    private static int mul(int a, int b) {
        return (int) ((a & 0xffffffffL) * (b & 0xffffffffL));
    }
}
