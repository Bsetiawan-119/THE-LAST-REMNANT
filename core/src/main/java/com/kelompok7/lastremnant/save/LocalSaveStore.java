package com.kelompok7.lastremnant.save;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;
import com.badlogic.gdx.utils.SerializationException;

// Simpan SaveData sebagai file JSON di folder saves/.
public class LocalSaveStore implements SaveStore {

    private static final String DIR = "saves/";

    private final Json json = new Json();

    public LocalSaveStore() {
        json.setOutputType(JsonWriter.OutputType.json);
        json.setUsePrototypes(false);
        json.setIgnoreUnknownFields(true);
        json.setElementType(SaveData.class, "flags", String.class);
        json.setElementType(SaveData.class, "scannedEchoes", String.class);
        json.setElementType(SaveData.class, "amulets", String.class);
        json.setElementType(SaveData.class, "journal", SaveData.JournalSave.class);
        json.setElementType(SaveData.class, "weapons", SaveData.WeaponSave.class);
    }

    // Tulis ke file sementara dulu supaya file lama tidak rusak.
    @Override
    public void save(SaveSlot slot, SaveData data) {
        FileHandle tmp = Gdx.files.local(DIR + slot.fileName + ".tmp");
        tmp.writeString(json.prettyPrint(data), false, "UTF-8");
        tmp.moveTo(file(slot));
    }

    // Baca file simpanan, kembalikan null bila kosong atau rusak.
    @Override
    public SaveData load(SaveSlot slot) {
        FileHandle f = file(slot);
        if (!f.exists()) return null;
        try {
            SaveData data = json.fromJson(SaveData.class, f.readString("UTF-8"));
            return data != null && data.mapPath != null ? data : null;
        } catch (SerializationException e) {
            Gdx.app.error("LocalSaveStore", "File simpanan rusak: " + f.path(), e);
            return null;
        }
    }

    @Override
    public boolean exists(SaveSlot slot) {
        return file(slot).exists();
    }

    @Override
    public void delete(SaveSlot slot) {
        FileHandle f = file(slot);
        if (f.exists()) f.delete();
    }

    private FileHandle file(SaveSlot slot) {
        return Gdx.files.local(DIR + slot.fileName);
    }
}
