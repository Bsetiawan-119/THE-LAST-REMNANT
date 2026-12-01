package com.kelompok7.lastremnant.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;

public class BossBar {

    private static final float BAR_W = 220f;
    private static final float BAR_H = 6f;
    private static final float LIGHT_W = 90f;

    private final Image singOverlay;
    private final Image dreamOverlay;
    private final Label dreamClock;
    private final Table root = new Table();
    private final Label phaseLabel;
    private final Label hpLabel;
    private final Image barFill;
    private final Table bar;
    private final Cell<Image> fillCell;
    private final Table lightRow = new Table();
    private final Label lightLabel;
    private final Image lightFill;
    private final Table lightBar;
    private final Cell<Image> lightCell;
    private final Label.LabelStyle warmStyle;
    private final Label.LabelStyle dimStyle;
    private float shown = 1f;
    private float target = 1f;
    private float time;
    private boolean singing;

    public BossBar(Stage stage, UiStyles st) {
        singOverlay = new Image(st.solid(new Color(0.08f, 0.02f, 0.12f, 1f)));
        singOverlay.setFillParent(true);
        singOverlay.setTouchable(Touchable.disabled);
        singOverlay.getColor().a = 0f;
        stage.addActor(singOverlay);

        dreamOverlay = new Image(st.solid(new Color(1f, 0.62f, 0.32f, 1f)));
        dreamOverlay.setFillParent(true);
        dreamOverlay.setTouchable(Touchable.disabled);
        dreamOverlay.getColor().a = 0f;
        stage.addActor(dreamOverlay);

        dreamClock = new Label("16.40", st.warm);
        dreamClock.setFontScale(2f);
        dreamClock.setVisible(false);
        Table clock = new Table();
        clock.setFillParent(true);
        clock.setTouchable(Touchable.disabled);
        clock.top().right().pad(70, 0, 0, 24);
        clock.add(dreamClock);
        stage.addActor(clock);

        warmStyle = st.warm;
        dimStyle = st.dim;
        phaseLabel = new Label("", st.dim);
        hpLabel = new Label("", st.body);
        bar = new Table();
        bar.setBackground(st.solid(new Color(0.1f, 0.08f, 0.14f, 1f)));
        barFill = new Image(st.solid(new Color(0.85f, 0.3f, 0.32f, 1f)));
        fillCell = bar.add(barFill).size(BAR_W, BAR_H).expandX().left();

        lightLabel = new Label("Senter [L]", st.dim);
        lightBar = new Table();
        lightBar.setBackground(st.solid(new Color(0.1f, 0.08f, 0.14f, 1f)));
        lightFill = new Image(st.solid(new Color(1f, 0.9f, 0.55f, 1f)));
        lightCell = lightBar.add(lightFill).size(LIGHT_W, 4f).expandX().left();
        lightRow.add(lightLabel).padRight(8);
        lightRow.add(lightBar).width(LIGHT_W).height(4f);
        lightRow.setVisible(false);

        Table box = new Table();
        box.setBackground(st.panel);
        box.pad(6, 12, 6, 12);
        box.add(new Label("SANG EXITIUM", st.warm)).left();
        box.add(phaseLabel).right().expandX().row();
        box.add(bar).colspan(2).width(BAR_W).height(BAR_H).padTop(4).row();
        box.add(hpLabel).left().padTop(4);
        box.add(lightRow).right().padTop(4);

        root.setFillParent(true);
        root.setTouchable(Touchable.disabled);
        root.top().padTop(10);
        root.add(box);
        root.setVisible(false);
        stage.addActor(root);
    }

    public void show() {
        if (root.isVisible()) return;
        root.setVisible(true);
        root.clearActions();
        root.addAction(Actions.sequence(Actions.alpha(0f), Actions.fadeIn(0.4f)));
    }

    public void hide() {
        root.setVisible(false);
        setSinging(false);
        setDream(false);
    }

    public void setPhase(String title) {
        phaseLabel.setText(title == null ? "" : title);
    }

    public void setProgress(float value) {
        target = MathUtils.clamp(value, 0f, 1f);
    }

    public void setPlayerHp(int current, int max) {
        hpLabel.setText("Darah Zentra  " + current + " / " + max);
    }

    public void setSinging(boolean on) {
        singing = on;
        if (!on) singOverlay.getColor().a = 0f;
    }

    public void setDream(boolean on) {
        dreamOverlay.clearActions();
        dreamOverlay.addAction(Actions.alpha(on ? 0.22f : 0f, 0.8f));
        dreamClock.setVisible(on);
    }

    public void setFlashlight(boolean owned, float charge, boolean on) {
        lightRow.setVisible(owned);
        if (!owned) return;
        lightCell.width(Math.max(0.5f, LIGHT_W * MathUtils.clamp(charge, 0f, 1f)));
        lightBar.invalidate();
        lightFill.setColor(on ? 1f : 0.7f, on ? 1f : 0.65f, on ? 1f : 0.5f, 1f);
        lightLabel.setStyle(on ? warmStyle : dimStyle);
    }

    public void update(float delta) {
        time += delta;
        shown += (target - shown) * Math.min(1f, delta * 6f);
        fillCell.width(Math.max(0.5f, BAR_W * shown));
        bar.invalidate();
        if (singing) singOverlay.getColor().a = 0.38f + 0.12f * MathUtils.sin(time * 4f);
    }

    public boolean isVisible() {
        return root.isVisible();
    }
}
