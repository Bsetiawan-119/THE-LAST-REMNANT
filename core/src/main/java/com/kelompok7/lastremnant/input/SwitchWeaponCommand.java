package com.kelompok7.lastremnant.input;

import com.kelompok7.lastremnant.entity.Player;

public final class SwitchWeaponCommand implements Command {
    private static final int NEXT = -1;

    public static final SwitchWeaponCommand NEXT_WEAPON = new SwitchWeaponCommand(NEXT);

    private final int slot;

    private SwitchWeaponCommand(int slot) {
        this.slot = slot;
    }

    public static SwitchWeaponCommand toSlot(int slot) {
        if (slot < 0) throw new IllegalArgumentException("slot tidak boleh negatif");
        return new SwitchWeaponCommand(slot);
    }

    @Override
    public void execute(Player player) {
        if (slot == NEXT) {
            player.requestNextWeapon();
        } else {
            player.requestSelectSlot(slot);
        }
    }

    @Override
    public String toString() {
        return slot == NEXT ? "SwitchWeaponCommand(next)" : "SwitchWeaponCommand(" + slot + ")";
    }
}
