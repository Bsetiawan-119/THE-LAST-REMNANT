package com.kelompok7.lastremnant.combat;

import com.badlogic.gdx.math.Rectangle;

public interface Damageable {
    Rectangle getHurtbox();

    boolean isAlive();

    void takeDamage(int amount, Attack source);
}
