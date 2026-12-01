package com.kelompok7.lastremnant.entity;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.kelompok7.lastremnant.dialogue.FlagQuery;

public class Decor extends Entity {

    private final TextureRegion region;
    private final String showFlag;
    private final FlagQuery flags;
    private float r = 1f;
    private float g = 1f;
    private float b = 1f;
    private float a = 1f;

    public Decor(float x, float y, TextureRegion region, String showFlag, FlagQuery flags) {
        super(x, y, 1f, 1f);
        this.region = region;
        this.showFlag = showFlag;
        this.flags = flags;
    }

    public Decor tint(float r, float g, float b, float a) {
        this.r = r;
        this.g = g;
        this.b = b;
        this.a = a;
        return this;
    }

    public boolean isShown() {
        return showFlag == null || showFlag.isEmpty() || (flags != null && flags.hasFlag(showFlag));
    }

    @Override
    public void update(float delta) {
    }

    @Override
    public void render(SpriteBatch batch) {
        if (region == null || !isShown()) return;
        batch.setColor(r, g, b, a);
        batch.draw(region, Math.round(getX() - region.getRegionWidth() / 2f), Math.round(getY()));
        batch.setColor(1f, 1f, 1f, 1f);
    }
}
