package com.kelompok7.lastremnant.combat;

import com.kelompok7.lastremnant.util.Constants;

// [W5 Iqbal] linggis: jangkauan sedikit lebih jauh dari pisau
public class Crowbar extends MeleeWeapon {
    public static final String ID = "crowbar";

    public Crowbar() {
        super(ID, "Linggis", "weapon_crowbar", Constants.CROWBAR_DAMAGE, Constants.CROWBAR_COOLDOWN,
                Constants.CROWBAR_REACH, 16f);
    }
}
