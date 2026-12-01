package com.kelompok7.lastremnant.combat;

public interface InventoryListener {
    default void onActiveWeaponChanged(Weapon weapon, int slot) {
    }

    default void onSlotsChanged(Inventory inventory) {
    }

    default void onAmmoChanged(Weapon weapon) {
    }
}
