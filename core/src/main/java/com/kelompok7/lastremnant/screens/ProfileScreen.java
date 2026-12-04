package com.kelompok7.lastremnant.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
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
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.kelompok7.lastremnant.LastRemnantGame;
import com.kelompok7.lastremnant.assets.GameAssets;
import com.kelompok7.lastremnant.cloud.AccountService;
import com.kelompok7.lastremnant.entity.CharacterSprites;
import com.kelompok7.lastremnant.entity.Direction;
import com.kelompok7.lastremnant.profile.Costume;
import com.kelompok7.lastremnant.ui.ConfirmDialog;
import com.kelompok7.lastremnant.ui.FitToScreen;
import com.kelompok7.lastremnant.ui.UiStyles;
import com.kelompok7.lastremnant.util.Constants;

// Layar Profil: info akun (username / tamu), tombol keluar akun dengan konfirmasi,
// dan lemari kostum Zentra. Kiri = daftar kostum berbentuk foto profil bulat,
// kanan = pratinjau Zentra memakai kostum itu (berjalan & berputar).
public class ProfileScreen extends ScreenAdapter {
    private static final Color ONLINE = new Color(0x5BD67AFF);
    private static final Color OFFLINE = new Color(0x8A8498FF);

    private static final float DESC_WIDTH = 190f;

    private final LastRemnantGame game;
    private final GameAssets assets;
    private final AccountService account;
    private final UiStyles st;
    private final Stage stage;
    private final Table root = new Table();
    // isi layar; diperkecil otomatis supaya selalu muat
    private final Table content = new Table();
    private final Label message;
    private final Image curtain;
    private final PreviewActor preview = new PreviewActor();
    private ConfirmDialog dialog;
    private int previewIndex;
    private boolean leaving;

    public ProfileScreen(LastRemnantGame game) {
        this.game = game;
        this.assets = game.getAssets();
        this.account = game.getAccount();
        this.st = new UiStyles(assets);
        this.stage = new Stage(new FitViewport(Constants.UI_WIDTH, Constants.UI_HEIGHT), game.getBatch());
        message = new Label("", st.accent);
        previewIndex = game.getCostume().ordinal();

        root.setFillParent(true);
        root.setBackground(st.solid(new Color(0.05f, 0.04f, 0.08f, 1f)));
        stage.addActor(root);
        stage.addActor(content);
        build();
        curtain = st.fadeCurtain();
        stage.addActor(curtain);
    }

    // ------------------------------------------------------------------ tata letak

    private void build() {
        content.clearChildren();

        Label title = new Label("PROFIL", st.warm);
        title.setFontScale(1.6f);
        content.add(title).left().row();
        content.add(buildAccountCard()).fillX().padTop(8).row();
        content.add(buildWardrobe()).fillX().padTop(10).row();

        Table bottom = new Table();
        bottom.add(button("KEMBALI", this::back)).left();
        // lebar pesan dibuat tetap supaya layar tidak ikut zoom saat pesan berganti
        message.setEllipsis(true);
        bottom.add(message).width(200).left().padLeft(18).expandX();
        bottom.add(new Label(UiStyles.escape("[W/S] pilih  [A/D] putar  [Enter] pakai  [Esc] kembali"), st.dim)).right();
        content.add(bottom).fillX().padTop(10);

        // perkecil otomatis kalau tidak muat di layar (mis. di browser)
        FitToScreen.fit(content, 8f);
    }

