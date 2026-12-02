package com.kelompok7.lastremnant.combat;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.kelompok7.lastremnant.entity.Player;
import com.kelompok7.lastremnant.util.Constants;
import com.kelompok7.lastremnant.world.CollisionSystem;
import com.kelompok7.lastremnant.world.World;

public class WeaponSystem {
    @FunctionalInterface
    public interface SpriteSource {
        TextureRegion region(String key);
    }

    private static final float SLASH_TIME = 0.12f;

    private final CollisionSystem collision;
    private final SpriteSource sprites;
    private final Array<WeaponPickup> floor = new Array<>();
    private final Array<SupplyPickup> supplies = new Array<>();
    private final Array<Projectile> projectiles = new Array<>();
    private final Array<Slash> slashes = new Array<>();
    private final Array<Damageable> targets = new Array<>();
    private final Array<Attack> attackBuffer = new Array<>();
    private final Array<WeaponSystemListener> listeners = new Array<>();
    private final Rectangle tmp = new Rectangle();
    private final Rectangle tmp2 = new Rectangle();

    public WeaponSystem(CollisionSystem collision, SpriteSource sprites) {
        this.collision = collision;
        this.sprites = sprites;
    }

    public int spawnFromWorld(World world) {
        int n = 0;
        for (World.Spawn s : world.getSpawns()) {
            if ("supply".equals(s.kind)) {
                Supply supply = Supply.fromId(s.prop("supplyId"));
                if (supply == null) continue;
                spawnSupply(supply, parseInt(s.prop("amount"), supply.getDefaultAmount()),
                        s.name != null ? takenFlagFor(s.name) : null, s.x, s.y);
                n++;
                continue;
            }
            if (!"weapon".equals(s.kind)) continue;
            String id = s.prop("weaponId");
            if (!WeaponFactory.isKnown(id)) continue;
            spawnPickup(WeaponFactory.create(id, parseInt(s.prop("ammo"), -1), parseInt(s.prop("reserve"), 0)), s.x, s.y);
            n++;
        }
        return n;
    }

    public WeaponPickup spawnPickup(Weapon weapon, float x, float y) {
        WeaponPickup p = new WeaponPickup(weapon, x, y, region(weapon.getSpriteKey()), region("shadow"));
        p.setOwner(this);
        floor.add(p);
        return p;
    }

    // [W5 Iqbal] flag cerita untuk perlengkapan yang sudah dipakai (tersimpan di checkpoint)
    public static String takenFlagFor(String spawnName) {
        return "ambil_" + spawnName;
    }

    public SupplyPickup spawnSupply(Supply supply, int amount, String takenFlag, float x, float y) {
        SupplyPickup p = new SupplyPickup(supply, amount, takenFlag, x, y, region(supply.getSpriteKey()), region("shadow"));
        p.setOwner(this);
        supplies.add(p);
        return p;
    }

    /** Hapus perlengkapan yang flag-nya sudah tercatat (dipanggil setelah checkpoint dipulihkan). */
    public int discardTakenSupplies(FlagCheck taken) {
        int n = 0;
        for (int i = supplies.size - 1; i >= 0; i--) {
            String f = supplies.get(i).getTakenFlag();
            if (f != null && taken.has(f)) {
                supplies.removeIndex(i);
                n++;
            }
        }
        return n;
    }

    @FunctionalInterface
    public interface FlagCheck {
        boolean has(String flag);
    }

    public void addTarget(Damageable target) {
        if (target != null && !targets.contains(target, true)) targets.add(target);
    }

    public void removeTarget(Damageable target) {
        targets.removeValue(target, true);
    }

    public void update(float delta, Player player) {
        if (player != null) {
            handleDrop(player);
            handlePickup(player);
            attackBuffer.clear();
            for (Attack a : player.drainAttacks(attackBuffer)) {
                resolve(a);
            }
        }
        updateProjectiles(delta);
        for (int i = slashes.size - 1; i >= 0; i--) {
            Slash s = slashes.get(i);
            s.life -= delta;
            if (s.life <= 0f) slashes.removeIndex(i);
        }
        for (WeaponPickup p : floor) p.update(delta);
        for (SupplyPickup p : supplies) p.update(delta);
    }

    private void handleDrop(Player player) {
        if (!player.consumeDropRequest()) return;
        Weapon w = player.getInventory().dropActive();
        if (w == null) {
            notifyRejected("Pisau tidak bisa dibuang.");
            return;
        }

        float x = player.getX() + player.getFacing().dx * 10f;
        float y = player.getY() + player.getFacing().dy * 8f;
        tmp.set(x - 4f, y, 8f, 4f);
        if (collision != null && collision.isBlocked(tmp, null)) {
            x = player.getX();
            y = player.getY();
        }
        spawnPickup(w, x, y);
        for (int i = 0; i < listeners.size; i++) listeners.get(i).onDropped(w);
    }

    private void handlePickup(Player player) {
        if (!player.consumePickupRequest()) return;
        WeaponPickup p = findPickup(player.getX(), player.getY());
        SupplyPickup sp = findSupply(player.getX(), player.getY());
        if (p == null && sp == null) {
            notifyRejected("Tidak ada barang di dekat kaki.");
            return;
        }
        if (sp != null && (p == null || sp.distance2(player.getX(), player.getY()) < p.distance2(player.getX(), player.getY()))) {
            useSupply(player, sp);
        } else {
            pickup(player, p);
        }
    }

