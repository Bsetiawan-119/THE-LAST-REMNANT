package com.kelompok7.lastremnant.input;

import com.kelompok7.lastremnant.entity.Player;

public final class SwitchWeaponCommand implements Command {
    private static final int NEXT = -1;
    private static final int PREVIOUS = -2;

    public static final SwitchWeaponCommand NEXT_WEAPON = new SwitchWeaponCommand(NEXT);
    // [W5 Iqbal] scroll mouse ke atas
    public static final SwitchWeaponCommand PREVIOUS_WEAPON = new SwitchWeaponCommand(PREVIOUS);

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
        } else if (slot == PREVIOUS) {
            player.requestPreviousWeapon();
        } else {
            player.requestSelectSlot(slot);
        }
    }

    @Override
    public String toString() {
        if (slot == NEXT) return "SwitchWeaponCommand(next)";
        if (slot == PREVIOUS) return "SwitchWeaponCommand(previous)";
        return "SwitchWeaponCommand(" + slot + ")";
    }
}
