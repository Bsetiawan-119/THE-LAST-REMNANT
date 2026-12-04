package com.kelompok7.lastremnant.save;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;
import com.badlogic.gdx.utils.SerializationException;

public class LocalSaveStore implements SaveStore {
    private final String dir;

    private final Json json = createJson();

    public LocalSaveStore() {
        this("saves/");
    }

    public LocalSaveStore(String dir) {
        this.dir = dir.endsWith("/") ? dir : dir + "/";
    }

    public static Json createJson() {
        Json json = new Json();
        json.setOutputType(JsonWriter.OutputType.json);
        json.setUsePrototypes(false);
        json.setIgnoreUnknownFields(true);
        json.setElementType(SaveData.class, "flags", String.class);
        json.setElementType(SaveData.class, "scannedEchoes", String.class);
        json.setElementType(SaveData.class, "amulets", String.class);
        json.setElementType(SaveData.class, "journal", SaveData.JournalSave.class);
        json.setElementType(SaveData.class, "weapons", SaveData.WeaponSave.class);
        return json;
    }

    @Override
    // iwan: [CHECKPOINT] tulis simpanan jadi file JSON di folder saves/ (lewat file .tmp supaya tidak rusak)
    public void save(SaveSlot slot, SaveData data) {
        String text = json.prettyPrint(data);
        if (Gdx.app.getType() == Application.ApplicationType.WebGL) {
            // Di browser, file "local" disimpan di storage browser; tulis langsung tanpa file .tmp.
            file(slot).writeString(text, false, "UTF-8");
            return;
        }
        FileHandle tmp = Gdx.files.local(dir + slot.fileName + ".tmp");
        tmp.writeString(text, false, "UTF-8");
        tmp.moveTo(file(slot));
    }

    @Override
    // iwan: [CHECKPOINT] baca file simpanan; kalau tidak ada atau rusak kembalikan null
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
        return Gdx.files.local(dir + slot.fileName);
    }
}
