package com.kelompok7.lastremnant.combat;

import com.kelompok7.lastremnant.util.Constants;

public class Knife extends MeleeWeapon {
    public static final String ID = "knife";

    public Knife() {
        super(ID, "Pisau", "weapon_knife", Constants.KNIFE_DAMAGE, Constants.KNIFE_COOLDOWN,
                Constants.KNIFE_REACH, 14f);
    }

    @Override
    public boolean isDroppable() {
        return false;
    }
}
