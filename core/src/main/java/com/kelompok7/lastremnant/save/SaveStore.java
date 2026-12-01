package com.kelompok7.lastremnant.save;

// iwan: [CHECKPOINT] kontrak tempat simpan: lokal (LocalSaveStore) atau akun online (CloudSaveStore)
public interface SaveStore {
    void save(SaveSlot slot, SaveData data);

    SaveData load(SaveSlot slot);

    boolean exists(SaveSlot slot);

    void delete(SaveSlot slot);

    default boolean hasAnySave() {
        return exists(SaveSlot.AUTO) || exists(SaveSlot.MANUAL);
    }

    // iwan: [CHECKPOINT] LANJUTKAN di menu memakai simpanan paling baru antara AUTO dan MANUAL
    default SaveData loadLatest() {
        SaveData auto = load(SaveSlot.AUTO);
        SaveData manual = load(SaveSlot.MANUAL);
        if (auto == null) return manual;
        if (manual == null) return auto;
        return manual.savedAt >= auto.savedAt ? manual : auto;
    }

    default void clearAll() {
        for (SaveSlot slot : SaveSlot.values()) delete(slot);
    }
}
