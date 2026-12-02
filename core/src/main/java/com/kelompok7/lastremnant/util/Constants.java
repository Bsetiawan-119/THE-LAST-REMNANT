package com.kelompok7.lastremnant.util;

public final class Constants {
    private Constants() {
    }

    public static final String TITLE = "The Last Remnant";
    public static final String CREDIT = "Kelompok 7 - Final Project OOP";

    public static final float WORLD_WIDTH = 480f;
    public static final float WORLD_HEIGHT = 270f;

    public static final float UI_WIDTH = 640f;
    public static final float UI_HEIGHT = 360f;

    public static final int TILE_SIZE = 16;
    public static final String TEST_MAP = "maps/test_area.tmx";

    public static final int CHAR_FRAME_W = 16;
    public static final int CHAR_FRAME_H = 24;
    public static final float WALK_FRAME_DURATION = 0.14f;
    // iwan: [GERAK] kecepatan jalan MC (piksel per detik)
    public static final float PLAYER_SPEED = 74f;
    public static final float HITBOX_W = 10f;
    public static final float HITBOX_H = 6f;
    // iwan: [INTERAKSI] jarak jangkauan interaksi di depan MC
    public static final float INTERACT_REACH = 12f;

    public static final float CAMERA_LERP = 7f;

    public static final int FRAGMENTS_NEEDED = 3;

    public static final float TYPE_SPEED = 48f;

    public static final int WEAPON_SLOTS = 2;
    public static final int KNIFE_DAMAGE = 1;
    public static final float KNIFE_COOLDOWN = 0.35f;
    public static final float KNIFE_REACH = 14f;
    public static final int PISTOL_DAMAGE = 2;
    public static final float PISTOL_COOLDOWN = 0.45f;
    public static final int PISTOL_MAGAZINE = 6;
    public static final float PISTOL_RELOAD_TIME = 1.2f;
    public static final float BULLET_SPEED = 260f;
    public static final float BULLET_RANGE = 220f;

    // [W5 Iqbal] senjata tambahan perpustakaan
    public static final int CROWBAR_DAMAGE = 2;
    public static final float CROWBAR_COOLDOWN = 0.5f;
    public static final float CROWBAR_REACH = 18f;
    public static final int AXE_DAMAGE = 3;
    public static final float AXE_COOLDOWN = 0.85f;
    public static final float AXE_REACH = 20f;
    public static final int SHOTGUN_DAMAGE = 1;
    public static final int SHOTGUN_PELLETS = 3;
    public static final float SHOTGUN_SPREAD = 0.22f;
    public static final float SHOTGUN_COOLDOWN = 0.8f;
    public static final int SHOTGUN_MAGAZINE = 2;
    public static final float SHOTGUN_RELOAD_TIME = 1.6f;
    public static final float SHOTGUN_SPEED = 230f;
    public static final float SHOTGUN_RANGE = 120f;

    // [W5 Iqbal] HP, rompi, dan perlengkapan
    public static final int PLAYER_MAX_HP = 6;
    public static final int PLAYER_MAX_ARMOR = 3;

    public static final float PICKUP_REACH = 14f;

    public static final String STAGE1_MAP = "maps/kota_kepompong.tmx";

    public static final String STAGE2_MAP = "maps/perpustakaan_arsip.tmx";

    public static final int WAVE_SIZE = 7;

    public static final float WAVE_MIN_DISTANCE = 96f;

    public static final float MAX_DELTA = 1f / 30f;
}
