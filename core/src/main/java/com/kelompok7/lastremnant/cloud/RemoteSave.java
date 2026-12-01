package com.kelompok7.lastremnant.cloud;

public final class RemoteSave {

    public final String slot;
    public final String data;
    public final long savedAt;

    public RemoteSave(String slot, String data, long savedAt) {
        this.slot = slot;
        this.data = data;
        this.savedAt = savedAt;
    }
}
