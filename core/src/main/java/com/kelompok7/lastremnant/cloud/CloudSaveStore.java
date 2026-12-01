package com.kelompok7.lastremnant.cloud;

import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;
import com.kelompok7.lastremnant.save.LocalSaveStore;
import com.kelompok7.lastremnant.save.SaveData;
import com.kelompok7.lastremnant.save.SaveSlot;
import com.kelompok7.lastremnant.save.SaveStore;
import java.util.List;
import java.util.function.Consumer;

public class CloudSaveStore implements SaveStore {

    private final AccountService account;
    private final LocalSaveStore local;
    private final Json json = LocalSaveStore.createJson();

    public CloudSaveStore(AccountService account, LocalSaveStore local) {
        this.account = account;
        this.local = local;
        json.setOutputType(JsonWriter.OutputType.json);
    }

    @Override
    // iwan: [CHECKPOINT] simpan ke laptop dulu, lalu kirim salinannya ke akun Supabase
    public void save(SaveSlot slot, SaveData data) {
        local.save(slot, data);
        String text = json.toJson(data);
        long savedAt = data.savedAt;
        account.withFreshSession(new CloudCallback<Session>() {
            @Override public void onSuccess(Session s) {
                account.getClient().upsertSave(s, slot.name(), text, savedAt, new CloudCallback<Void>() {
                    @Override public void onSuccess(Void v) {
                        account.setStatus("Tersimpan ke akun " + s.email);
                    }

                    @Override public void onError(String message) {
                        account.setStatus("Tersimpan di laptop saja: " + message);
                    }
                });
            }

            @Override public void onError(String message) {
                account.setStatus("Tersimpan di laptop saja: " + message);
            }
        });
    }

    @Override
    public SaveData load(SaveSlot slot) {
        return local.load(slot);
    }

    @Override
    public boolean exists(SaveSlot slot) {
        return local.exists(slot);
    }

    @Override
    public void delete(SaveSlot slot) {
        local.delete(slot);
    }

    @Override
    public void clearAll() {
        for (SaveSlot slot : SaveSlot.values()) local.delete(slot);
        account.withFreshSession(new CloudCallback<Session>() {
            @Override public void onSuccess(Session s) {
                account.getClient().deleteSaves(s, new CloudCallback<Void>() {
                    @Override public void onSuccess(Void v) {
                    }

                    @Override public void onError(String message) {
                    }
                });
            }

            @Override public void onError(String message) {
            }
        });
    }

    public void pull(Consumer<String> done) {
        account.withFreshSession(new CloudCallback<Session>() {
            @Override public void onSuccess(Session s) {
                account.getClient().fetchSaves(s, new CloudCallback<List<RemoteSave>>() {
                    @Override public void onSuccess(List<RemoteSave> list) {
                        int n = merge(list);
                        done.accept(n > 0 ? "Simpanan dari akun diunduh." : "Simpanan sudah yang terbaru.");
                    }

                    @Override public void onError(String message) {
                        done.accept("Tidak bisa mengunduh simpanan: " + message);
                    }
                });
            }

            @Override public void onError(String message) {
                done.accept("Tidak bisa mengunduh simpanan: " + message);
            }
        });
    }

    int merge(List<RemoteSave> list) {
        int updated = 0;
        for (RemoteSave r : list) {
            SaveSlot slot = slotOf(r.slot);
            if (slot == null || r.data == null || r.data.isEmpty()) continue;
            SaveData remote;
            try {
                remote = json.fromJson(SaveData.class, r.data);
            } catch (RuntimeException e) {
                continue;
            }
            if (remote == null || remote.mapPath == null) continue;
            SaveData mine = local.load(slot);
            if (shouldTakeRemote(mine == null ? -1L : mine.savedAt, remote.savedAt)) {
                local.save(slot, remote);
                updated++;
            }
        }
        return updated;
    }

    public static boolean shouldTakeRemote(long localSavedAt, long remoteSavedAt) {
        return remoteSavedAt > localSavedAt;
    }

    static SaveSlot slotOf(String name) {
        for (SaveSlot s : SaveSlot.values()) if (s.name().equals(name)) return s;
        return null;
    }
}
