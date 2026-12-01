package com.kelompok7.lastremnant.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.kelompok7.lastremnant.assets.GameAssets;
import com.kelompok7.lastremnant.puzzle.DialLock;

public class PuzzleUI {
    private static final float SCALE = 2f;
    private static final float PANEL_W = 144f * SCALE;
    private static final float PANEL_H = 72f * SCALE;
    private static final float EMBLEM = 32f * SCALE;
    private static final float HIGHLIGHT = 36f * SCALE;
    private static final float CELL = 36f * SCALE;
    private static final float TURN_TIME = 0.22f;
    private static final float SOLVED_DELAY = 1.2f;
    private static final String[] NAMES_3 = {"KIRI", "TENGAH", "KANAN"};
    private static final String[] EMBLEM_KEYS = {"puzzle_emblem_kenang", "puzzle_emblem_sesal", "puzzle_emblem_rindu"};

    private final UiStyles st;
    private final GameAssets assets;
    private final Table root = new Table();
    private final Label titleLabel;
    private final Label statusLabel;
    private final Table dialRow = new Table();
    private final Table nameRow = new Table();
    private final Drawable highlight;
    private final Array<Image> emblems = new Array<>();
    private final Array<Image> highlights = new Array<>();
    private final Array<Label> names = new Array<>();
    private int[] turns = new int[0];

    private DialLock lock;
    private Runnable onSolved;
    private boolean open;
    private boolean solving;