    private Table buildAccountCard() {
        boolean in = account.isLoggedIn();
        Table card = new Table();
        card.setBackground(st.panel);
        card.pad(8, 10, 8, 12);

        card.add(avatar(in ? game.getCostume().avatarKey : "pp_guest", in ? "pp_ring_on" : "pp_ring_off", in))
                .size(36).padRight(12);

        Table info = new Table();
        Label name = new Label(UiStyles.escape(in ? account.getUsername() : "Tamu"), in ? st.warm : st.body);
        name.setFontScale(1.4f);
        info.add(name).left().row();
        String sub;
        if (in) sub = account.getEmail();
        else if (account.isCloudAvailable()) sub = "Belum masuk - progres hanya tersimpan di perangkat ini";
        else sub = "Mode offline (Supabase belum diatur)";
        Label subLabel = new Label(UiStyles.escape(sub), st.dim);
        subLabel.setFontScale(0.85f);   // tulisan keterangan dibuat lebih kecil
        subLabel.setWrap(true);         // kalau kepanjangan, turun ke baris baru (tidak menabrak tombol)
        info.add(subLabel).width(300).left().padTop(2).row();
        Label state = new Label(in ? "TERSAMBUNG" : "BELUM MASUK", new Label.LabelStyle(st.font, in ? ONLINE : OFFLINE));
        info.add(state).left().padTop(2);
        card.add(info).left().expandX();

        Table actions = new Table();
        if (in) {
            actions.add(smallButton("KELUAR AKUN", this::askSignOut));
        } else if (account.isCloudAvailable()) {
            actions.add(smallButton("MASUK", () -> go(new AccountScreen(game, false)))).padRight(12);
            actions.add(smallButton("DAFTAR", () -> go(new AccountScreen(game, true))));
        }
        card.add(actions).right().padLeft(12);
        return card;
    }

