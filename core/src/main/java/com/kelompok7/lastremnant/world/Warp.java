package com.kelompok7.lastremnant.world;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.kelompok7.lastremnant.dialogue.Dialogue;
import com.kelompok7.lastremnant.dialogue.FlagQuery;
import com.kelompok7.lastremnant.entity.Direction;
import com.kelompok7.lastremnant.entity.Entity;
import com.kelompok7.lastremnant.entity.Interactable;
import com.kelompok7.lastremnant.entity.InteractionContext;
import java.util.function.Function;

public class Warp extends Entity implements Interactable {
    private final String label;
    private final float targetX;
    private final float targetY;
    private final Direction targetFacing;
    private final Rectangle bounds = new Rectangle();
    private final String requiresFlag;
    private final String lockedText;
    private final String lockedLabel;
    private final String trigger;
    private final FlagQuery flags;

    public Warp(Rectangle area, String label, float targetX, float targetY, Direction targetFacing) {
        this(area, label, targetX, targetY, targetFacing, null, null, null, null, null);
    }

    public Warp(Rectangle area, String label, float targetX, float targetY, Direction targetFacing,
                String requiresFlag, String lockedText, String lockedLabel, String trigger, FlagQuery flags) {
        super(area.x + area.width / 2f, area.y, area.width, area.height);
        this.bounds.set(area);
        this.label = label == null ? "Masuk" : label;
        this.targetX = targetX;
        this.targetY = targetY;
        this.targetFacing = targetFacing;
        this.requiresFlag = emptyToNull(requiresFlag);
        this.lockedText = emptyToNull(lockedText);
        this.lockedLabel = emptyToNull(lockedLabel);
        this.trigger = emptyToNull(trigger);
        this.flags = flags;
    }

    public static Warp fromSpawn(World.Spawn s, Function<String, World.Spawn> lookup) {
        return fromSpawn(s, lookup, null);
    }

    public static Warp fromSpawn(World.Spawn s, Function<String, World.Spawn> lookup, FlagQuery flags) {
        World.Spawn target = lookup.apply(s.prop("target"));
        if (target == null) {
            throw new IllegalArgumentException("Warp '" + s.name + "': target '" + s.prop("target") + "' tidak ada di peta");
        }
        Direction facing = Direction.parse(target.prop("facing"), Direction.parse(s.prop("facing"), Direction.DOWN));
        return new Warp(s.bounds(new Rectangle()), s.prop("label"), target.x, target.y, facing,
                s.prop("requiresFlag"), s.prop("lockedText"), s.prop("lockedLabel"), s.prop("trigger"), flags);
    }

    private static String emptyToNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }

    // iwan: [PUZZLE] pintu ruangan terkunci sampai flag kunci (key_perunggu, key_perak, dst.) didapat
    public boolean isLocked() {
        return requiresFlag != null && (flags == null || !flags.hasFlag(requiresFlag));
    }

    @Override
    public void update(float delta) {
    }

    @Override
    public void render(SpriteBatch batch) {
    }

    @Override
    public Rectangle getInteractBounds() {
        return bounds;
    }

    @Override
    public String getInteractLabel(InteractionContext ctx) {
        if (isLocked()) return lockedLabel != null ? lockedLabel : label + " (terkunci)";
        return label;
    }

    @Override
    public Vector2 getIndicatorPosition(Vector2 out) {
        return out.set(bounds.x + bounds.width / 2f, bounds.y + bounds.height + 6f);
    }

    @Override
    // iwan: [PUZZLE] pintu: kalau terkunci tampil teks terkunci, kalau tidak pindahkan MC ke ruangan tujuan
    public void interact(InteractionContext ctx) {
        if (isLocked()) {
            String text = lockedText != null ? lockedText : "Terkunci.";
            ctx.startDialogue(Dialogue.linear("terkunci_" + requiresFlag, "zentra", text), null);
            return;
        }
        ctx.teleportPlayer(targetX, targetY, targetFacing);
        // iwan: [PUZZLE] pintu dengan trigger=wave memunculkan gelombang Penghapus saat keluar ruangan
        if (trigger != null) ctx.onWarpTrigger(trigger, targetX, targetY);
    }

    public float getTargetX() {
        return targetX;
    }

    public float getTargetY() {
        return targetY;
    }

    public Direction getTargetFacing() {
        return targetFacing;
    }

    public String getRequiresFlag() {
        return requiresFlag;
    }

    public String getTrigger() {
        return trigger;
    }
}
