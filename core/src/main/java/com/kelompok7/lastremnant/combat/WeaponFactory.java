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
                int loaded = ammo < 0 ? Pistol.magazine() : Math.min(ammo, Pistol.magazine());
                return new Pistol(loaded, Math.max(0, reserve));
            }
            // [W5 Iqbal] senjata baru di perpustakaan
            case Crowbar.ID:
                return new Crowbar();
            case FireAxe.ID:
                return new FireAxe();
            case Shotgun.ID: {
                Shotgun s = new Shotgun();
                int loaded = ammo < 0 ? s.getMagazineSize() : Math.min(ammo, s.getMagazineSize());
                return new Shotgun(loaded, Math.max(0, reserve));
            }
            default:
                throw new IllegalArgumentException("Senjata tidak dikenal: " + weaponId);
        }
    }

    public static boolean isKnown(String weaponId) {
        return Knife.ID.equals(weaponId) || Pistol.ID.equals(weaponId) || Crowbar.ID.equals(weaponId)
                || FireAxe.ID.equals(weaponId) || Shotgun.ID.equals(weaponId);
    }
}
