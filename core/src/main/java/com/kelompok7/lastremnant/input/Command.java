package com.kelompok7.lastremnant.input;

import com.kelompok7.lastremnant.entity.Player;

@FunctionalInterface
public interface Command {
    void execute(Player player);
}
