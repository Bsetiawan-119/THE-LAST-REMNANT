package com.kelompok7.lastremnant.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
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
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.kelompok7.lastremnant.LastRemnantGame;
import com.kelompok7.lastremnant.assets.GameAssets;
import com.kelompok7.lastremnant.ui.UiStyles;
import com.kelompok7.lastremnant.util.Constants;

public class MainMenu extends ScreenAdapter {
    private static final int MOTES = 48;

    private final LastRemnantGame game;
    private final GameAssets assets;
    private final SpriteBatch batch;
    private final UiStyles st;

    private final OrthographicCamera bgCamera = new OrthographicCamera();
    private final FitViewport bgViewport = new FitViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, bgCamera);
    private final Stage stage;
    private final TextureRegion sky;
    private final Texture far;
    private final Texture near;
    private final TextureRegion pixel;

    private final Array<Label> itemLabels = new Array<>();
    private final Array<Image> itemCursors = new Array<>();
    private final Table controlsPanel = new Table();
    private final Image curtain;

    private final float[] moteX = new float[MOTES];
    private final float[] moteY = new float[MOTES];
    private final float[] moteSpeed = new float[MOTES];
    private final float[] motePhase = new float[MOTES];

    private final Array<String> items = new Array<>();
    private final Table menu = new Table();
    // pojok kanan atas: tombol MASUK (belum masuk) atau username + foto profil (sudah masuk)
    private final Table corner = new Table();
    private Label statusLabel;
    private Label noticeLabel;
    private boolean confirmNew;
    private int selected;
    private float time;
    private boolean leaving;

    public MainMenu(LastRemnantGame game) {
        this.game = game;
        this.assets = game.getAssets();
        this.batch = game.getBatch();
        this.st = new UiStyles(assets);
        this.stage = new Stage(new FitViewport(Constants.UI_WIDTH, Constants.UI_HEIGHT), batch);

        sky = assets.region(game.isLastDream() ? "menu_sky_dream" : "menu_sky");
        far = assets.texture("menu_far");
        near = assets.texture("menu_near");
        far.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.ClampToEdge);
        near.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.ClampToEdge);
        pixel = assets.region("pixel");
        for (int i = 0; i < MOTES; i++) resetMote(i, true);

        buildUi();
        curtain = st.fadeCurtain();
        stage.addActor(curtain);
    }

    private void buildUi() {
        Table root = new Table();
        root.setFillParent(true);
        root.pad(24, 40, 18, 40);

        String titleText = game.isLastDream() ? "THE LAST DREAM" : "THE LAST REMNANT";
        Label shadow = new Label(titleText, new Label.LabelStyle(st.font, UiStyles.INK));
        shadow.setFontScale(3f);
        Label title = new Label(titleText, st.warm);
        title.setFontScale(3f);
        Container<Label> shadowBox = new Container<>(shadow).padLeft(3).padTop(3);
        Stack titleStack = new Stack(shadowBox, new Container<>(title).padRight(3).padBottom(3));

        Table titleBlock = new Table();
        if (game.isLastDream()) {
            TextureRegion logo = assets.region("logo_dream");
            titleBlock.add(new Image(logo)).size(logo.getRegionWidth(), logo.getRegionHeight()).left().row();
        } else {
            titleBlock.add(titleStack).left().row();
        }
        titleBlock.add(new Label("Sebelum semuanya terlupakan.", st.body)).left().padTop(2).padLeft(2);

        rebuildMenu();

        statusLabel = new Label("", st.dim);
        noticeLabel = new Label("", st.accent);
        Table footer = new Table();
        footer.add(statusLabel).left().expandX();

        root.top().left();
        root.add(titleBlock).left().padTop(18).row();
        root.add(menu).left().padTop(30).padLeft(6).expandY().top().row();
        root.add(noticeLabel).left().padLeft(6).padBottom(6).row();
        root.add(footer).growX().bottom();
        stage.addActor(root);

        corner.setFillParent(true);
        corner.top().right().pad(14, 0, 0, 18);
        stage.addActor(corner);
        rebuildCorner();

        buildControlsPanel();
        select(0, false);
        refreshStatus();
    }

    private void rebuildMenu() {
        items.clear();
        if (game.getSaveStore().hasAnySave()) items.add("LANJUTKAN");
        items.add("MULAI BARU");
        items.add("PROFIL");
        items.add("KONTROL");
        items.add("KELUAR");
        menu.clearChildren();
        itemLabels.clear();
        itemCursors.clear();
        for (int i = 0; i < items.size; i++) {
            final int index = i;
            Image cursor = new Image(st.cursor);
            Label label = new Label(items.get(i), st.body);
            label.setFontScale(1.5f);
            label.setTouchable(Touchable.enabled);
            label.addListener(new ClickListener() {
                @Override
                public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                    if (pointer == -1 && index != selected && !controlsPanel.isVisible()) select(index, true);
                }

                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if (controlsPanel.isVisible()) return;
                    select(index, false);
                    activate();
                }
            });
            menu.add(cursor).size(12).padRight(8);
            menu.add(label).left().padBottom(6).row();
            itemCursors.add(cursor);
            itemLabels.add(label);
        }
        if (selected >= items.size) selected = 0;
        if (itemLabels.size > 0) select(selected, false);
    }

    private void refreshStatus() {
        if (statusLabel == null) return;
        com.kelompok7.lastremnant.cloud.AccountService acc = game.getAccount();
        String text;
        if (!acc.isCloudAvailable()) text = "Mode offline (Supabase belum diatur)";
        else if (acc.isLoggedIn()) text = "Masuk sebagai " + acc.getUsername() + " - progres tersimpan online";
        else text = "Belum masuk akun - progres hanya di laptop ini";
        String extra = acc.getStatus();
        statusLabel.setText(UiStyles.escape(extra == null || extra.isEmpty() ? text : text + "  |  " + extra));
    }

    private static final Color ONLINE = new Color(0x5BD67AFF);

    /** Isi pojok kanan atas sesuai status akun. Hanya ada di menu awal, tidak di dalam game. */
    private void rebuildCorner() {
        corner.clearChildren();
        com.kelompok7.lastremnant.cloud.AccountService acc = game.getAccount();
        Table badge = new Table();
        badge.setTouchable(Touchable.enabled);
        badge.pad(4, 10, 4, 4);
        final Color idle = new Color(0.05f, 0.04f, 0.09f, 0.55f);
        final Color hover = new Color(0.12f, 0.1f, 0.2f, 0.8f);
        badge.setBackground(st.solid(idle));

        Stack avatar = new Stack();
        if (acc.isLoggedIn()) {
            // SUDAH MASUK: username + foto profil kostum + titik hijau
            Table names = new Table();
            Label user = new Label(UiStyles.escape(acc.getUsername()), st.warm);
            user.setFontScale(1.15f);
            names.add(user).right().row();
            names.add(new Label("Profil", st.dim)).right();
            badge.add(names).right().padRight(8);
            // iwan: [COSTUM] foto profil di pojok kanan atas ikut kostum yang dipakai
            avatar.add(new Image(assets.region(game.getCostume().avatarKey)));
            avatar.add(new Image(assets.region("pp_ring_on")));
            Table dot = new Table();
            dot.setBackground(st.solid(UiStyles.INK));
            dot.add(new Image(st.solid(ONLINE))).size(6);
            dot.pad(1);
            avatar.add(new Container<>(dot).bottom().right());
            badge.add(avatar).size(36);
            badge.addListener(cornerClick(badge, null, idle, hover, () -> go(() -> new ProfileScreen(game))));
        } else {
            // BELUM MASUK: tombol MASUK + siluet abu-abu
            Label masuk = new Label("MASUK", st.warm);
            masuk.setFontScale(1.15f);
            Table btn = new Table();
            btn.setBackground(st.tag);
            btn.pad(3, 8, 3, 8);
            btn.add(masuk);
            badge.add(btn).padRight(8);
            avatar.add(new Image(assets.region("pp_guest")));
            avatar.add(new Image(assets.region("pp_ring_off")));
            badge.add(avatar).size(36);
            btn.setTouchable(Touchable.enabled);
            btn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if (!leaving && !controlsPanel.isVisible()) go(() -> new AccountScreen(game, false));
                }
            });
            badge.addListener(cornerClick(badge, btn, idle, hover, () -> go(() -> new ProfileScreen(game))));
        }
        corner.add(badge);
    }

    /** Klik badge = buka Profil. Klik di dalam {@code exclude} (tombol MASUK) diabaikan di sini. */
    private ClickListener cornerClick(Table badge, Actor exclude, Color idle, Color hover, Runnable action) {
        return new ClickListener() {
            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                if (fromActor == null || !fromActor.isDescendantOf(badge)) badge.setBackground(st.solid(hover));
            }

            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                if (toActor == null || !toActor.isDescendantOf(badge)) badge.setBackground(st.solid(idle));
            }

            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (exclude != null && event.getTarget() != null && event.getTarget().isDescendantOf(exclude)) return;
                if (!leaving && !controlsPanel.isVisible()) action.run();
            }
        };
    }

    private void buildControlsPanel() {
        String[][] rows = {
                {"W A S D / Panah", "Berjalan"},
                {"E / Spasi / Enter", "Bicara, periksa, lanjut dialog"},
                {"1 - 5", "Pilih jawaban dialog"},
                {"K", "Serang (pisau / pistol)"},
                {"Q / 1 - 3", "Ganti senjata"},
                {"R", "Isi ulang peluru"},
                {"F / G", "Ambil / jatuhkan senjata"},
                {"F5", "Simpan manual"},
                {"J / Tab", "Buka jurnal"},
                {"Esc", "Kembali ke menu"},
                {"F11", "Layar penuh"},
        };
        Table box = new Table();
        box.setBackground(st.panel);
        box.pad(14, 18, 12, 18);
        box.add(new Label("KONTROL", st.warm)).colspan(2).left().padBottom(10).row();
        for (String[] r : rows) {
            box.add(new Label(UiStyles.escape(r[0]), st.accent)).left().padRight(24).padBottom(4);
            box.add(new Label(UiStyles.escape(r[1]), st.body)).left().padBottom(4).row();
        }
        box.add(new Label(UiStyles.escape("[Esc / Enter] Tutup"), st.dim)).colspan(2).left().padTop(10);

        controlsPanel.setFillParent(true);
        controlsPanel.setBackground(st.solid(new Color(0.03f, 0.02f, 0.06f, 0.6f)));
        controlsPanel.setTouchable(Touchable.enabled);
        controlsPanel.add(box);
        controlsPanel.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                toggleControls(false);
            }
        });
        controlsPanel.setVisible(false);
        stage.addActor(controlsPanel);
    }

    @Override
    public void show() {
        InputMultiplexer mux = new InputMultiplexer(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                return handleKey(keycode);
            }
        }, stage);
        Gdx.input.setInputProcessor(mux);
        curtain.addAction(Actions.sequence(Actions.alpha(1f), Actions.fadeOut(0.9f)));
        game.getAccount().setListener(acc -> {
            if (leaving) return;
            refreshStatus();
            rebuildMenu();
            rebuildCorner();
        });
        game.restoreAccountOnce(() -> {
            if (leaving) return;
            refreshStatus();
            rebuildMenu();
            rebuildCorner();
        });
    }

    @Override
    public void render(float delta) {
        time += delta;
        ScreenUtils.clear(0.06f, 0.05f, 0.09f, 1f);

        bgViewport.apply();
        bgCamera.position.set(Constants.WORLD_WIDTH / 2f, Constants.WORLD_HEIGHT / 2f, 0f);
        bgCamera.update();
        batch.setProjectionMatrix(bgCamera.combined);
        batch.setColor(1f, 1f, 1f, 1f);
        batch.begin();
        batch.draw(sky, 0, 0);
        drawScrolling(far, time * 3f);
        drawMotes(delta);
        drawScrolling(near, time * 9f);
        batch.end();

        stage.getViewport().apply();
        stage.act(delta);
        stage.draw();
    }

    private void drawScrolling(Texture tex, float offset) {
        int src = MathUtils.floor(offset) % tex.getWidth();
        batch.draw(tex, 0, 0, (int) Constants.WORLD_WIDTH, (int) Constants.WORLD_HEIGHT,
                src, 0, (int) Constants.WORLD_WIDTH, (int) Constants.WORLD_HEIGHT, false, false);
    }

    private void drawMotes(float delta) {
        for (int i = 0; i < MOTES; i++) {
            moteY[i] += moteSpeed[i] * delta;
            if (moteY[i] > Constants.WORLD_HEIGHT + 4) resetMote(i, false);
            float sway = MathUtils.sin(time * 0.8f + motePhase[i]) * 6f;
            float life = moteY[i] / Constants.WORLD_HEIGHT;
            float alpha = MathUtils.clamp(0.9f - life * 0.8f, 0f, 1f) * (0.6f + 0.4f * MathUtils.sin(time * 3f + motePhase[i]));
            batch.setColor(0.55f, 1f, 0.95f, alpha);
            batch.draw(pixel, Math.round(moteX[i] + sway), Math.round(moteY[i]), 1f, 1f);
        }
        batch.setColor(1f, 1f, 1f, 1f);
    }

    private void resetMote(int i, boolean anywhere) {
        moteX[i] = MathUtils.random(0f, Constants.WORLD_WIDTH);
        moteY[i] = anywhere ? MathUtils.random(0f, Constants.WORLD_HEIGHT) : MathUtils.random(-30f, 0f);
        moteSpeed[i] = MathUtils.random(5f, 16f);
        motePhase[i] = MathUtils.random(MathUtils.PI2);
    }

    @Override
    public void resize(int width, int height) {
        bgViewport.update(width, height, false);
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void hide() {
        game.getAccount().setListener(null);
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        stage.dispose();
    }

    private boolean handleKey(int keycode) {
        if (leaving) return true;
        if (controlsPanel.isVisible()) {
            if (keycode == Keys.ESCAPE || keycode == Keys.ENTER || keycode == Keys.E || keycode == Keys.SPACE) {
                toggleControls(false);
            }
            return true;
        }
        switch (keycode) {
            case Keys.W:
            case Keys.UP:
                select((selected - 1 + items.size) % items.size, true);
                return true;
            case Keys.S:
            case Keys.DOWN:
                select((selected + 1) % items.size, true);
                return true;
            case Keys.ENTER:
            case Keys.NUMPAD_ENTER:
            case Keys.SPACE:
            case Keys.E:
                activate();
                return true;
            case Keys.ESCAPE:
                select(items.size - 1, true);
                return true;
            default:
                return false;
        }
    }

    private void select(int index, boolean sound) {
        selected = index;
        for (int i = 0; i < itemLabels.size; i++) {
            boolean on = i == index;
            itemLabels.get(i).setStyle(on ? st.warm : st.body);
            itemCursors.get(i).setVisible(on);
        }
        if (sound) assets.play("select", 0.5f, 1f);
    }

    private void activate() {
        String item = items.get(selected);
        if (!"MULAI BARU".equals(item)) confirmNew = false;
        switch (item) {
            case "LANJUTKAN": {
                com.kelompok7.lastremnant.save.SaveData data = game.getSaveStore().loadLatest();
                if (data == null) {
                    noticeLabel.setText("Simpanan tidak ditemukan.");
                    rebuildMenu();
                    return;
                }
                go(() -> new GameScreen(game, data));
                break;
            }
            case "MULAI BARU":
                if (game.getSaveStore().hasAnySave() && !confirmNew) {
                    confirmNew = true;
                    assets.play("select", 0.6f, 0.8f);
                    noticeLabel.setText("Progres lama akan dihapus. Pilih MULAI BARU sekali lagi untuk lanjut.");
                    return;
                }
                game.getSaveStore().clearAll();
                go(() -> new GameScreen(game));
                break;
            case "PROFIL":
                go(() -> new ProfileScreen(game));
                break;
            case "KONTROL":
                toggleControls(true);
                break;
            default:
                leaving = true;
                curtain.clearActions();
                curtain.addAction(Actions.sequence(Actions.fadeIn(0.35f), Actions.run(() -> Gdx.app.exit())));
                break;
        }
    }

    private void go(java.util.function.Supplier<com.badlogic.gdx.Screen> next) {
        leaving = true;
        assets.play("confirm", 0.8f, 1f);
        curtain.clearActions();
        curtain.addAction(Actions.sequence(Actions.fadeIn(0.6f), Actions.run(() -> game.changeScreen(next.get()))));
    }

    private void toggleControls(boolean visible) {
        assets.play("select", 0.5f, visible ? 1.1f : 0.9f);
        controlsPanel.setVisible(visible);
        if (visible) {
            controlsPanel.clearActions();
            controlsPanel.addAction(Actions.sequence(Actions.alpha(0f), Actions.fadeIn(0.15f)));
        }
    }
}
