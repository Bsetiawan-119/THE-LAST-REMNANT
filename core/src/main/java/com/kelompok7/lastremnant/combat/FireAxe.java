package com.kelompok7.lastremnant.combat;

import com.kelompok7.lastremnant.util.Constants;

// [W5 Iqbal] kapak pemadam: lambat tapi sakit
public class FireAxe extends MeleeWeapon {
    public static final String ID = "axe";

    public FireAxe() {
        super(ID, "Kapak", "weapon_axe", Constants.AXE_DAMAGE, Constants.AXE_COOLDOWN,
                Constants.AXE_REACH, 18f);
    }
}
