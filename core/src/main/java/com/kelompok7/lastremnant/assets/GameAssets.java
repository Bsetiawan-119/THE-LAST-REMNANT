package com.kelompok7.lastremnant.assets;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.ObjectMap;
import com.kelompok7.lastremnant.entity.CharacterSprites;
import com.kelompok7.lastremnant.profile.Costume;
import com.kelompok7.lastremnant.util.Constants;

public class GameAssets implements Disposable {
    private static final String[] SPRITES = {
            "zentra", "sari", "darto", "shadow", "glow", "indicator",
            "obj_kite", "obj_photo", "obj_radio", "obj_parcel", "remnant_icon",

            "weapon_knife", "weapon_pistol", "bullet", "dummy", "dummy_broken",
            "secret_shelf", "secret_shelf_open", "rubble_gate",

            "zentra_awake", "zentra_mask", "boneka", "boneka_hit", "kruk",

            "penghapus", "puzzle_box", "puzzle_box_open",
            "exitium", "exitium_kecil", "exitium_kecil_hit", "obj_cocoon", "obj_cocoon_z01", "obj_cocoon_z02",
            "fx_root", "fx_warning", "fx_note", "fx_cotton", "fx_hit", "fx_light_cone",
            "wpn_flashlight", "wpn_flashlight_held", "kunci_kalpataru", "amulet_rindu",

            // [W5 Iqbal] senjata & perlengkapan perpustakaan
            "weapon_crowbar", "weapon_axe", "weapon_shotgun",
            "supply_armor", "supply_medkit", "supply_ammo_pistol", "supply_ammo_shotgun",

            // iwan: [COSTUM] sprite kostum Zentra (tools/generate_costume_assets.py)
            "zentra_hoodie", "zentra_kalpa"
    };
    private static final String[] BACKGROUNDS = {
            "ending_a", "ending_b", "ending_c", "bg_wake", "bg_kalpataru",
            "bg_city_ruin"
    };
    private static final String[] PORTRAITS = {
            "exitium", "kruk_fused", "kalpataru", "zentra_awake", "kruk", "sari", "zentra",
            "darto", "zentra_mask", "zentra_hoodie", "zentra_kalpa"
    };
    private static final String[] UI = {
            "panel", "tag", "cursor", "slot_empty", "slot_full", "vignette", "pixel",
            "menu_sky", "menu_far", "menu_near",

            "puzzle_panel", "puzzle_dial_sel",
            "puzzle_emblem_kenang", "puzzle_emblem_sesal", "puzzle_emblem_rindu",
            "sky_crack", "logo_dream", "menu_sky_dream",

            // iwan: [COSTUM] foto profil & bingkainya
            "pp_default", "pp_hoodie", "pp_kalpa", "pp_guest", "pp_ring_on", "pp_ring_off", "pp_ring_sel"
    };
    private static final String[] SFX = {"blip", "select", "confirm", "scan", "journal",
            "slash", "shot", "reload", "pickup", "empty",
            "dial", "unlock", "rustle",
            "shotgun", "armor", "heal", "hurt"};
    private static final String FONT = "fonts/font.fnt";

    private final AssetManager manager = new AssetManager();
    private final ObjectMap<String, String> paths = new ObjectMap<>();
    private final ObjectMap<String, TextureRegion> regions = new ObjectMap<>();
    private final ObjectMap<String, CharacterSprites> characters = new ObjectMap<>();
    private BitmapFont font;
    // iwan: [COSTUM] kostum Zentra yang sedang dipakai: "zentra" dan "portrait_zentra" diarahkan ke sini
    private Costume costume = Costume.DEFAULT;
    private float sfxVolume = 0.7f;
    private Music music;
    private String musicName;
    private float musicVolume = 0.5f;

    public void loadAll() {
        for (String s : SPRITES) queueTexture(s, "sprites/" + s + ".png");
        for (String s : UI) queueTexture(s, "ui/" + s + ".png");
        for (String s : BACKGROUNDS) queueTexture(s, "backgrounds/" + s + ".png");
        for (String s : PORTRAITS) queueTexture("portrait_" + s, "portraits/" + s + ".png");
        for (String s : SFX) {
            String p = "sfx/" + s + ".wav";
            paths.put("sfx:" + s, p);
            manager.load(p, Sound.class);
        }
        manager.load(FONT, BitmapFont.class);
        manager.finishLoading();

        font = manager.get(FONT, BitmapFont.class);
        font.getData().markupEnabled = true;
        font.setUseIntegerPositions(true);
    }

