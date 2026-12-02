package com.kelompok7.lastremnant.combat;

public interface WeaponSystemListener {
    default void onAttack(Attack attack) {
    }

    default void onHit(Damageable target, Attack attack) {
    }

    default void onPickedUp(Weapon weapon, PickupResult result) {
    }

    default void onDropped(Weapon weapon) {
    }

    default void onActionRejected(String reason) {
    }

    // [W5 Iqbal] rompi / P3K / kotak peluru dipakai
    default void onSupplyUsed(SupplyPickup supply) {
    }
}
