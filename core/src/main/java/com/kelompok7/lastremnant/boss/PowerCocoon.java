package com.kelompok7.lastremnant.boss;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.kelompok7.lastremnant.combat.Attack;
import com.kelompok7.lastremnant.combat.Damageable;
import com.kelompok7.lastremnant.entity.Entity;

// iwan: [PUZZLE] kepompong daya fase 1: 3 HP, kalau keempatnya hancur boss masuk fase 2
public class PowerCocoon extends Entity implements Damageable {

    public static final int MAX_HP = 3;
    public static final float FRAME_TIME = 0.18f;

    private final TextureRegion[] frames;
    private final Rectangle hurtbox = new Rectangle();
    private final float phaseOffset;
    private int hp = MAX_HP;
    private float flash;
    private float time;

    public PowerCocoon(float x, float y, TextureRegion[] frames) {
        super(x, y, 12f, 6f);
        this.frames = frames;
        this.phaseOffset = Math.abs(x * 0.013f + y * 0.007f) % 1f;
    }

    @Override
    public void update(float delta) {
        flash = Math.max(0f, flash - delta);
        if (isAlive()) time += delta;
    }

    @Override
    public void render(SpriteBatch batch) {
        if (frames == null || frames.length == 0) return;
        TextureRegion r;
        if (isAlive()) {
            float speed = hp < MAX_HP ? 1.8f : 1f;
            int i = (int) ((time * speed / FRAME_TIME) + phaseOffset * frames.length) % frames.length;
            r = frames[i];
            if (flash > 0f) batch.setColor(1f, 0.55f, 0.55f, 1f);
        } else {
            r = frames[0];
            batch.setColor(0.32f, 0.26f, 0.36f, 0.75f);
        }
        float h = isAlive() ? r.getRegionHeight() : r.getRegionHeight() * 0.55f;
        batch.draw(r, Math.round(getX() - r.getRegionWidth() / 2f), Math.round(getY()), r.getRegionWidth(), h);
        batch.setColor(1f, 1f, 1f, 1f);
    }

    @Override
    public Rectangle getHurtbox() {
        return hurtbox.set(getX() - 6f, getY(), 12f, 30f);
    }

    @Override
    public boolean isAlive() {
        return hp > 0;
    }

    @Override
    public void takeDamage(int amount, Attack source) {
        if (!isAlive() || amount <= 0) return;
        hp = Math.max(0, hp - amount);
        flash = 0.15f;
    }

    public void destroy() {
        hp = 0;
    }

    public int getHp() {
        return hp;
    }
}
