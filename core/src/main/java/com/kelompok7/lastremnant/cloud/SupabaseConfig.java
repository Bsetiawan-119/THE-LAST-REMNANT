package com.kelompok7.lastremnant.cloud;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

public final class SupabaseConfig {

    public final String url;
    public final String anonKey;

    public SupabaseConfig(String url, String anonKey) {
        String u = url == null ? "" : url.trim();
        while (u.endsWith("/")) u = u.substring(0, u.length() - 1);
        this.url = u;
        this.anonKey = anonKey == null ? "" : anonKey.trim();
    }

    public static SupabaseConfig parse(String json) {
        if (json == null || json.trim().isEmpty()) return new SupabaseConfig("", "");
        try {
            JsonValue v = new JsonReader().parse(json);
            return new SupabaseConfig(v.getString("url", ""), v.getString("anonKey", ""));
        } catch (RuntimeException e) {
            return new SupabaseConfig("", "");
        }
    }

    public boolean isEnabled() {
        return url.startsWith("https://") && !anonKey.isEmpty() && !url.contains("ISI_") && !anonKey.contains("ISI_");
    }
}
