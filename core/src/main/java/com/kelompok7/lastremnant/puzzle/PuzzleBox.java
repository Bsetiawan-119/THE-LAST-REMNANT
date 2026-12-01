package com.kelompok7.lastremnant.puzzle;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.kelompok7.lastremnant.dialogue.Dialogue;
import com.kelompok7.lastremnant.dialogue.FlagQuery;
import com.kelompok7.lastremnant.entity.Entity;
import com.kelompok7.lastremnant.entity.Interactable;
import com.kelompok7.lastremnant.entity.InteractionContext;
import com.kelompok7.lastremnant.world.World;

public class PuzzleBox extends Entity implements Interactable {
    private final DialLock lock;
    private final FlagQuery flags;
    private final String solvedFlag;
    private final String rewardDialogueId;
    private final String label;
    private final String title;
    private final String doneText;
    private final TextureRegion closedSprite;
    private final TextureRegion openSprite;
    private final Rectangle bounds = new Rectangle();

    public PuzzleBox(Rectangle area, DialLock lock, FlagQuery flags, String solvedFlag, String rewardDialogueId,
                     String label, String title, String doneText,
                     TextureRegion closedSprite, TextureRegion openSprite) {
        super(area.x + area.width / 2f, area.y, area.width, area.height);
        if (lock == null) throw new IllegalArgumentException("kunci kotak wajib ada");
        if (flags == null) throw new IllegalArgumentException("flags wajib ada");
        if (solvedFlag == null || solvedFlag.trim().isEmpty()) throw new IllegalArgumentException("solvedFlag wajib diisi");
        bounds.set(area);
        this.lock = lock;
        this.flags = flags;
        this.solvedFlag = solvedFlag.trim();
        this.rewardDialogueId = emptyToNull(rewardDialogueId);
        this.label = label == null ? "Periksa kotak" : label;
        this.title = title == null ? "KOTAK BERKUNCI" : title;
        this.doneText = doneText == null ? "Kotaknya sudah terbuka." : doneText;
        this.closedSprite = closedSprite;
        this.openSprite = openSprite;
    }

    public static PuzzleBox fromSpawn(World.Spawn s, FlagQuery flags, TextureRegion closed, TextureRegion open) {
        return new PuzzleBox(s.bounds(new Rectangle()), DialLock.parse(s.prop("answer")), flags,
                s.prop("solvedFlag"), s.prop("dialogueId"), s.prop("label"), s.prop("title"), s.prop("doneText"),
                closed, open);
    }

    private static String emptyToNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }

    // iwan: [PUZZLE] kotak dianggap terbuka kalau flag solvedFlag (kotak_r5_terbuka) sudah ada
    public boolean isSolved() {
        return flags.hasFlag(solvedFlag);
    }

    @Override
    public void update(float delta) {
    }

    @Override
    public void render(SpriteBatch batch) {
        TextureRegion r = isSolved() && openSprite != null ? openSprite : closedSprite;
        if (r == null) return;

        batch.draw(r, Math.round(position.x - r.getRegionWidth() / 2f), Math.round(position.y + 6f));
    }

    @Override
    public Rectangle getInteractBounds() {
        return bounds;
    }

    @Override
    public String getInteractLabel(InteractionContext ctx) {
        return isSolved() ? "Lihat kotak yang terbuka" : label;
    }

    @Override
    public Vector2 getIndicatorPosition(Vector2 out) {
        return out.set(bounds.x + bounds.width / 2f, bounds.y + bounds.height + 8f);
    }

    @Override
    // iwan: [PUZZLE] E pada kotak: kalau sudah terbuka tampil teks, kalau belum buka layar teka-teki
    public void interact(InteractionContext ctx) {
        if (isSolved()) {
            ctx.startDialogue(Dialogue.linear("kotak_terbuka_" + solvedFlag, "narrator", doneText), null);
            return;
        }
        lock.reset();
        ctx.openPuzzle(this);
    }

    public DialLock getLock() {
        return lock;
    }

    public String getSolvedFlag() {
        return solvedFlag;
    }

    public String getRewardDialogueId() {
        return rewardDialogueId;
    }

    public String getTitle() {
        return title;
    }
}
