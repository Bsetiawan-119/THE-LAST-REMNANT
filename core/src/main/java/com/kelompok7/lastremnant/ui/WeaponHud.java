package com.kelompok7.lastremnant.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.kelompok7.lastremnant.combat.Health;
import com.kelompok7.lastremnant.combat.Inventory;
import com.kelompok7.lastremnant.combat.RangedWeapon;
import com.kelompok7.lastremnant.combat.Weapon;

import java.util.function.Function;

/**
 * [W5 Iqbal] HUD senjata di kiri bawah layar:
 * darah (HP), rompi, slot senjata (slot 1 = pisau) dan peluru senjata yang sedang dipegang.
 */
public class WeaponHud {
    private static final Color HP_FULL = new Color(0xE0504AFF);
    private static final Color HP_LOW = new Color(0xFF8A3CFF);
    private static final Color ARMOR = new Color(0x6CA8F0FF);
    private static final Color BAR_BG = new Color(0.08f, 0.06f, 0.12f, 0.9f);
    private static final Color SLOT_BG = new Color(0.08f, 0.06f, 0.12f, 0.85f);
    private static final Color SLOT_ACTIVE = new Color(0x5CE6DCFF);
    private static final float BAR_W = 84f;

    private final UiStyles st;
    private final Function<String, TextureRegion> regions;
    private final Inventory inventory;
    private final Health health;

    private final Table root = new Table();
    private final Table panel = new Table();
    private final Label hpText;
    private final Label armorText;
    private final Table hpBar = new Table();
    private final Table armorBar = new Table();
    private final Table armorRow = new Table();
    private final Table slotRow = new Table();
    private final Label weaponName;
    private final Label ammoLabel;

    /** ringkasan keadaan terakhir; tampilan hanya disusun ulang kalau ada yang berubah */
    private String lastState = "";

    public WeaponHud(Stage stage, UiStyles st, Function<String, TextureRegion> regions,
                     Inventory inventory, Health health) {
        this.st = st;
        this.regions = regions;
        this.inventory = inventory;
        this.health = health;

        hpText = new Label("", st.body);
        armorText = new Label("", st.body);
        weaponName = new Label("", st.warm);
        ammoLabel = new Label("", st.accent);

        panel.setBackground(st.panel);
        panel.pad(6, 9, 7, 10);

        Table hpRow = new Table();
        hpRow.add(new Label("HP", st.warm)).width(24).left();
        hpRow.add(hpBar).size(BAR_W, 6).left();
        hpRow.add(hpText).left().padLeft(6);
        panel.add(hpRow).left().row();

        armorRow.add(new Label("RP", st.dim)).width(24).left();
        armorRow.add(armorBar).size(BAR_W, 4).left();
        armorRow.add(armorText).left().padLeft(6);
        panel.add(armorRow).left().padTop(2).row();

        panel.add(slotRow).left().padTop(5).row();

        Table info = new Table();
        info.add(weaponName).left();
        info.add(ammoLabel).left().padLeft(8);
        panel.add(info).left().padTop(3);

        root.setFillParent(true);
        root.setTouchable(Touchable.disabled);
        root.pad(10);
        root.add(panel).expand().bottom().left();
        stage.addActor(root);

        refresh();
    }

    public void setVisible(boolean visible) {
        root.setVisible(visible);
    }

    public void update(float delta) {
        String state = stateKey();
        if (!state.equals(lastState)) refresh();
    }

    private String stateKey() {
        StringBuilder b = new StringBuilder();
        b.append(health.getCurrent()).append('/').append(health.getMaximum())
                .append('|').append(health.getArmor()).append('/').append(health.getMaxArmor())
                .append('|').append(inventory.getActiveIndex());
        for (int i = 0; i < inventory.getSlotCount(); i++) {
            Weapon w = inventory.getSlot(i);
            b.append('|').append(w == null ? "-" : w.getId());
            if (w != null && w.getAmmoText() != null) b.append(':').append(w.getAmmoText());
        }
        return b.toString();
    }

    private void refresh() {
        lastState = stateKey();

        // darah
        int hp = Math.max(0, health.getCurrent());
        int max = Math.max(1, health.getMaximum());
        fillBar(hpBar, hp / (float) max, hp * 3 <= max ? HP_LOW : HP_FULL, 6f);
        hpText.setText(hp + "/" + max);

        // rompi (hanya tampil kalau rompi bisa dipakai)
        boolean hasArmor = health.getMaxArmor() > 0;
        armorRow.setVisible(hasArmor);
        if (hasArmor) {
            int armor = Math.max(0, health.getArmor());
            fillBar(armorBar, armor / (float) health.getMaxArmor(), ARMOR, 4f);
            armorText.setText(armor + "/" + health.getMaxArmor());
        }

        // slot senjata
        slotRow.clearChildren();
        for (int i = 0; i < inventory.getSlotCount(); i++) {
            slotRow.add(slot(i)).size(22).padRight(4);
        }

        // senjata aktif + peluru
        Weapon active = inventory.getActive();
        weaponName.setText(active == null ? "" : UiStyles.escape(active.getDisplayName()));
        String ammo = active == null ? null : active.getAmmoText();
        ammoLabel.setText(ammo == null ? "" : UiStyles.escape(ammo));
        if (active instanceof RangedWeapon) {
            RangedWeapon r = (RangedWeapon) active;
            boolean empty = r.getLoaded() == 0 && !r.isReloading();
            ammoLabel.setStyle(empty ? st.warm : st.accent);
            if (empty) ammoLabel.setText(UiStyles.escape(ammo + "  [R] isi ulang"));
        }
        panel.pack();
    }

    private Stack slot(int index) {
        Weapon w = inventory.getSlot(index);
        boolean active = index == inventory.getActiveIndex();
        Stack s = new Stack();

        Table frame = new Table();
        frame.setBackground(st.solid(active ? SLOT_ACTIVE : UiStyles.INK));
        Table inner = new Table();
        inner.setBackground(st.solid(SLOT_BG));
        frame.add(inner).grow().pad(1);
        s.add(frame);

        if (w != null) {
            TextureRegion icon = regions.apply(w.getSpriteKey());
            if (icon != null) {
                Table iconBox = new Table();
                Image img = new Image(icon);
                if (!active) img.setColor(1f, 1f, 1f, 0.6f);
                iconBox.add(img).size(16);
                s.add(iconBox);
            }
        }

        Table number = new Table();
        Label n = new Label(String.valueOf(index + 1), active ? st.warm : st.dim);
        n.setFontScale(0.75f);
        number.add(n).expand().top().left().pad(0, 2, 0, 0);
        s.add(number);
        return s;
    }

    private void fillBar(Table bar, float ratio, Color color, float height) {
        ratio = Math.max(0f, Math.min(1f, ratio));
        bar.clearChildren();
        bar.setBackground(st.solid(BAR_BG));
        Drawable fill = st.solid(color);
        float w = Math.round(BAR_W * ratio);
        if (w > 0f) bar.add(new Image(fill)).size(w, height).left().expandX();
        else bar.add().expandX();
    }
}