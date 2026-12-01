package com.kelompok7.lastremnant.combat;

public final class PickupResult {
    public enum Type {
        STORED,

        MERGED,

        SWAPPED,

        REJECTED
    }

    private final Type type;
    private final Weapon dropped;

    private PickupResult(Type type, Weapon dropped) {
        this.type = type;
        this.dropped = dropped;
    }

    static PickupResult stored() {
        return new PickupResult(Type.STORED, null);
    }

    static PickupResult merged() {
        return new PickupResult(Type.MERGED, null);
    }

    static PickupResult swapped(Weapon dropped) {
        return new PickupResult(Type.SWAPPED, dropped);
    }

    static PickupResult rejected() {
        return new PickupResult(Type.REJECTED, null);
    }

    public Type getType() {
        return type;
    }

    public Weapon getDropped() {
        return dropped;
    }

    public boolean isTaken() {
        return type != Type.REJECTED;
    }
}
