package com.kelompok7.lastremnant.entity;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.kelompok7.lastremnant.combat.Attack;
import com.kelompok7.lastremnant.combat.Inventory;
import com.kelompok7.lastremnant.combat.Health;
import com.kelompok7.lastremnant.util.Constants;
import com.kelompok7.lastremnant.world.CollisionSystem;

public class Player extends Entity {
    private final CollisionSystem collision;
    private CharacterSprites sprites;

    private final Vector2 moveIntent = new Vector2();
    private final Rectangle probe = new Rectangle();
    private Direction facing = Direction.DOWN;
    private float speed = Constants.PLAYER_SPEED;
    private boolean moving;
    private boolean interactRequested;
    private float stateTime;

    private final Health health = new Health(Constants.PLAYER_MAX_HP, Constants.PLAYER_MAX_ARMOR);
    private final Inventory inventory = new Inventory();
    private final Array<Attack> pendingAttacks = new Array<>();
    private boolean attackRequested;
    private boolean pickupRequested;
    private boolean dropRequested;

    public Player(float x, float y, CollisionSystem collision) {
        super(x, y, Constants.HITBOX_W, Constants.HITBOX_H);
        this.collision = collision;
    }

    public void setSprites(CharacterSprites sprites) {
        this.sprites = sprites;
    }

    // iwan: [GERAK] kumpulkan arah dari tombol yang ditahan (bisa diagonal)
    public void move(float dirX, float dirY) {
        moveIntent.add(dirX, dirY);
    }

    public void requestInteract() {
        interactRequested = true;
    }

    // iwan: [INTERAKSI] ambil lalu hapus permintaan interaksi supaya E tidak terpakai dua kali
    public boolean consumeInteractRequest() {
        boolean r = interactRequested;
        interactRequested = false;
        return r;
    }

    public void requestAttack() {
        attackRequested = true;
    }

    public void requestReload() {
        inventory.reload();
    }

    public void requestSelectSlot(int slot) {
        inventory.select(slot);
    }

    public void requestNextWeapon() {
        inventory.selectNext();
    }

    // [W5 Iqbal] scroll mouse ke atas
    public void requestPreviousWeapon() {
        inventory.selectPrevious();
    }

    public void requestPickup() {
        pickupRequested = true;
    }

    public void requestDrop() {
        dropRequested = true;
    }

    public boolean consumePickupRequest() {
        boolean r = pickupRequested;
        pickupRequested = false;
        return r;
    }

    public boolean consumeDropRequest() {
        boolean r = dropRequested;
        dropRequested = false;
        return r;
    }

    public Array<Attack> drainAttacks(Array<Attack> out) {
        out.addAll(pendingAttacks);
        pendingAttacks.clear();
        return out;
    }

    public void stop() {
        moveIntent.setZero();
        moving = false;
        interactRequested = false;
        attackRequested = false;
        pickupRequested = false;
        dropRequested = false;
    }

    @Override
    public void update(float delta) {
        inventory.update(delta);
        if (attackRequested) {
            attackRequested = false;
            Attack a = inventory.attack(position, facing);
            if (a != null) pendingAttacks.add(a);
        }
        updateMovement(delta);
    }

    // iwan: [GERAK] inti gerak MC: arah dinormalkan, hadap diperbarui, posisi digeser dengan kecepatan x waktu
    private void updateMovement(float delta) {
        if (moveIntent.isZero()) {
            moving = false;
            stateTime = 0f;
            return;
        }
        moveIntent.nor();
        // iwan: [GERAK] tentukan MC menghadap atas/bawah/kiri/kanan dari arah jalan
        facing = Direction.fromVector(moveIntent.x, moveIntent.y, facing);

        float startX = hitbox.x;
        float startY = hitbox.y;
        if (collision != null) {
            // iwan: [GERAK] geser MC lewat CollisionSystem supaya tidak tembus tembok
            collision.move(hitbox, moveIntent.x * speed * delta, moveIntent.y * speed * delta, this);
        } else {
            hitbox.x += moveIntent.x * speed * delta;
            hitbox.y += moveIntent.y * speed * delta;
        }
        syncPositionFromHitbox();

        moving = Math.abs(hitbox.x - startX) > 0.001f || Math.abs(hitbox.y - startY) > 0.001f;
        stateTime = moving ? stateTime + delta : 0f;
        moveIntent.setZero();
    }

    @Override
    public void render(SpriteBatch batch) {
        if (sprites == null) return;
        float x = Math.round(position.x);
        float y = Math.round(position.y);
        TextureRegion shadow = sprites.getShadow();
        if (shadow != null) {
            batch.draw(shadow, x - shadow.getRegionWidth() / 2f, y - 1);
        }
        // iwan: [GERAK] pilih frame animasi jalan sesuai arah hadap
        TextureRegion frame = sprites.frame(facing, moving, stateTime);
        batch.draw(frame, x - frame.getRegionWidth() / 2f, y - 1);
    }

    // iwan: [INTERAKSI] kotak kecil di depan MC; benda yang kena kotak ini bisa diinteraksi
    public Rectangle getInteractionProbe() {
        float reach = Constants.INTERACT_REACH;
        switch (facing) {
            case UP:
                probe.set(position.x - 6f, hitbox.y + hitbox.height, 12f, reach + 4f);
                break;
            case DOWN:
                probe.set(position.x - 6f, hitbox.y - reach, 12f, reach);
                break;
            case LEFT:
                probe.set(hitbox.x - reach, hitbox.y - 2f, reach, 14f);
                break;
            default:
                probe.set(hitbox.x + hitbox.width, hitbox.y - 2f, reach, 14f);
                break;
        }
        return probe;
    }

    public Health getHealth() { return health; }

    public Inventory getInventory() {
        return inventory;
    }

    public Direction getFacing() {
        return facing;
    }

    public void setFacing(Direction facing) {
        this.facing = facing;
    }

    public boolean isMoving() {
        return moving;
    }

    public float getSpeed() {
        return speed;
    }

    public void setSpeed(float speed) {
        if (speed < 0) throw new IllegalArgumentException("speed tidak boleh negatif");
        this.speed = speed;
    }
}
