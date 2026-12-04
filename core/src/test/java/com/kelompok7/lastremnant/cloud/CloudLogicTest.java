package com.kelompok7.lastremnant.cloud;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.badlogic.gdx.utils.JsonReader;
import org.junit.Test;

public class CloudLogicTest {

    @Test
    public void jsonTextMeloloskanKarakterKhusus() {
        String q = JsonText.quote("a\"b\\c\nd");
        assertEquals("\"a\\\"b\\\\c\\nd\"", q);
        String obj = JsonText.object("email", JsonText.quote("x@y.com"), "n", "5");
        assertEquals("x@y.com", new JsonReader().parse(obj).getString("email"));
    }

    @Test
    public void configKosongBerartiOffline() {
        assertFalse(SupabaseConfig.parse("").isEnabled());
        assertFalse(SupabaseConfig.parse("{\"url\":\"ISI_URL_PROYEK_SUPABASE\",\"anonKey\":\"ISI_ANON_PUBLIC_KEY\"}").isEnabled());
        SupabaseConfig c = SupabaseConfig.parse("{\"url\":\"https://abc.supabase.co/\",\"anonKey\":\"eyJ\"}");
        assertTrue(c.isEnabled());
        assertEquals("https://abc.supabase.co", c.url);
    }

    @Test
    public void sesiPerluDiperbaruiMenjelangHabis() {
        Session s = new Session("u", "e", "a", "r", 1_000_000L);
        assertFalse(s.needsRefresh(900_000L));
        assertTrue(s.needsRefresh(950_000L));
        assertTrue(s.isValid());
        assertFalse(new Session().isValid());
    }

    @Test
    public void simpananAkunHanyaDipakaiBilaLebihBaru() {
        assertTrue(CloudSaveStore.shouldTakeRemote(-1L, 5L));
        assertTrue(CloudSaveStore.shouldTakeRemote(10L, 20L));
        assertFalse(CloudSaveStore.shouldTakeRemote(20L, 10L));
        assertFalse(CloudSaveStore.shouldTakeRemote(20L, 20L));
    }

    @Test
    public void pesanErrorSupabaseDiterjemahkan() {
        assertEquals("Email atau kata sandi salah.", SupabaseClient.translate("Invalid login credentials", 400));
        assertEquals("Email sudah terdaftar. Tekan MASUK.", SupabaseClient.translate("User already registered", 422));
        assertEquals("Email belum dikonfirmasi. Cek kotak masuk email kamu.", SupabaseClient.translate("Email not confirmed", 400));
        assertEquals("Tabel 'saves' belum dibuat di Supabase.", SupabaseClient.translate("relation \"public.saves\" does not exist", 404));
    }

    @Test
    public void sesiDibacaDariJawabanLogin() {
        String body = "{\"access_token\":\"AT\",\"refresh_token\":\"RT\",\"expires_in\":3600,\"user\":{\"id\":\"uid-1\",\"email\":\"z@k.id\"}}";
        Session s = SupabaseClient.toSession(new JsonReader().parse(body), "lain@x.id");
        assertEquals("uid-1", s.userId);
        assertEquals("z@k.id", s.email);
        assertEquals("RT", s.refreshToken);
        assertTrue(s.expiresAt > System.currentTimeMillis());
    }

    @Test
    public void usernameDibacaDariMetadata() {
        String body = "{\"access_token\":\"AT\",\"refresh_token\":\"RT\",\"expires_in\":3600,"
                + "\"user\":{\"id\":\"uid-2\",\"email\":\"z@k.id\",\"user_metadata\":{\"username\":\"2506644753\"}}}";
        Session s = SupabaseClient.toSession(new JsonReader().parse(body), "lain@x.id");
        assertEquals("2506644753", s.username);
        assertEquals("2506644753", s.displayName());
    }

    @Test
    public void tanpaUsernamePakaiDepanEmail() {
        Session s = new Session("u", "zentra@gmail.com", "a", "r", 0L);
        assertEquals("zentra", s.displayName());
    }

    @Test
    public void idDiEncodeUntukUrl() {
        assertEquals("a+b", SupabaseClient.enc("a b"));
        assertEquals("uid-1", SupabaseClient.enc("uid-1"));
    }
}
