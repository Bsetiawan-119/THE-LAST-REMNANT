package com.kelompok7.lastremnant.input;

import com.kelompok7.lastremnant.entity.Player;

public final class DropCommand implements Command {
    public static final DropCommand INSTANCE = new DropCommand();

    private DropCommand() {
    }

    @Override
    public void execute(Player player) {
        player.requestDrop();
    }

    @Override
    public String toString() {
        return "DropCommand";
    }
}
