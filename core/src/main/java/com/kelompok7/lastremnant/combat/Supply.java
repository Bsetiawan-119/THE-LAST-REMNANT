package com.kelompok7.lastremnant.combat;

import com.kelompok7.lastremnant.entity.Player;

// [W5 Iqbal] perlengkapan di lantai: rompi, P3K, kotak peluru
public enum Supply {
    ARMOR("armor", "Rompi", 3),
    MEDKIT("medkit", "Kotak P3K", 3),
    AMMO_PISTOL("ammo_pistol", "Peluru pistol", 6),
    AMMO_SHOTGUN("ammo_shotgun", "Peluru senapan", 4);

    private final String id;
    private final String displayName;
    private final int defaultAmount;

    Supply(String id, String displayName, int defaultAmount) {
        this.id = id;
        this.displayName = displayName;
        this.defaultAmount = defaultAmount;
    }

    public static Supply fromId(String id) {
        if (id == null) return null;
        for (Supply s : values()) {
            if (s.id.equals(id.trim())) return s;
        }
        return null;
    }

    public static boolean isKnown(String id) {
        return fromId(id) != null;
    }

    /** Pakai perlengkapan ke pemain. Mengembalikan null kalau berhasil, atau alasan kalau ditolak. */
    public String applyTo(Player player, int amount) {
        if (player == null) return "Tidak ada pemain.";
        int n = Math.max(0, amount);
        switch (this) {
            case ARMOR:
                if (player.getHealth().isArmorFull()) return "Rompi masih utuh.";
                player.getHealth().addArmor(n);
                return null;
            case MEDKIT:
                if (player.getHealth().isFull()) return "Darah masih penuh.";
                player.getHealth().heal(n);
                return null;
            case AMMO_PISTOL:
                return addAmmo(player, Pistol.ID, "pistol", n);
            case AMMO_SHOTGUN:
                return addAmmo(player, Shotgun.ID, "senapan", n);
            default:
                return "Tidak bisa dipakai.";
        }
    }

    private static String addAmmo(Player player, String weaponId, String name, int amount) {
        Inventory inv = player.getInventory();
        Weapon w = inv.find(weaponId);
        if (!(w instanceof RangedWeapon)) return "Belum membawa " + name + ".";
        inv.addAmmo((RangedWeapon) w, amount);
        return null;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getSpriteKey() {
        return "supply_" + id;
    }

    public int getDefaultAmount() {
        return defaultAmount;
    }
}
