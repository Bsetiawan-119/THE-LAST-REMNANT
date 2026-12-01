package com.kelompok7.lastremnant.boss;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.kelompok7.lastremnant.entity.Entity;
import com.kelompok7.lastremnant.entity.Player;

public class RootSpike extends Entity {

    public static final float WARN_TIME = 0.9f;
    public static final float ACTIVE_TIME = 0.5f;
    public static final float RETRACT_TIME = 0.25f;

    private final Player player;
    private final TextureRegion[] warn;
    private final TextureRegion[] root;
    private final Rectangle area = new Rectangle();
    private float time;
    private boolean hitDone;

    public RootSpike(float x, float y, Player player, TextureRegion[] warn, TextureRegion[] root) {
        super(x, y, 14f, 8f);
        this.player = player;
        this.warn = warn;
        this.root = root;
        area.set(x - 7f, y - 2f, 14f, 10f);
    }

    @Override
    public void update(float delta) {
        time += delta;
        if (isActive() && !hitDone && player.getHealth().isAlive() && area.overlaps(player.getHitbox())) {
            hitDone = true;
            player.getHealth().damage(1);
        }
    }

    @Override
    public void render(SpriteBatch batch) {
        if (time < WARN_TIME) {
            if (warn == null || warn.length == 0) return;
            TextureRegion w = warn[((int) (time * 8f)) % warn.length];
            batch.draw(w, Math.round(getX() - w.getRegionWidth() / 2f), Math.round(getY() - 4f));
            return;
        }
        if (root == null || root.length == 0 || isFinished()) return;
        float t = time - WARN_TIME;
        int i;
        if (t < ACTIVE_TIME) {
            i = Math.min(root.length - 1, (int) (t / (ACTIVE_TIME * 0.6f) * root.length));
        } else {
            float r = (t - ACTIVE_TIME) / RETRACT_TIME;
            i = Math.max(0, root.length - 1 - (int) (r * root.length));
        }
        TextureRegion f = root[i];
        batch.draw(f, Math.round(getX() - f.getRegionWidth() / 2f), Math.round(getY() - 4f));
    }

    public boolean isActive() {
        return time >= WARN_TIME && time < WARN_TIME + ACTIVE_TIME;
    }

    public boolean isFinished() {
        return time >= WARN_TIME + ACTIVE_TIME + RETRACT_TIME;
    }

    public boolean hasHit() {
        return hitDone;
    }
}