    private void queueTexture(String key, String path) {
        paths.put(key, path);
        manager.load(path, Texture.class);
    }

    public Texture texture(String key) {
        String p = paths.get(key);
        if (p == null) throw new IllegalArgumentException("Aset tidak terdaftar: " + key);
        return manager.get(p, Texture.class);
    }

    public TextureRegion region(String key) {
        TextureRegion r = regions.get(key);
        if (r == null) {
            r = new TextureRegion(texture(key));
            regions.put(key, r);
        }
        return r;
    }

    public boolean has(String key) {
        return key != null && paths.containsKey(key);
    }

    public TextureRegion[] frames(String key, int frameW, int frameH) {
        Texture t = texture(key);
        int cols = Math.max(1, t.getWidth() / frameW);
        TextureRegion[] out = new TextureRegion[cols];
        for (int i = 0; i < cols; i++) out[i] = new TextureRegion(t, i * frameW, 0, frameW, frameH);
        return out;
    }

    // iwan: [COSTUM] ganti kostum Zentra; semua yang memakai sprite/potret "zentra" ikut berganti
    public void setCostume(Costume costume) {
        this.costume = costume == null ? Costume.DEFAULT : costume;
    }

    public Costume getCostume() {
        return costume;
    }

    public CharacterSprites characterSprites(String key) {
        // iwan: [COSTUM] sprite Zentra di dalam game ikut kostum yang dipilih
        if ("zentra".equals(key)) key = costume.spriteKey;
        return rawCharacterSprites(key);
    }

    // Sprite tanpa pengalihan kostum (dipakai pratinjau kostum di layar Profil).
    public CharacterSprites rawCharacterSprites(String key) {
        CharacterSprites s = characters.get(key);
        if (s == null) {
            s = new CharacterSprites(texture(key), Constants.CHAR_FRAME_W, Constants.CHAR_FRAME_H,
                    Constants.WALK_FRAME_DURATION, region("shadow"));
            characters.put(key, s);
        }
        return s;
    }

    public TextureRegion portrait(String key) {
        // iwan: [COSTUM] potret Zentra saat DIALOG ikut kostum yang dipilih
        if ("portrait_zentra".equals(key)) key = costume.portraitKey;
        if (key == null || !paths.containsKey(key)) return null;
        Texture t = texture(key);
        if (t.getHeight() == Constants.CHAR_FRAME_H * 4) return rawCharacterSprites(key).getPortrait();
        return region(key);
    }

    public BitmapFont font() {
        return font;
    }

    public String readData(String file) {
        return Gdx.files.internal("data/" + file).readString("UTF-8");
    }

    public void play(String sfx) {
        play(sfx, 1f, 1f);
    }

    public void play(String sfx, float volume, float pitch) {
        String p = paths.get("sfx:" + sfx);
        if (p == null) {
            Gdx.app.error("GameAssets", "SFX tidak ada: " + sfx);
            return;
        }
        manager.get(p, Sound.class).play(volume * sfxVolume, pitch, 0f);
    }

    public void setSfxVolume(float v) {
        sfxVolume = Math.max(0f, Math.min(1f, v));
    }

    public void playMusic(String name) {
        if (name == null) { stopMusic(); return; }
        if (name.equals(musicName) && music != null) return; // lagu sama: biarkan lanjut
        stopMusic();

        String p = null;
        for (String ext : new String[]{".mp3", ".ogg", ".wav"}) {
            if (Gdx.files.internal("music/" + name + ext).exists()) {
                p = "music/" + name + ext;
                break;
            }
        }
        if (p == null) {
            Gdx.app.error("GameAssets", "Musik tidak ada: music/" + name);
            return;
        }

        music = Gdx.audio.newMusic(Gdx.files.internal(p));
        music.setLooping(true);
        music.setVolume(musicVolume);
        music.play();
        musicName = name;
    }

    public void stopMusic() {
        if (music != null) {
            music.stop();
            music.dispose();
            music = null;
        }
        musicName = null;
    }

    public void setMusicVolume(float v) {
        musicVolume = Math.max(0f, Math.min(1f, v));
        if (music != null) music.setVolume(musicVolume);
    }

    @Override
    public void dispose() {
        stopMusic();
        manager.dispose();
    }
}