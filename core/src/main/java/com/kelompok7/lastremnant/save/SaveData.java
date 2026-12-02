package com.kelompok7.lastremnant.save;

import java.util.ArrayList;

// iwan: [CHECKPOINT] isi file simpanan: peta, posisi MC, flag cerita, jurnal, amulet, senjata
public class SaveData {
    public static final int CURRENT_VERSION = 1;

    public int version = CURRENT_VERSION;
    public long savedAt;

    public String mapPath;
    // iwan: [CHECKPOINT] true = simpanan awal stage (MC muncul di titik awal), false = checkpoint (MC muncul di posisi tersimpan)
    public boolean stageStart;
    public float x;
    public float y;
    public String facing;

    public ArrayList<String> flags = new ArrayList<>();
    public String objective = "";

    public boolean deviceActive;
    public ArrayList<String> scannedEchoes = new ArrayList<>();
    public ArrayList<String> amulets = new ArrayList<>();
    public ArrayList<JournalSave> journal = new ArrayList<>();

    public ArrayList<WeaponSave> weapons = new ArrayList<>();
    public String activeWeaponId;
    // [W5 Iqbal] sisa rompi pelindung (0 kalau simpanan lama)
    public int armor;

    public SaveData() {
    }

    public static class JournalSave {
        public String id;
        public String category;
        public String title;
        public String body;

        public JournalSave() {
        }
    }

    public static class WeaponSave {
        public String id;
        public int loaded = -1;
        public int reserve;

        public WeaponSave() {
        }
    }
}
