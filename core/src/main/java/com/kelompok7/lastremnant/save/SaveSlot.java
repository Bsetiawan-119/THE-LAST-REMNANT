package com.kelompok7.lastremnant.save;

public enum SaveSlot {
    // iwan: [CHECKPOINT] slot AUTO = checkpoint otomatis (dipakai saat mati), MANUAL = simpan manual F5
    AUTO("checkpoint.json"),
    MANUAL("manual.json");

    public final String fileName;

    SaveSlot(String fileName) {
        this.fileName = fileName;
    }
}
