package com.kelompok7.lastremnant.input;

import com.kelompok7.lastremnant.entity.Player;

public final class PickupCommand implements Command {
    public static final PickupCommand INSTANCE = new PickupCommand();

    private PickupCommand() {
    }

    @Override
    public void execute(Player player) {
        player.requestPickup();
    }

    @Override
    public String toString() {
        return "PickupCommand";
    }
}
