package com.kelompok7.lastremnant.entity;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;

public class CharacterSprites {
    private final Animation<TextureRegion>[] walk;
    private final TextureRegion[] idle;
    private final TextureRegion portrait;
    private final TextureRegion shadow;

    @SuppressWarnings({"unchecked", "rawtypes"})
    public CharacterSprites(Texture sheet, int frameW, int frameH, float frameDuration, TextureRegion shadow) {
        TextureRegion[][] grid = TextureRegion.split(sheet, frameW, frameH);
        Direction[] dirs = Direction.values();
        walk = new Animation[dirs.length];
        idle = new TextureRegion[dirs.length];
        for (Direction d : dirs) {
            Array<TextureRegion> frames = new Array<>(grid[d.sheetRow()]);
            walk[d.ordinal()] = new Animation<>(frameDuration, frames, Animation.PlayMode.LOOP);
            idle[d.ordinal()] = grid[d.sheetRow()][0];
        }

        portrait = new TextureRegion(sheet, 0, 0, frameW, Math.min(frameH, 14));
        this.shadow = shadow;
    }

    public TextureRegion frame(Direction dir, boolean moving, float stateTime) {
        return moving ? walk[dir.ordinal()].getKeyFrame(stateTime) : idle[dir.ordinal()];
    }

    public TextureRegion getPortrait() {
        return portrait;
    }

    public TextureRegion getShadow() {
        return shadow;
    }
}
