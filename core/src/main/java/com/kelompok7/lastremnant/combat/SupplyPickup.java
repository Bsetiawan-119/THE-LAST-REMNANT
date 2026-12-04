package com.kelompok7.lastremnant.combat;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.kelompok7.lastremnant.entity.Entity;
import com.kelompok7.lastremnant.entity.Interactable;
import com.kelompok7.lastremnant.entity.InteractionContext;

// [W5 Iqbal] perlengkapan yang tergeletak di lantai
public class SupplyPickup extends Entity implements Interactable {
    private final Supply supply;
    private final int amount;
    private final String takenFlag;
    private final Rectangle interactBounds = new Rectangle();
    private final TextureRegion sprite;
    private final TextureRegion shadow;
    private WeaponSystem owner;
    private float time;

    public SupplyPickup(Supply supply, int amount, String takenFlag, float x, float y,
                        TextureRegion sprite, TextureRegion shadow) {
        super(x, y, 12f, 8f);
        if (supply == null) throw new IllegalArgumentException("perlengkapan null");
        this.supply = supply;
        this.amount = amount > 0 ? amount : supply.getDefaultAmount();
        this.takenFlag = takenFlag;
        this.sprite = sprite;
        this.shadow = shadow;
        time = MathUtils.random(2f);
    }

    @Override
    public void update(float delta) {
        time += delta;
    }

    @Override
    public void render(SpriteBatch batch) {
        float x = Math.round(position.x);
        float y = Math.round(position.y);
        if (shadow != null) batch.draw(shadow, x - shadow.getRegionWidth() / 2f, y - 1);
        if (sprite == null) return;
        float bob = Math.round(MathUtils.sin(time * 3f) * 1.2f);
        batch.draw(sprite, x - sprite.getRegionWidth() / 2f, y + 1 + bob);
    }

    public float distance2(float px, float py) {
        float dx = position.x - px;
        float dy = position.y + 3f - py;
        return dx * dx + dy * dy;
    }

    public String describe() {
        return "Pakai " + supply.getDisplayName().toLowerCase();
    }

    public Supply getSupply() {
        return supply;
    }

    public int getAmount() {
        return amount;
    }

    public String getTakenFlag() {
        return takenFlag;
    }

    void setOwner(WeaponSystem owner) {
        this.owner = owner;
    }

    @Override
    public Rectangle getInteractBounds() {
        return interactBounds.set(position.x - 8f, position.y - 4f, 16f, 14f);
    }

    @Override
    public String getInteractLabel(InteractionContext ctx) {
        return describe();
    }

    @Override
    public Vector2 getIndicatorPosition(Vector2 out) {
        return out.set(position.x, position.y + 14f);
    }

    @Override
    public void interact(InteractionContext ctx) {
        if (owner != null) owner.useSupply(ctx.getPlayer(), this);
    }
}
