package com.kelompok7.lastremnant.save;

// Slot simpanan: AUTO untuk checkpoint stage, MANUAL untuk F5.
public enum SaveSlot {
    AUTO("checkpoint.json"),
    MANUAL("manual.json");

    public final String fileName;

    SaveSlot(String fileName) {
        this.fileName = fileName;
    }
}
