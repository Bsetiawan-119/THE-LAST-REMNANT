package com.kelompok7.lastremnant.profile;

// iwan: [COSTUM] daftar kostum Zentra. Mau tambah kostum? tambah baris di sini,
//                lalu gambar asetnya di tools/generate_costume_assets.py dan daftarkan di GameAssets.
// Kostum Zentra yang bisa dipilih di layar Profil.
// Aset dibuat oleh tools/generate_costume_assets.py.
public enum Costume {
    DEFAULT("default", "Kurir Kota",
            "Seragam kurir teal dan tas paket.",
            "zentra", "portrait_zentra", "pp_default"),
    HOODIE("hoodie", "Hoodie Malam",
            "Hoodie gelap bergaris neon dan sepatu putih.",
            "zentra_hoodie", "portrait_zentra_hoodie", "pp_hoodie"),
    KALPA("kalpa", "Jubah Kalpataru",
            "Jubah hijau bertudung dengan mahkota daun.",
            "zentra_kalpa", "portrait_zentra_kalpa", "pp_kalpa");

    public final String id;
    public final String displayName;
    public final String description;
    // kunci sprite sheet (16x24, 4 arah x 4 frame)
    public final String spriteKey;
    // kunci potret dialog 32x32
    public final String portraitKey;
    // kunci foto profil bulat 36x36
    public final String avatarKey;

    Costume(String id, String displayName, String description, String spriteKey, String portraitKey, String avatarKey) {
        this.id = id;
        this.displayName = displayName;
        this.description = description;
        this.spriteKey = spriteKey;
        this.portraitKey = portraitKey;
        this.avatarKey = avatarKey;
    }

    public static Costume fromId(String id) {
        if (id != null) {
            for (Costume c : values()) {
                if (c.id.equals(id)) return c;
            }
        }
        return DEFAULT;
    }
}