package com.kelompok7.lastremnant.world;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.kelompok7.lastremnant.dialogue.Dialogue;
import com.kelompok7.lastremnant.dialogue.FlagQuery;
import com.kelompok7.lastremnant.entity.Entity;
import com.kelompok7.lastremnant.entity.Interactable;
import com.kelompok7.lastremnant.entity.InteractionContext;

public class InspectPoint extends Entity implements Interactable {
    private final Rectangle bounds = new Rectangle();
    private final String dialogueId;
    private final String label;
    private final String setFlag;
    private final String requiresFlag;
    private final FlagQuery flags;
    private final String doneFlag;
    private final String doneText;

    public InspectPoint(Rectangle area, String dialogueId, String label,
                        String setFlag, String requiresFlag, FlagQuery flags) {
        this(area, dialogueId, label, setFlag, requiresFlag, null, null, flags);
    }

    public InspectPoint(Rectangle area, String dialogueId, String label, String setFlag, String requiresFlag,
                        String doneFlag, String doneText, FlagQuery flags) {
        super(area.x + area.width / 2f, area.y, area.width, area.height);
        if (dialogueId == null || dialogueId.isEmpty()) throw new IllegalArgumentException("dialogueId wajib diisi");
        bounds.set(area);
        this.dialogueId = dialogueId;
        this.label = label == null ? "Periksa" : label;
        this.setFlag = emptyToNull(setFlag);
        this.requiresFlag = emptyToNull(requiresFlag);
        this.flags = flags;
        this.doneFlag = emptyToNull(doneFlag);
        this.doneText = emptyToNull(doneText);
    }

    public static InspectPoint fromSpawn(World.Spawn s, FlagQuery flags) {
        return new InspectPoint(s.bounds(new Rectangle()), s.prop("dialogueId"), s.prop("label"),
                s.prop("setFlag"), s.prop("requiresFlag"), s.prop("doneFlag"), s.prop("doneText"), flags);
    }

    private static String emptyToNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }

    @Override
    public void update(float delta) {
    }

    @Override
    public void render(SpriteBatch batch) {
    }

    @Override
    // iwan: [PUZZLE] titik periksa baru bisa dipakai kalau flag requiresFlag sudah ada
    public boolean canInteract() {
        return requiresFlag == null || (flags != null && flags.hasFlag(requiresFlag));
    }

    @Override
    public Rectangle getInteractBounds() {
        return bounds;
    }

    @Override
    public String getInteractLabel(InteractionContext ctx) {
        return label;
    }

    @Override
    public Vector2 getIndicatorPosition(Vector2 out) {
        return out.set(bounds.x + bounds.width / 2f, bounds.y + bounds.height + 4f);
    }

    @Override
    // iwan: [PUZZLE] buka dialog teka-teki (laci, rak koran, kaset, sekring); kalau doneFlag ada, cukup tampil teks selesai
    public void interact(InteractionContext ctx) {
        if (isDone()) {
            String text = doneText != null ? doneText : "Tidak ada lagi yang perlu diperiksa di sini.";
            ctx.startDialogue(Dialogue.linear("selesai_" + dialogueId, "narrator", text), null);
            return;
        }
        ctx.startDialogue(dialogueId, setFlag == null ? null : () -> ctx.getStory().setFlag(setFlag));
    }

    public boolean isDone() {
        return doneFlag != null && flags != null && flags.hasFlag(doneFlag);
    }

    public String getDialogueId() {
        return dialogueId;
    }

    public String getSetFlag() {
        return setFlag;
    }
}
