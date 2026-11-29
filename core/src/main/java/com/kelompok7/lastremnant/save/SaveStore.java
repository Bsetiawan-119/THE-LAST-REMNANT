package com.kelompok7.lastremnant.save;

// Tempat membaca dan menulis SaveData.
public interface SaveStore {

    void save(SaveSlot slot, SaveData data);

    SaveData load(SaveSlot slot);

    boolean exists(SaveSlot slot);

    void delete(SaveSlot slot);

    // Cek apakah ada simpanan apa pun.
    default boolean hasAnySave() {
        return exists(SaveSlot.AUTO) || exists(SaveSlot.MANUAL);
    }

    // Ambil simpanan paling baru untuk tombol LANJUTKAN.
    default SaveData loadLatest() {
        SaveData auto = load(SaveSlot.AUTO);
        SaveData manual = load(SaveSlot.MANUAL);
        if (auto == null) return manual;
        if (manual == null) return auto;
        return manual.savedAt >= auto.savedAt ? manual : auto;
    }

    // Hapus semua simpanan saat MULAI BARU.
    default void clearAll() {
        for (SaveSlot slot : SaveSlot.values()) delete(slot);
    }
}
