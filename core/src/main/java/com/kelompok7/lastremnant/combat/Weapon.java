package com.kelompok7.lastremnant.combat;

import com.badlogic.gdx.math.Vector2;
import com.kelompok7.lastremnant.entity.Direction;

public abstract class Weapon {
    private final String id;
    private final String displayName;
    private final String spriteKey;
    private final int damage;
    private final float cooldown;
    private float cooldownLeft;

    protected Weapon(String id, String displayName, String spriteKey, int damage, float cooldown) {
        if (id == null || id.isEmpty()) throw new IllegalArgumentException("id senjata wajib ada");
        if (damage <= 0) throw new IllegalArgumentException("damage harus > 0");
        if (cooldown < 0) throw new IllegalArgumentException("cooldown tidak boleh negatif");
        this.id = id;
        this.displayName = displayName;
        this.spriteKey = spriteKey;
        this.damage = damage;
        this.cooldown = cooldown;
    }

    public void update(float delta) {
        if (cooldownLeft > 0f) cooldownLeft = Math.max(0f, cooldownLeft - delta);
    }

    public final Attack tryAttack(Vector2 origin, Direction facing) {
        if (!isReady()) return null;
        if (!consumeForAttack()) return null;
        cooldownLeft = cooldown;
        return createAttack(origin, facing);
    }

    public boolean isReady() {
        return cooldownLeft <= 0f && canFire();
    }

    protected boolean canFire() {
        return true;
    }

    protected boolean consumeForAttack() {
        return true;
    }

    protected abstract Attack createAttack(Vector2 origin, Direction facing);

    public boolean isDroppable() {
        return true;
    }

    public boolean absorb(Weapon other) {
        return false;
    }

    public String getAmmoText() {
        return null;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getSpriteKey() {
        return spriteKey;
    }

    public int getDamage() {
        return damage;
    }

    public float getCooldown() {
        return cooldown;
    }

    public float getCooldownLeft() {
        return cooldownLeft;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" + id + ")";
    }
}