    // [W5 Iqbal] pakai rompi / P3K / kotak peluru
    public boolean useSupply(Player player, SupplyPickup p) {
        if (!supplies.contains(p, true)) return false;
        String reason = p.getSupply().applyTo(player, p.getAmount());
        if (reason != null) {
            notifyRejected(reason);
            return false;
        }
        supplies.removeValue(p, true);
        for (int i = 0; i < listeners.size; i++) listeners.get(i).onSupplyUsed(p);
        return true;
    }

    public SupplyPickup findSupply(float x, float y) {
        SupplyPickup best = null;
        float bestD = Constants.PICKUP_REACH * Constants.PICKUP_REACH;
        for (SupplyPickup p : supplies) {
            float d = p.distance2(x, y);
            if (d <= bestD) {
                bestD = d;
                best = p;
            }
        }
        return best;
    }

    public boolean pickup(Player player, WeaponPickup p) {
        if (!floor.contains(p, true)) return false;
        PickupResult r = player.getInventory().pickup(p.getWeapon());
        if (!r.isTaken()) {
            notifyRejected(p.getWeapon().getDisplayName() + " sudah dibawa.");
            return false;
        }
        floor.removeValue(p, true);
        if (r.getDropped() != null) {
            spawnPickup(r.getDropped(), p.getX(), p.getY());
        }
        for (int i = 0; i < listeners.size; i++) listeners.get(i).onPickedUp(p.getWeapon(), r);
        return true;
    }

    public WeaponPickup findPickup(float x, float y) {
        WeaponPickup best = null;
        float bestD = Constants.PICKUP_REACH * Constants.PICKUP_REACH;
        for (WeaponPickup p : floor) {
            float d = p.distance2(x, y);
            if (d <= bestD) {
                bestD = d;
                best = p;
            }
        }
        return best;
    }

    public String getPickupPrompt(Player player) {
        WeaponPickup p = findPickup(player.getX(), player.getY());
        if (p != null) return p.describeFor(player.getInventory());
        SupplyPickup sp = findSupply(player.getX(), player.getY());
        return sp == null ? null : sp.describe();
    }

    private void resolve(Attack a) {
        for (int i = 0; i < listeners.size; i++) listeners.get(i).onAttack(a);
        if (a.getKind() == Attack.Kind.MELEE) {
            a.getArea(tmp);
            for (int i = 0; i < targets.size; i++) {
                Damageable t = targets.get(i);
                if (t.isAlive() && t.getHurtbox().overlaps(tmp)) hit(t, a);
            }
            slashes.add(new Slash(a, tmp));
        } else {
            // [W5 Iqbal] senapan: satu tembakan = beberapa peluru menyebar
            for (int k = 0; k < a.getPellets(); k++) {
                projectiles.add(new Projectile(a, collision, region("bullet"), a.lateralOf(k)));
            }
        }
    }

    private void updateProjectiles(float delta) {
        for (int i = projectiles.size - 1; i >= 0; i--) {
            Projectile p = projectiles.get(i);
            Damageable t = p.advance(delta, targets);
            if (t != null) hit(t, p.getAttack());
            if (!p.isAlive()) projectiles.removeIndex(i);
        }
    }

    private void hit(Damageable t, Attack a) {
        t.takeDamage(a.getDamage(), a);
        for (int i = 0; i < listeners.size; i++) listeners.get(i).onHit(t, a);
    }

    public void renderFloor(SpriteBatch batch) {
        for (SupplyPickup p : supplies) p.render(batch);
        for (WeaponPickup p : floor) p.render(batch);
    }

    public void renderEffects(SpriteBatch batch) {
        for (Projectile p : projectiles) p.render(batch);
        TextureRegion px = region("pixel");
        if (px == null) return;
        for (Slash s : slashes) {
            float a = s.life / SLASH_TIME;
            batch.setColor(1f, 0.96f, 0.85f, 0.75f * a);

            Rectangle r = s.area;
            boolean horizontal = s.attack.getDirection().dx != 0;
            for (int k = 0; k < 3; k++) {
                if (horizontal) {
                    batch.draw(px, r.x, r.y + 2 + k * (r.height - 4) / 2f, r.width, 1f);
                } else {
                    batch.draw(px, r.x + 2 + k * (r.width - 4) / 2f, r.y, 1f, r.height);
                }
            }
        }
        batch.setColor(1f, 1f, 1f, 1f);
    }

    public Array<WeaponPickup> getFloorItems() {
        return floor;
    }

    public Array<SupplyPickup> getSupplies() {
        return supplies;
    }

    public Array<Projectile> getProjectiles() {
        return projectiles;
    }

    public int getActiveSlashCount() {
        return slashes.size;
    }

    public void addListener(WeaponSystemListener l) {
        if (l != null && !listeners.contains(l, true)) listeners.add(l);
    }

    public void removeListener(WeaponSystemListener l) {
        listeners.removeValue(l, true);
    }

    private void notifyRejected(String reason) {
        for (int i = 0; i < listeners.size; i++) listeners.get(i).onActionRejected(reason);
    }

    private TextureRegion region(String key) {
        return sprites == null ? null : sprites.region(key);
    }

    private static int parseInt(String s, int fallback) {
        if (s == null || s.trim().isEmpty()) return fallback;
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static final class Slash {
        final Attack attack;
        final Rectangle area;
        float life = SLASH_TIME;

        Slash(Attack attack, Rectangle area) {
            this.attack = attack;
            this.area = new Rectangle(area);
        }
    }
}
