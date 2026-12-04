package com.kelompok7.lastremnant.combat;

import com.kelompok7.lastremnant.util.Constants;

// [W5 Iqbal] senapan: satu tembakan = beberapa peluru menyebar
public class Shotgun extends RangedWeapon {
    public static final String ID = "shotgun";

    public Shotgun() {
        this(Constants.SHOTGUN_MAGAZINE, 0);
    }

    public Shotgun(int loaded, int reserve) {
        super(ID, "Senapan", "weapon_shotgun", Constants.SHOTGUN_DAMAGE, Constants.SHOTGUN_COOLDOWN,
                Constants.SHOTGUN_MAGAZINE, Constants.SHOTGUN_RELOAD_TIME,
                Constants.SHOTGUN_SPEED, Constants.SHOTGUN_RANGE, loaded, reserve);
    }

    @Override
    public int getPellets() {
        return Constants.SHOTGUN_PELLETS;
    }

    @Override
    public float getSpread() {
        return Constants.SHOTGUN_SPREAD;
    }
}
