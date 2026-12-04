package com.kelompok7.lastremnant.cloud;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;
import com.kelompok7.lastremnant.save.LocalSaveStore;
import com.kelompok7.lastremnant.save.SaveData;
import com.kelompok7.lastremnant.save.SaveSlot;
import com.kelompok7.lastremnant.save.SaveStore;

public class AccountService {

    public interface Listener {
        void onAccountChanged(AccountService account);
    }

    private static final String SESSION_FILE = "saves/session.json";

    private final SupabaseClient client;
    private final Json json = new Json();
    private final LocalSaveStore offlineStore = new LocalSaveStore();
    private Session session;
    private SaveStore store;
    private Listener listener;
    private String status = "";

    public AccountService(SupabaseClient client) {
        this.client = client;
        json.setOutputType(JsonWriter.OutputType.json);
        json.setIgnoreUnknownFields(true);
        store = offlineStore;
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public boolean isCloudAvailable() {
        return client.isEnabled();
    }

    public boolean isLoggedIn() {
        return session != null && session.isValid();
    }

    public String getEmail() {
        return isLoggedIn() ? session.email : null;
    }

    /** Username yang tampil di pojok kanan atas menu (null kalau belum masuk). */
    public String getUsername() {
        return isLoggedIn() ? session.displayName() : null;
    }

    public SaveStore getSaveStore() {
        return store;
    }

    public String getStatus() {
        return status;
    }

    public void restoreSession(Runnable done) {
        Session saved = readSession();
        if (saved == null || !client.isEnabled()) {
            if (done != null) done.run();
            return;
        }
        status = "Menghubungkan akun...";
        client.refresh(saved, new CloudCallback<Session>() {
            @Override public void onSuccess(Session s) {
                login(s);
                sync(done);
            }

            @Override public void onError(String message) {
                status = "Sesi lama tidak berlaku. Silakan masuk lagi.";
                clearSession();
                if (done != null) done.run();
            }
        });
    }

    public void signIn(String email, String password, CloudCallback<String> cb) {
        client.signIn(email.trim(), password, new CloudCallback<Session>() {
            @Override public void onSuccess(Session s) {
                login(s);
                sync(() -> cb.onSuccess("Berhasil masuk sebagai " + s.displayName() + "."));
            }

            @Override public void onError(String message) {
                cb.onError(message);
            }
        });
    }

    public void signUp(String username, String email, String password, CloudCallback<String> cb) {
        client.signUp(username.trim(), email.trim(), password, new CloudCallback<Session>() {
            @Override public void onSuccess(Session s) {
                login(s);
                sync(() -> cb.onSuccess("Akun dibuat. Selamat datang, " + s.displayName() + "!"));
            }

            @Override public void onError(String message) {
                cb.onError(message);
            }
        });
    }

    public void signOut() {
        clearSession();
        store = offlineStore;
        status = "Keluar dari akun. Main offline.";
        notifyChanged();
    }

    public void sync(Runnable done) {
        if (!(store instanceof CloudSaveStore)) {
            if (done != null) done.run();
            return;
        }
        status = "Menyinkronkan simpanan...";
        notifyChanged();
        ((CloudSaveStore) store).pull(message -> {
            status = message;
            if (!store.hasAnySave() && offlineStore.hasAnySave()) {
                for (SaveSlot slot : SaveSlot.values()) {
                    SaveData data = offlineStore.load(slot);
                    if (data != null) store.save(slot, data);
                }
                status = "Progres di laptop ini dipindahkan ke akun.";
            }
            notifyChanged();
            if (done != null) done.run();
        });
    }

    void withFreshSession(CloudCallback<Session> cb) {
        if (!isLoggedIn()) {
            cb.onError("Belum masuk akun.");
            return;
        }
        if (!session.needsRefresh(System.currentTimeMillis())) {
            cb.onSuccess(session);
            return;
        }
        client.refresh(session, new CloudCallback<Session>() {
            @Override public void onSuccess(Session s) {
                session = s;
                writeSession(s);
                cb.onSuccess(s);
            }

            @Override public void onError(String message) {
                cb.onError(message);
            }
        });
    }

    SupabaseClient getClient() {
        return client;
    }

    void setStatus(String status) {
        this.status = status;
        notifyChanged();
    }

    private void login(Session s) {
        session = s;
        writeSession(s);
        store = new CloudSaveStore(this, new LocalSaveStore("saves/" + safeDir(s.userId) + "/"));
        status = "Masuk sebagai " + s.displayName();
        notifyChanged();
    }

    private void notifyChanged() {
        if (listener != null) listener.onAccountChanged(this);
    }

    private static String safeDir(String id) {
        return id.replaceAll("[^A-Za-z0-9-]", "");
    }

    private Session readSession() {
        try {
            FileHandle f = Gdx.files.local(SESSION_FILE);
            if (!f.exists()) return null;
            Session s = json.fromJson(Session.class, f.readString("UTF-8"));
            return s != null && s.isValid() ? s : null;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private void writeSession(Session s) {
        try {
            Gdx.files.local(SESSION_FILE).writeString(json.toJson(s), false, "UTF-8");
        } catch (RuntimeException e) {
            Gdx.app.error("AccountService", "Gagal menyimpan sesi", e);
        }
    }

    private void clearSession() {
        session = null;
        try {
            FileHandle f = Gdx.files.local(SESSION_FILE);
            if (f.exists()) f.delete();
        } catch (RuntimeException ignored) {
        }
    }
}
