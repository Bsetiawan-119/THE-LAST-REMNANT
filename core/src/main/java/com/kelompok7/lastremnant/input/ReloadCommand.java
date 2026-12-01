package com.kelompok7.lastremnant.input;

import com.kelompok7.lastremnant.entity.Player;

public final class ReloadCommand implements Command {
    public static final ReloadCommand INSTANCE = new ReloadCommand();

    private ReloadCommand() {
    }

    @Override
    public void execute(Player player) {
        player.requestReload();
    }

    @Override
    public String toString() {
        return "ReloadCommand";
    }
}
