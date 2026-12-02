package com.kelompok7.lastremnant.boss;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.kelompok7.lastremnant.entity.Direction;

public class Flashlight {

    public static final float MAX_CHARGE = 2.6f;
    public static final float RECHARGE_RATE = 0.55f;
    public static final float MIN_TO_START = 0.5f;
    public static final float RANGE = 64f;
    public static final float HALF_ANGLE = 28f;

    private final TextureRegion cone;
    private final TextureRegion held;
    private float charge = MAX_CHARGE;
    private boolean owned;
    private boolean on;
    private boolean mustRelease;
    private float flicker;

    public Flashlight(TextureRegion cone, TextureRegion held) {
        this.cone = cone;
        this.held = held;
    }

    public void give() {
        owned = true;
        mustRelease = false;
        charge = MAX_CHARGE;
    }

    public void take() {
        owned = false;
        on = false;
    }

    public boolean isOwned() {
        return owned;
    }

    public boolean isOn() {
        return on;
    }

    public float getCharge() {
        return charge / MAX_CHARGE;
    }

    public void update(float delta, boolean wantOn) {
        flicker += delta;
        if (!owned) {
            on = false;
            return;
        }
        if (!wantOn) mustRelease = false;
        if (on && wantOn) {
            charge = Math.max(0f, charge - delta);
            if (charge <= 0f) {
                on = false;
                mustRelease = true;
            }
        } else {
            charge = Math.min(MAX_CHARGE, charge + RECHARGE_RATE * delta);
            on = wantOn && !mustRelease && charge >= MIN_TO_START;
        }
    }

    // iwan: [PUZZLE] cek target ada dalam kerucut cahaya senter (jarak dan sudut dari arah hadap)
    public boolean covers(float ox, float oy, Direction facing, float tx, float ty) {
        if (!on) return false;
        float dx = tx - ox;
        float dy = ty - oy;
        float d2 = dx * dx + dy * dy;
        if (d2 > RANGE * RANGE) return false;
        if (d2 < 36f) return true;
        float angle = MathUtils.atan2(dy, dx) * MathUtils.radiansToDegrees;
        float diff = Math.abs(((angle - angleOf(facing)) % 360f + 540f) % 360f - 180f);
        return diff <= HALF_ANGLE;
    }

    public static float angleOf(Direction d) {
        switch (d) {
            case UP: return 90f;
            case DOWN: return 270f;
            case LEFT: return 180f;
            default: return 0f;
        }
    }

    public void render(SpriteBatch batch, float ox, float oy, Direction facing) {
        if (!on) return;
        float a = 0.75f + 0.1f * MathUtils.sin(flicker * 31f);
        if (charge < 0.6f) a *= 0.55f + 0.45f * Math.abs(MathUtils.sin(flicker * 20f));
        float rot = angleOf(facing);
        if (cone != null) {
            batch.setColor(1f, 0.97f, 0.85f, a);
            batch.draw(cone, ox, oy - cone.getRegionHeight() / 2f, 0f, cone.getRegionHeight() / 2f,
                    cone.getRegionWidth(), cone.getRegionHeight(), 1f, 1f, rot);
        }
        if (held != null) {
            batch.setColor(1f, 1f, 1f, 1f);
            batch.draw(held, ox - 4f, oy - held.getRegionHeight() / 2f, 4f, held.getRegionHeight() / 2f,
                    held.getRegionWidth(), held.getRegionHeight(), 1f, 1f, rot);
        }
        batch.setColor(1f, 1f, 1f, 1f);
    }
}
