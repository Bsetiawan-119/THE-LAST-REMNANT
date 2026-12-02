package com.kelompok7.lastremnant.combat;

import com.kelompok7.lastremnant.util.Constants;

public class Pistol extends RangedWeapon {
    public static final String ID = "pistol";

    public Pistol() {
        this(Constants.PISTOL_MAGAZINE, 0);
    }

    public Pistol(int loaded, int reserve) {
        super(ID, "Pistol", "weapon_pistol", Constants.PISTOL_DAMAGE, Constants.PISTOL_COOLDOWN,
                Constants.PISTOL_MAGAZINE, Constants.PISTOL_RELOAD_TIME,
                Constants.BULLET_SPEED, Constants.BULLET_RANGE, loaded, reserve);
    }

    static int magazine() {
        return Constants.PISTOL_MAGAZINE;
    }
}
