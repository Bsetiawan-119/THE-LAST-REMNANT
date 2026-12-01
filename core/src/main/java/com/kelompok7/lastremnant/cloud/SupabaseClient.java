package com.kelompok7.lastremnant.cloud;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;

public class SupabaseClient {

    private static final Duration TIMEOUT = Duration.ofSeconds(12);

    private final SupabaseConfig config;
    private final Executor callbackThread;
    private final HttpClient http;

    public SupabaseClient(SupabaseConfig config, Executor callbackThread) {
        this.config = config;
        this.callbackThread = callbackThread;
        this.http = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
    }

    public boolean isEnabled() {
        return config.isEnabled();
    }

    public void signUp(String email, String password, CloudCallback<Session> cb) {
        String body = JsonText.object("email", JsonText.quote(email), "password", JsonText.quote(password));
        send(authRequest("/auth/v1/signup", body), (code, text) -> {
            JsonValue v = parse(text);
            if (code >= 300) return fail(cb, errorMessage(v, code));
            if (v == null || !v.has("access_token")) {
                return fail(cb, "Akun dibuat. Buka email kamu dan klik link konfirmasi, lalu tekan MASUK.");
            }
            return ok(cb, toSession(v, email));
        }, cb);
    }

    public void signIn(String email, String password, CloudCallback<Session> cb) {
        String body = JsonText.object("email", JsonText.quote(email), "password", JsonText.quote(password));
        send(authRequest("/auth/v1/token?grant_type=password", body), (code, text) -> {
            JsonValue v = parse(text);
            if (code >= 300 || v == null || !v.has("access_token")) return fail(cb, errorMessage(v, code));
            return ok(cb, toSession(v, email));
        }, cb);
    }

    public void refresh(Session old, CloudCallback<Session> cb) {
        String body = JsonText.object("refresh_token", JsonText.quote(old.refreshToken));
        send(authRequest("/auth/v1/token?grant_type=refresh_token", body), (code, text) -> {
            JsonValue v = parse(text);
            if (code >= 300 || v == null || !v.has("access_token")) return fail(cb, errorMessage(v, code));
            return ok(cb, toSession(v, old.email));
        }, cb);
    }

    public void upsertSave(Session s, String slot, String data, long savedAt, CloudCallback<Void> cb) {
        String body = "[" + JsonText.object("user_id", JsonText.quote(s.userId), "slot", JsonText.quote(slot),
                "data", JsonText.quote(data), "saved_at", Long.toString(savedAt)) + "]";
        HttpRequest req = restRequest(s, "/rest/v1/saves?on_conflict=user_id,slot")
                .header("Prefer", "resolution=merge-duplicates,return=minimal")
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();
        send(req, (code, text) -> code >= 300 ? fail(cb, errorMessage(parse(text), code)) : ok(cb, null), cb);
    }

    public void fetchSaves(Session s, CloudCallback<List<RemoteSave>> cb) {
        HttpRequest req = restRequest(s, "/rest/v1/saves?select=slot,data,saved_at&user_id=eq." + enc(s.userId))
                .GET().build();
        send(req, (code, text) -> {
            if (code >= 300) return fail(cb, errorMessage(parse(text), code));
            List<RemoteSave> list = new ArrayList<>();
            JsonValue arr = parse(text);
            if (arr != null) {
                for (JsonValue r = arr.child; r != null; r = r.next) {
                    list.add(new RemoteSave(r.getString("slot", ""), r.getString("data", ""), r.getLong("saved_at", 0L)));
                }
            }
            return ok(cb, list);
        }, cb);
    }

    public void deleteSaves(Session s, CloudCallback<Void> cb) {
        HttpRequest req = restRequest(s, "/rest/v1/saves?user_id=eq." + enc(s.userId)).DELETE().build();
        send(req, (code, text) -> code >= 300 ? fail(cb, errorMessage(parse(text), code)) : ok(cb, null), cb);
    }

    private HttpRequest authRequest(String path, String body) {
        return HttpRequest.newBuilder(URI.create(config.url + path))
                .timeout(TIMEOUT)
                .header("apikey", config.anonKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();
    }

    private HttpRequest.Builder restRequest(Session s, String path) {
        return HttpRequest.newBuilder(URI.create(config.url + path))
                .timeout(TIMEOUT)
                .header("apikey", config.anonKey)
                .header("Authorization", "Bearer " + s.accessToken)
                .header("Content-Type", "application/json");
    }

    private interface Handler {
        Runnable handle(int code, String body);
    }

    private <T> void send(HttpRequest req, Handler handler, CloudCallback<T> cb) {
        if (!isEnabled()) {
            callbackThread.execute(() -> cb.onError("Supabase belum diatur (assets/data/supabase.json)."));
            return;
        }
        http.sendAsync(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
                .whenComplete((res, err) -> {
                    Runnable r;
                    if (err != null || res == null) {
                        r = () -> cb.onError("Tidak bisa terhubung ke server. Cek internet.");
                    } else {
                        try {
                            r = handler.handle(res.statusCode(), res.body());
                        } catch (RuntimeException e) {
                            r = () -> cb.onError("Jawaban server tidak dikenali.");
                        }
                    }
                    callbackThread.execute(r);
                });
    }

    private static <T> Runnable ok(CloudCallback<T> cb, T value) {
        return () -> cb.onSuccess(value);
    }

    private static <T> Runnable fail(CloudCallback<T> cb, String message) {
        return () -> cb.onError(message);
    }

    static JsonValue parse(String text) {
        if (text == null || text.trim().isEmpty()) return null;
        try {
            return new JsonReader().parse(text);
        } catch (RuntimeException e) {
            return null;
        }
    }

    static Session toSession(JsonValue v, String fallbackEmail) {
        JsonValue user = v.get("user");
        String id = user != null ? user.getString("id", null) : null;
        String email = user != null ? user.getString("email", fallbackEmail) : fallbackEmail;
        long expires = System.currentTimeMillis() + v.getLong("expires_in", 3600L) * 1000L;
        return new Session(id, email, v.getString("access_token", null), v.getString("refresh_token", null), expires);
    }

    static String errorMessage(JsonValue v, int code) {
        String raw = null;
        if (v != null) {
            for (String key : new String[]{"msg", "error_description", "message", "error"}) {
                if (v.has(key) && v.get(key).isString()) {
                    raw = v.getString(key);
                    break;
                }
            }
        }
        return translate(raw, code);
    }

    static String translate(String raw, int code) {
        String r = raw == null ? "" : raw.toLowerCase();
        if (r.contains("invalid login")) return "Email atau kata sandi salah.";
        if (r.contains("already registered") || r.contains("already exists")) return "Email sudah terdaftar. Tekan MASUK.";
        if (r.contains("not confirmed")) return "Email belum dikonfirmasi. Cek kotak masuk email kamu.";
        if (r.contains("password") && r.contains("6")) return "Kata sandi minimal 6 karakter.";
        if (r.contains("invalid") && r.contains("email")) return "Format email tidak valid.";
        if (r.contains("rate limit") || code == 429) return "Terlalu sering mencoba. Tunggu sebentar.";
        if (r.contains("relation") && r.contains("does not exist")) return "Tabel 'saves' belum dibuat di Supabase.";
        if (r.contains("jwt") || code == 401) return "Sesi login habis. Silakan masuk lagi.";
        if (raw != null && !raw.isEmpty()) return raw;
        return "Gagal (kode " + code + ").";
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
