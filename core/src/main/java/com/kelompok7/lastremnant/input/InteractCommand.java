package com.kelompok7.lastremnant.input;

import com.kelompok7.lastremnant.entity.Player;

public final class InteractCommand implements Command {
    public static final InteractCommand INSTANCE = new InteractCommand();

    private InteractCommand() {
    }

    @Override
    public void execute(Player player) {
        // iwan: [INTERAKSI] tandai bahwa pemain ingin berinteraksi frame ini
        player.requestInteract();
    }

    @Override
    public String toString() {
        return "InteractCommand";
    }
}
