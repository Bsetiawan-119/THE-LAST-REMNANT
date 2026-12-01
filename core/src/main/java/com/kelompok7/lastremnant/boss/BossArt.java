package com.kelompok7.lastremnant.boss;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.kelompok7.lastremnant.entity.CharacterSprites;

public final class BossArt {

    public static final int FRAME = 96;
    public static final int IDLE_A = 0;
    public static final int SING_A = 2;
    public static final int MASK_A = 4;
    public static final int HIT = 6;
    public static final int FALLEN = 7;

    public static final int CHEST_X = 36;
    public static final int CHEST_TOP = 48;
    public static final int CHEST_W = 26;
    public static final int CHEST_H = 28;

    final TextureRegion[] big;
    final TextureRegion[] chestClosed;
    final CharacterSprites small;
    final CharacterSprites smallHit;
    final TextureRegion[] notes;

    public BossArt(TextureRegion[] big, CharacterSprites small, CharacterSprites smallHit, TextureRegion[] notes) {
        this.big = big != null && big.length >= 8 ? big : null;
        this.small = small;
        this.smallHit = smallHit;
        this.notes = notes;
        if (this.big != null) {
            chestClosed = new TextureRegion[2];
            for (int i = 0; i < 2; i++) {
                TextureRegion f = this.big[IDLE_A + i];
                chestClosed[i] = new TextureRegion(f.getTexture(), f.getRegionX() + CHEST_X, f.getRegionY() + CHEST_TOP,
                        CHEST_W, CHEST_H);
            }
        } else {
            chestClosed = null;
        }
    }

    public TextureRegion fallen() {
        return big == null ? null : big[FALLEN];
    }
}
