package com.kelompok7.lastremnant.combat;

import com.badlogic.gdx.math.Rectangle;
import com.kelompok7.lastremnant.entity.Direction;

public final class Attack {
    public enum Kind { MELEE, PROJECTILE }

    private final Kind kind;
    private final String weaponId;
    private final int damage;
    private final Direction direction;
    private final Rectangle area;
    private final float speed;
    private final float range;
    private final int pellets;
    private final float spread;

    private Attack(Kind kind, String weaponId, int damage, Direction direction,
                   Rectangle area, float speed, float range) {
        this(kind, weaponId, damage, direction, area, speed, range, 1, 0f);
    }

    private Attack(Kind kind, String weaponId, int damage, Direction direction,
                   Rectangle area, float speed, float range, int pellets, float spread) {
        this.kind = kind;
        this.weaponId = weaponId;
        this.damage = damage;
        this.direction = direction;
        this.area = area;
        this.speed = speed;
        this.range = range;
        this.pellets = Math.max(1, pellets);
        this.spread = Math.max(0f, spread);
    }

    public static Attack melee(String weaponId, int damage, Direction direction, Rectangle area) {
        return new Attack(Kind.MELEE, weaponId, damage, direction, new Rectangle(area), 0f, 0f);
    }

    public static Attack projectile(String weaponId, int damage, Direction direction,
                                    Rectangle start, float speed, float range) {
        return new Attack(Kind.PROJECTILE, weaponId, damage, direction, new Rectangle(start), speed, range);
    }

    // [W5 Iqbal] satu tembakan berisi beberapa peluru yang menyebar (senapan)
    public static Attack spread(String weaponId, int damage, Direction direction,
                                Rectangle start, float speed, float range, int pellets, float spread) {
        return new Attack(Kind.PROJECTILE, weaponId, damage, direction, new Rectangle(start), speed, range,
                pellets, spread);
    }

    public Kind getKind() {
        return kind;
    }

    public String getWeaponId() {
        return weaponId;
    }

    public int getDamage() {
        return damage;
    }

    public Direction getDirection() {
        return direction;
    }

    public Rectangle getArea(Rectangle out) {
        return out.set(area);
    }

    public float getSpeed() {
        return speed;
    }

    public float getRange() {
        return range;
    }

    public int getPellets() {
        return pellets;
    }

    public float getSpread() {
        return spread;
    }

    // kemiringan peluru ke-i (0 = lurus), dalam pecahan kecepatan
    public float lateralOf(int pellet) {
        if (pellets <= 1) return 0f;
        return spread * (2f * pellet / (pellets - 1) - 1f);
    }

    @Override
    public String toString() {
        return "Attack(" + kind + ", " + weaponId + ", dmg=" + damage + ", " + direction + ")";
    }
}
