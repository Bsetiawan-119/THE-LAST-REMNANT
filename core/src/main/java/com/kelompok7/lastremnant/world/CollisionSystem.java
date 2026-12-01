package com.kelompok7.lastremnant.world;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.kelompok7.lastremnant.entity.Entity;

public class CollisionSystem {
    private static final float MAX_STEP = 4f;

    private final Array<Rectangle> solids;
    private final Rectangle bounds;
    private final Array<Entity> entities = new Array<>();
    private final Rectangle tmp = new Rectangle();

    public CollisionSystem(Array<Rectangle> solids, Rectangle bounds) {
        this.solids = solids;
        this.bounds = bounds;
    }

    public void addEntity(Entity e) {
        entities.add(e);
    }

    public void removeEntity(Entity e) {
        entities.removeValue(e, true);
    }

    // iwan: [GERAK] gerakkan kotak sedikit demi sedikit dan dorong balik kalau menabrak tembok/benda padat
    public boolean move(Rectangle box, float dx, float dy, Entity self) {
        int steps = Math.max(1, (int) Math.ceil(Math.max(Math.abs(dx), Math.abs(dy)) / MAX_STEP));
        float sx = dx / steps;
        float sy = dy / steps;
        boolean blocked = false;
        for (int i = 0; i < steps; i++) {
            if (sx != 0f) {
                box.x += sx;
                blocked |= resolveX(box, sx, self);
            }
            if (sy != 0f) {
                box.y += sy;
                blocked |= resolveY(box, sy, self);
            }
        }
        return blocked;
    }

    public boolean isBlocked(Rectangle box, Entity self) {
        if (bounds != null && !contains(bounds, box)) return true;
        for (Rectangle s : solids) {
            if (s.overlaps(box)) return true;
        }
        for (Entity e : entities) {
            if (e != self && e.isSolid() && e.getHitbox().overlaps(box)) return true;
        }
        return false;
    }

    private boolean resolveX(Rectangle box, float dx, Entity self) {
        boolean hit = false;
        for (int i = 0, n = solids.size + entities.size; i < n; i++) {
            Rectangle s = obstacle(i, self);
            if (s == null || !s.overlaps(box)) continue;
            box.x = dx > 0 ? s.x - box.width : s.x + s.width;
            hit = true;
        }
        if (bounds != null) {
            if (box.x < bounds.x) { box.x = bounds.x; hit = true; }
            if (box.x + box.width > bounds.x + bounds.width) { box.x = bounds.x + bounds.width - box.width; hit = true; }
        }
        return hit;
    }

    private boolean resolveY(Rectangle box, float dy, Entity self) {
        boolean hit = false;
        for (int i = 0, n = solids.size + entities.size; i < n; i++) {
            Rectangle s = obstacle(i, self);
            if (s == null || !s.overlaps(box)) continue;
            box.y = dy > 0 ? s.y - box.height : s.y + s.height;
            hit = true;
        }
        if (bounds != null) {
            if (box.y < bounds.y) { box.y = bounds.y; hit = true; }
            if (box.y + box.height > bounds.y + bounds.height) { box.y = bounds.y + bounds.height - box.height; hit = true; }
        }
        return hit;
    }

    private Rectangle obstacle(int index, Entity self) {
        if (index < solids.size) return solids.get(index);
        Entity e = entities.get(index - solids.size);
        if (e == self || !e.isSolid()) return null;
        return tmp.set(e.getHitbox());
    }

    private static boolean contains(Rectangle outer, Rectangle inner) {
        return inner.x >= outer.x && inner.y >= outer.y
                && inner.x + inner.width <= outer.x + outer.width
                && inner.y + inner.height <= outer.y + outer.height;
    }

    public Rectangle getBounds() {
        return bounds;
    }
}
