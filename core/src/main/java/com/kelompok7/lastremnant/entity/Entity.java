package com.kelompok7.lastremnant.entity;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public abstract class Entity {
    protected final Vector2 position = new Vector2();
    protected final Rectangle hitbox = new Rectangle();
    protected final float hitboxW;
    protected final float hitboxH;

    protected Entity(float x, float y, float hitboxW, float hitboxH) {
        this.hitboxW = hitboxW;
        this.hitboxH = hitboxH;

        position.set(x, y);
        hitbox.set(x - hitboxW / 2f, y, hitboxW, hitboxH);
    }

    public abstract void update(float delta);

    public abstract void render(SpriteBatch batch);

    public boolean isSolid() {
        return false;
    }

    public void setPosition(float x, float y) {
        position.set(x, y);
        syncHitbox();
    }

    protected void syncHitbox() {
        hitbox.set(position.x - hitboxW / 2f, position.y, hitboxW, hitboxH);
    }

    protected void syncPositionFromHitbox() {
        position.set(hitbox.x + hitboxW / 2f, hitbox.y);
    }

    public float getDepth() {
        return position.y;
    }

    public Vector2 getPosition() {
        return position;
    }

    public float getX() {
        return position.x;
    }

    public float getY() {
        return position.y;
    }

    public Rectangle getHitbox() {
        return hitbox;
    }
}
