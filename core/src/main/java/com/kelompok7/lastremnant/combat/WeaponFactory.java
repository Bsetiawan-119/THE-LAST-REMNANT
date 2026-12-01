package com.kelompok7.lastremnant.combat;

public final class WeaponFactory {
    private WeaponFactory() {
    }

    public static Weapon create(String weaponId, int ammo, int reserve) {
        if (weaponId == null) throw new IllegalArgumentException("weaponId null");
        switch (weaponId) {
            case Knife.ID:
                return new Knife();
            case Pistol.ID: {
                Pistol p = new Pistol();
                int loaded = ammo < 0 ? p.getMagazineSize() : Math.min(ammo, p.getMagazineSize());
                return new Pistol(loaded, Math.max(0, reserve));
            }
            default:
                throw new IllegalArgumentException("Senjata tidak dikenal: " + weaponId);
        }
    }

    public static boolean isKnown(String weaponId) {
        return Knife.ID.equals(weaponId) || Pistol.ID.equals(weaponId);
    }
}