    // iwan: [COSTUM] tempat ganti baju: kiri daftar kostum (foto profil), kanan pratinjau Zentra
    private Table buildWardrobe() {
        Table panel = new Table();
        panel.setBackground(st.panel);
        panel.pad(10, 12, 10, 12);
        panel.add(new Label("KOSTUM ZENTRA", st.warm)).left().colspan(2).row();
        panel.add(new Label("Pilih kostum di kiri, lihat tampilannya di kanan.", st.dim)).left().colspan(2).padBottom(6).row();

        // kiri: daftar kostum berbentuk foto profil
        Table list = new Table();
        Costume worn = game.getCostume();
        Costume[] all = Costume.values();
        for (int i = 0; i < all.length; i++) {
            final int index = i;
            Costume c = all[i];
            boolean sel = i == previewIndex;
            Table row = new Table();
            row.setTouchable(Touchable.enabled);
            if (sel) row.setBackground(st.solid(new Color(0.36f, 0.9f, 0.86f, 0.12f)));
            row.pad(3, 4, 3, 8);
            row.add(avatar(c.avatarKey, sel ? "pp_ring_sel" : "pp_ring_on", false)).size(36).padRight(8);
            Table names = new Table();
            names.add(new Label(UiStyles.escape(c.displayName), sel ? st.warm : st.body)).left().row();
            names.add(new Label(c == worn ? "dipakai" : "", st.accent)).left();
            row.add(names).left().width(110);
            row.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    selectPreview(index);
                }
            });
            list.add(row).left().growX().padBottom(4).row();
        }
        panel.add(list).top().left().padRight(14);

        // kanan: pratinjau tampilan
        Costume shown = all[previewIndex];
        preview.setSprites(assets.rawCharacterSprites(shown.spriteKey));
        Table look = new Table();
        look.setBackground(st.solid(new Color(0.09f, 0.08f, 0.14f, 1f)));
        look.pad(8, 10, 8, 12);
        Container<PreviewActor> stageBox = new Container<>(preview).size(PreviewActor.W, PreviewActor.H);
        look.add(stageBox).padRight(14);

        Table detail = new Table();
        // ukuran area teks dibuat tetap (pakai kostum yang tulisannya paling panjang),
        // jadi layar tidak ikut membesar/mengecil saat ganti kostum
        float descHeight = 0f;
        for (Costume c : all) {
            Label probe = new Label(UiStyles.escape(c.description), st.body);
            probe.setWrap(true);
            probe.setWidth(DESC_WIDTH);
            probe.layout();
            descHeight = Math.max(descHeight, probe.getPrefHeight());
        }
        Label name = new Label(UiStyles.escape(shown.displayName), st.warm);
        name.setFontScale(1.4f);
        detail.add(name).width(DESC_WIDTH).left().row();
        Label desc = new Label(UiStyles.escape(shown.description), st.body);
        desc.setWrap(true);
        desc.setAlignment(com.badlogic.gdx.utils.Align.topLeft);
        detail.add(desc).width(DESC_WIDTH).height(descHeight).left().top().padTop(6).row();
        if (shown == worn) {
            detail.add(new Label("Sedang dipakai", st.accent)).left().padTop(12).row();
        } else {
            detail.add(button("PAKAI KOSTUM", this::equipPreview)).left().padTop(12).row();
        }
        detail.add(new Label("Klik Zentra untuk memutar.", st.dim)).left().padTop(8);
        look.add(detail).top().left();
        panel.add(look).grow();
        return panel;
    }

    // Foto profil bulat + bingkai; titik hijau kalau akun tersambung.
    private Stack avatar(String pictureKey, String ringKey, boolean onlineDot) {
        Stack s = new Stack();
        s.add(new Image(assets.region(pictureKey)));
        s.add(new Image(assets.region(ringKey)));
        if (onlineDot) {
            Table dot = new Table();
            dot.setBackground(st.solid(UiStyles.INK));
            dot.add(new Image(st.solid(ONLINE))).size(6);
            dot.pad(1);
            Container<Table> c = new Container<>(dot).bottom().right();
            s.add(c);
        }
        return s;
    }

    // Tombol dengan huruf lebih kecil (dipakai di kartu akun). Ubah 0.85f untuk atur ukurannya.
    private Label smallButton(String text, Runnable action) {
        Label b = button(text, action);
        b.setFontScale(0.85f);
        return b;
    }

    private Label button(String text, Runnable action) {
        Label b = new Label(text, st.warm);
        b.setTouchable(Touchable.enabled);
        b.addListener(new ClickListener() {
            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                b.setColor(1f, 1f, 1f, 0.75f);
            }

            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                b.setColor(1f, 1f, 1f, 1f);
            }

            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (!leaving && (dialog == null || !dialog.isOpen())) action.run();
            }
        });
        return b;
    }

    // ------------------------------------------------------------------ aksi

    private void selectPreview(int index) {
        int n = Costume.values().length;
        index = (index % n + n) % n;
        if (index == previewIndex) return;
        previewIndex = index;
        assets.play("select", 0.5f, 1f);
        String keep = message.getText().toString();
        build();
        message.setText(keep);
    }

    // iwan: [COSTUM] tombol PAKAI KOSTUM / Enter: kostum dipakai & disimpan
    private void equipPreview() {
        Costume c = Costume.values()[previewIndex];
        if (c == game.getCostume()) return;
        game.setCostume(c);
        assets.play("confirm", 0.8f, 1.1f);
        build();
        message.setText("");
    }

    private void askSignOut() {
        dialog = new ConfirmDialog(st, "Keluar dari akun?",
                "Kamu yakin mau keluar dari akun " + account.getUsername() + "? Progres berikutnya hanya tersimpan "
                        + "di perangkat ini sampai kamu masuk lagi.",
                "YA, KELUAR", "BATAL", () -> {
            account.signOut();
            assets.play("confirm", 0.7f, 0.85f);
            build();
            message.setText("Kamu sudah keluar dari akun.");
        });
        assets.play("select", 0.6f, 0.9f);
        dialog.show(stage);
    }

    private void go(com.badlogic.gdx.Screen next) {
        if (leaving) return;
        leaving = true;
        assets.play("confirm", 0.8f, 1f);
        curtain.clearActions();
        curtain.addAction(Actions.sequence(Actions.fadeIn(0.4f), Actions.run(() -> game.changeScreen(next))));
    }

    private void back() {
        go(new MainMenu(game));
    }

    // ------------------------------------------------------------------ siklus layar

    @Override
    public void show() {
        InputMultiplexer mux = new InputMultiplexer(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (leaving) return true;
                if (dialog != null && dialog.isOpen()) return dialog.handleKey(keycode);
                switch (keycode) {
                    case Keys.W:
                    case Keys.UP:
                        selectPreview(previewIndex - 1);
                        return true;
                    case Keys.S:
                    case Keys.DOWN:
                        selectPreview(previewIndex + 1);
                        return true;
                    case Keys.A:
                    case Keys.LEFT:
                        preview.turn(-1);
                        return true;
                    case Keys.D:
                    case Keys.RIGHT:
                        preview.turn(1);
                        return true;
                    case Keys.ENTER:
                    case Keys.NUMPAD_ENTER:
                    case Keys.SPACE:
                    case Keys.E:
                        equipPreview();
                        return true;
                    case Keys.ESCAPE:
                        back();
                        return true;
                    default:
                        return false;
                }
            }
        }, stage);
        Gdx.input.setInputProcessor(mux);
        account.setListener(acc -> {
            if (!leaving && (dialog == null || !dialog.isOpen())) build();
        });
        curtain.addAction(Actions.sequence(Actions.alpha(1f), Actions.fadeOut(0.4f)));
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.05f, 0.04f, 0.08f, 1f);
        stage.getViewport().apply();
        stage.act(Math.min(delta, 0.05f));
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void hide() {
        account.setListener(null);
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        stage.dispose();
    }

    // ------------------------------------------------------------------ pratinjau

    // iwan: [COSTUM] pratinjau: Zentra ukuran besar yang berjalan di tempat dan berputar arah
    private final class PreviewActor extends Actor {
        static final int SCALE = 4;
        static final float W = Constants.CHAR_FRAME_W * SCALE + 20;
        static final float H = Constants.CHAR_FRAME_H * SCALE + 14;
        private final Direction[] order = {Direction.DOWN, Direction.LEFT, Direction.UP, Direction.RIGHT};
        private CharacterSprites sprites;
        private float time;
        private float turnTimer;
        private float manualPause;
        private int facing;

        PreviewActor() {
            setSize(W, H);
            setTouchable(Touchable.enabled);
            addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    turn(1);
                }
            });
        }

        void setSprites(CharacterSprites sprites) {
            this.sprites = sprites;
        }

        void turn(int step) {
            facing = (facing + step + order.length) % order.length;
            manualPause = 4f;
            turnTimer = 0f;
            assets.play("select", 0.35f, 1.2f);
        }

        @Override
        public void act(float delta) {
            super.act(delta);
            time += delta;
            if (manualPause > 0f) {
                manualPause -= delta;
                return;
            }
            turnTimer += delta;
            if (turnTimer >= 1.6f) {
                turnTimer = 0f;
                facing = (facing + 1) % order.length;
            }
        }

        @Override
        public void draw(Batch batch, float parentAlpha) {
            if (sprites == null) return;
            Color old = batch.getColor().cpy();
            batch.setColor(1f, 1f, 1f, parentAlpha);
            float fw = Constants.CHAR_FRAME_W * SCALE;
            float fh = Constants.CHAR_FRAME_H * SCALE;
            float x = Math.round(getX() + (getWidth() - fw) / 2f);
            float y = Math.round(getY() + 8f);
            TextureRegion shadow = sprites.getShadow();
            if (shadow != null) {
                float sw = shadow.getRegionWidth() * SCALE;
                float sh = shadow.getRegionHeight() * SCALE;
                batch.draw(shadow, Math.round(getX() + (getWidth() - sw) / 2f), y - sh / 2f, sw, sh);
            }
            TextureRegion frame = sprites.frame(order[facing], true, time);
            batch.draw(frame, x, y, fw, fh);
            batch.setColor(old);
        }
    }
}