package com.kelompok7.lastremnant.cloud;

public class Session {

    public String userId;
    public String email;
    public String username;
    public String accessToken;
    public String refreshToken;
    public long expiresAt;

    public Session() {
    }

    public Session(String userId, String email, String accessToken, String refreshToken, long expiresAt) {
        this.userId = userId;
        this.email = email;
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.expiresAt = expiresAt;
    }

    /** Nama yang ditampilkan: username kalau ada, kalau tidak bagian depan email. */
    public String displayName() {
        if (username != null && !username.trim().isEmpty()) return username.trim();
        if (email == null) return "Pemain";
        int at = email.indexOf('@');
        return at > 0 ? email.substring(0, at) : email;
    }

    public boolean isValid() {
        return userId != null && !userId.isEmpty() && refreshToken != null && !refreshToken.isEmpty();
    }

    public boolean needsRefresh(long now) {
        return accessToken == null || now >= expiresAt - 60_000L;
    }
}
