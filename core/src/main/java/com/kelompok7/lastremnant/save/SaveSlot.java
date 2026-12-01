package com.kelompok7.lastremnant.save;

public enum SaveSlot {
    AUTO("checkpoint.json"),
    MANUAL("manual.json");

    public final String fileName;

    SaveSlot(String fileName) {
        this.fileName = fileName;
    }
}
