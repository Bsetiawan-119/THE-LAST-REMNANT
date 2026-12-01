package com.kelompok7.lastremnant.entity;

public enum Direction {
    DOWN(0, -1),
    LEFT(-1, 0),
    RIGHT(1, 0),
    UP(0, 1);

    public final int dx;
    public final int dy;

    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    public int sheetRow() {
        return ordinal();
    }

    // iwan: [GERAK] ubah arah gerak (x,y) menjadi UP/DOWN/LEFT/RIGHT
    public static Direction fromVector(float x, float y, Direction fallback) {
        if (x == 0f && y == 0f) {
            return fallback;
        }
        if (Math.abs(x) > Math.abs(y)) {
            return x > 0 ? RIGHT : LEFT;
        }
        if (Math.abs(y) > Math.abs(x)) {
            return y > 0 ? UP : DOWN;
        }

        if (fallback.dx != 0 && Math.signum(x) == fallback.dx) return fallback;
        if (fallback.dy != 0 && Math.signum(y) == fallback.dy) return fallback;
        return y > 0 ? UP : DOWN;
    }

    public static Direction parse(String value, Direction fallback) {
        if (value == null) return fallback;
        try {
            return Direction.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }
}
