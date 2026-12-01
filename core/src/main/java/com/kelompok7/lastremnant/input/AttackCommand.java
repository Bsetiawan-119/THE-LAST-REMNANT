package com.kelompok7.lastremnant.input;

import com.kelompok7.lastremnant.entity.Player;

public final class AttackCommand implements Command {
    public static final AttackCommand INSTANCE = new AttackCommand();

    private AttackCommand() {
    }

    @Override
    public void execute(Player player) {
        player.requestAttack();
    }

    @Override
    public String toString() {
        return "AttackCommand";
    }
}
