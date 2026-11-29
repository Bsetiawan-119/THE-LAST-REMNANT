package com.kelompok7.lastremnant.save;

import java.util.ArrayList;

// Isi satu file simpanan: lokasi, cerita, jurnal, dan senjata.
public class SaveData {

    public static final int CURRENT_VERSION = 1;

    public int version = CURRENT_VERSION;
    public long savedAt;

    public String mapPath;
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

    public SaveData() {
    }

    // Satu entri jurnal yang disimpan.
    public static class JournalSave {
        public String id;
        public String category;
        public String title;
        public String body;

        public JournalSave() {
        }
    }

    // Satu senjata pungutan beserta pelurunya.
    public static class WeaponSave {
        public String id;
        public int loaded = -1;
        public int reserve;

        public WeaponSave() {
        }
    }
}