    public PuzzleUI(Stage stage, UiStyles st, GameAssets assets) {
        this.st = st;
        this.assets = assets;
        highlight = new TextureRegionDrawable(assets.region("puzzle_dial_sel"));

        titleLabel = new Label("", st.warm);
        statusLabel = new Label("", st.accent);

        Stack box = new Stack();
        box.add(new Image(new TextureRegionDrawable(assets.region("puzzle_panel"))));
        Table overlay = new Table();
        overlay.add(dialRow).padBottom(2f * SCALE);
        box.add(overlay);

        Table window = new Table();
        window.setBackground(st.panel);
        window.pad(14, 18, 12, 18);
        window.add(titleLabel).left().row();
        window.add(new Label("Tiga lambang amulet terpasang di tutupnya. Tanda merah menunjukkan arahnya.", st.dim))
                .left().padTop(2).row();
        window.add(box).size(PANEL_W, PANEL_H).padTop(10).row();
        window.add(nameRow).padTop(6).row();
        window.add(statusLabel).height(16).padTop(4).row();

        Label resetLabel = new Label(UiStyles.escape("ULANG  [R]"), st.warm);
        Table resetButton = new Table();
        resetButton.setBackground(st.tag);
        resetButton.pad(3, 10, 4, 10);
        resetButton.add(resetLabel);
        resetButton.setTouchable(Touchable.enabled);
        resetButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                reset();
            }
        });
        window.add(resetButton).padTop(4).row();
        window.add(new Label(UiStyles.escape("[A/D] Pilih   [E / klik] Putar   [1-3] Putar langsung   [R] Ulang   [Esc] Tutup"), st.dim))
                .left().padTop(6);

        root.setFillParent(true);
        root.setBackground(st.solid(new Color(0.02f, 0.01f, 0.04f, 0.78f)));
        root.setTouchable(Touchable.enabled);
        root.add(window);
        root.setVisible(false);
        stage.addActor(root);
    }

    public void show(DialLock lock, String title, Runnable onSolved) {
        this.lock = lock;
        this.onSolved = onSolved;
        this.solving = false;
        this.open = true;
        titleLabel.setText(UiStyles.escape(title));
        statusLabel.setText("");
        buildDials();
        refresh();
        root.setVisible(true);
        root.clearActions();
        root.addAction(Actions.sequence(Actions.alpha(0f), Actions.fadeIn(0.18f)));
    }

    public void hide() {
        open = false;
        root.clearActions();
        root.setVisible(false);
    }

    public void moveSelection(int delta) {
        if (!canInput()) return;
        int before = lock.getSelected();
        lock.moveSelection(delta);
        if (lock.getSelected() != before) {
            assets.play("select", 0.4f, 1.2f);
            refresh();
        }
    }

    public void rotateSelected() {
        if (canInput()) rotate(lock.getSelected());
    }

    // iwan: [PUZZLE] klik/tekan: putar logika lambang lalu animasikan gambar -90 derajat
    public void rotate(int dial) {
        if (!canInput() || dial < 0 || dial >= lock.getDialCount()) return;
        lock.select(dial);
        if (!lock.rotate(dial)) return;
        assets.play("dial", 0.8f, 0.9f + 0.1f * dial);
        statusLabel.setText("");

        turns[dial]++;
        Image e = emblems.get(dial);
        e.clearActions();
        e.addAction(Actions.rotateTo(-90f * turns[dial], TURN_TIME, Interpolation.swingOut));
        refresh();
        if (lock.isSolved()) startSolved();
    }

    // iwan: [PUZZLE] animasi semua lambang kembali ke atas
    public void reset() {
        if (!canInput()) return;
        lock.reset();
        for (int i = 0; i < emblems.size; i++) {
            turns[i] = 0;
            Image e = emblems.get(i);
            e.clearActions();
            e.addAction(Actions.rotateTo(0f, TURN_TIME * 1.5f, Interpolation.pow2Out));
        }
        assets.play("select", 0.6f, 0.7f);
        statusLabel.setText("Semua lambang kembali ke atas.");
        refresh();
    }

    public boolean isOpen() {
        return open;
    }

    public boolean isSolving() {
        return solving;
    }

    private boolean canInput() {
        return open && !solving && lock != null;
    }

    private void startSolved() {
        solving = true;
        refresh();
        statusLabel.setText("Klik... ketiga lambang menyala. Kotaknya terbuka.");
        root.addAction(Actions.sequence(
                Actions.delay(TURN_TIME),
                Actions.run(() -> {
                    assets.play("unlock", 0.9f, 1f);
                    for (Image e : emblems) {
                        e.addAction(Actions.sequence(Actions.color(UiStyles.WARM, 0.25f), Actions.color(Color.WHITE, 0.45f)));
                    }
                }),
                Actions.delay(SOLVED_DELAY),
                Actions.run(() -> {
                    Runnable cb = onSolved;
                    onSolved = null;
                    if (cb != null) cb.run();
                })));
    }

    private void buildDials() {
        dialRow.clearChildren();
        nameRow.clearChildren();
        emblems.clear();
        highlights.clear();
        names.clear();
        int n = lock.getDialCount();
        turns = new int[n];
        for (int i = 0; i < n; i++) {
            final int index = i;

            Image emblem = new Image(new TextureRegionDrawable(assets.region(EMBLEM_KEYS[i % EMBLEM_KEYS.length])));
            emblem.setSize(EMBLEM, EMBLEM);
            emblem.setOrigin(EMBLEM / 2f, EMBLEM / 2f);
            emblem.setRotation(0f);
            Image ring = new Image(highlight);

            Stack dial = new Stack();
            dial.add(new Container<>(emblem).size(EMBLEM));
            dial.add(new Container<>(ring).size(HIGHLIGHT));
            dial.setTouchable(Touchable.enabled);
            dial.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    rotate(index);
                }
            });
            dialRow.add(dial).size(CELL);
            emblems.add(emblem);
            highlights.add(ring);

            Label name = new Label(n == 3 ? NAMES_3[i] : String.valueOf(i + 1), st.dim);
            name.setAlignment(Align.center);
            nameRow.add(name).width(CELL).center();
            names.add(name);
        }
    }

    private void refresh() {
        for (int i = 0; i < emblems.size; i++) {
            boolean sel = i == lock.getSelected() && !solving;
            highlights.get(i).setVisible(sel);
            names.get(i).setStyle(sel ? st.warm : st.dim);
        }
    }
}
