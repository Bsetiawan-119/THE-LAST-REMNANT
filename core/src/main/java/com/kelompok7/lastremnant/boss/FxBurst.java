package com.kelompok7.lastremnant.boss;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.kelompok7.lastremnant.entity.Entity;

public class FxBurst extends Entity {

    private final TextureRegion[] frames;
    private final float frameTime;
    private float time;

    public FxBurst(float x, float y, TextureRegion[] frames, float frameTime) {
        super(x, y, 1f, 1f);
        this.frames = frames;
        this.frameTime = frameTime;
    }

    @Override
    public void update(float delta) {
        time += delta;
    }

    @Override
    public void render(SpriteBatch batch) {
        if (frames == null || frames.length == 0 || isFinished()) return;
        TextureRegion f = frames[Math.min(frames.length - 1, (int) (time / frameTime))];
        batch.draw(f, Math.round(getX() - f.getRegionWidth() / 2f), Math.round(getY()));
    }

    @Override
    public float getDepth() {
        return position.y - 4f;
    }

    public boolean isFinished() {
        return frames == null || time >= frames.length * frameTime;
    }
}
