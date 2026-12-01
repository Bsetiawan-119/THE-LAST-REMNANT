package com.kelompok7.lastremnant.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.kelompok7.lastremnant.LastRemnantGame;
import com.kelompok7.lastremnant.cloud.AccountService;
import com.kelompok7.lastremnant.cloud.CloudCallback;
import com.kelompok7.lastremnant.ui.UiStyles;
import com.kelompok7.lastremnant.util.Constants;

public class AccountScreen extends ScreenAdapter {

    private final LastRemnantGame game;
    private final AccountService account;
    private final UiStyles st;
    private final Stage stage;
    private final Table root = new Table();
    private final Label message;
    private final Array<Label> buttons = new Array<>();
    private final Image curtain;
    private TextField emailField;
    private TextField passwordField;
    private boolean busy;
    private boolean leaving;

    public AccountScreen(LastRemnantGame game) {
        this.game = game;
        this.account = game.getAccount();
        this.st = new UiStyles(game.getAssets());
        this.stage = new Stage(new FitViewport(Constants.UI_WIDTH, Constants.UI_HEIGHT), game.getBatch());
        message = new Label("", st.accent);
        message.setWrap(true);

        root.setFillParent(true);
        root.setBackground(st.solid(new Color(0.05f, 0.04f, 0.08f, 1f)));
        stage.addActor(root);
        build();
        curtain = st.fadeCurtain();
        stage.addActor(curtain);
    }

    private void build() {
        root.clearChildren();
        buttons.clear();
        emailField = null;
        passwordField = null;

        Table box = new Table();
        box.setBackground(st.panel);
        box.pad(16, 22, 14, 22);
        box.add(new Label("AKUN", st.warm)).left().row();

        if (!account.isCloudAvailable()) {
            Label info = new Label(UiStyles.escape("Simpanan online belum diatur. Isi url dan anonKey Supabase di "
                    + "assets/data/supabase.json (lihat docs/SUPABASE_SETUP.md), lalu jalankan ulang game."), st.body);
            info.setWrap(true);
            box.add(info).width(420).left().padTop(8).row();
            Table row = new Table();
            row.add(button("KEMBALI", this::back));
            box.add(row).left().padTop(14).row();
        } else if (account.isLoggedIn()) {
            box.add(new Label(UiStyles.escape("Masuk sebagai " + account.getEmail()), st.body)).left().padTop(8).row();
            Label info = new Label(UiStyles.escape("Setiap checkpoint otomatis tersimpan ke akun ini. Di laptop lain, "
                    + "masuk dengan email yang sama lalu pilih LANJUTKAN."), st.dim);
            info.setWrap(true);
            box.add(info).width(420).left().padTop(6).row();
            Table row = new Table();
            row.add(button("SINKRONKAN", this::syncNow)).padRight(10);
            row.add(button("KELUAR AKUN", this::signOut)).padRight(10);
            row.add(button("KEMBALI", this::back));
            box.add(row).left().padTop(14).row();
        } else {
            Label info = new Label(UiStyles.escape("Masuk supaya progres tersimpan online dan bisa dilanjutkan di laptop lain."), st.dim);
            info.setWrap(true);
            box.add(info).width(420).left().padTop(6).row();
            Drawable fieldBg = st.solid(UiStyles.CREAM);
            fieldBg.setLeftWidth(6f);
            fieldBg.setRightWidth(6f);
            Drawable fieldFocus = st.solid(new Color(1f, 0.95f, 0.8f, 1f));
            fieldFocus.setLeftWidth(6f);
            fieldFocus.setRightWidth(6f);
            Drawable cursor = st.solid(UiStyles.INK);
            cursor.setMinWidth(2f);
            TextField.TextFieldStyle fs = new TextField.TextFieldStyle(st.font, UiStyles.INK,
                    cursor, st.solid(new Color(0.36f, 0.9f, 0.86f, 0.6f)), fieldBg);
            fs.focusedBackground = fieldFocus;
            fs.messageFontColor = new Color(0.45f, 0.42f, 0.5f, 1f);
            fs.focusedFontColor = UiStyles.INK;
            emailField = new TextField("", fs);
            emailField.setMessageText("email@contoh.com");
            passwordField = new TextField("", fs);
            passwordField.setPasswordMode(true);
            passwordField.setPasswordCharacter('*');
            passwordField.setMessageText("minimal 6 karakter");
            box.add(new Label("Email", st.body)).left().padTop(10).row();
            box.add(emailField).width(420).height(26).left().padTop(2).row();
            box.add(new Label("Kata sandi", st.body)).left().padTop(8).row();
            box.add(passwordField).width(420).height(26).left().padTop(2).row();
            Table row = new Table();
            row.add(button("MASUK", this::signIn)).padRight(10);
            row.add(button("DAFTAR", this::signUp)).padRight(10);
            row.add(button("KEMBALI", this::back));
            box.add(row).left().padTop(14).row();
            box.add(new Label(UiStyles.escape("[Tab] pindah kolom   [Enter] masuk   [Esc] kembali"), st.dim)).left().padTop(8).row();
        }
        box.add(message).width(420).left().padTop(10);
        root.add(box);
        if (emailField != null) stage.setKeyboardFocus(emailField);
    }

    private Label button(String text, Runnable action) {
        Label b = new Label(text, st.warm);
        b.setTouchable(Touchable.enabled);
        b.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (!busy && !leaving) action.run();
            }
        });
        buttons.add(b);
        return b;
    }

    private boolean validInput() {
        String email = emailField.getText().trim();
        if (!email.contains("@") || !email.contains(".")) {
            message.setText("Masukkan email yang benar.");
            return false;
        }
        if (passwordField.getText().length() < 6) {
            message.setText("Kata sandi minimal 6 karakter.");
            return false;
        }
        return true;
    }

    private void signIn() {
        if (!validInput()) return;
        run("Menghubungkan...", cb -> account.signIn(emailField.getText(), passwordField.getText(), cb));
    }

    private void signUp() {
        if (!validInput()) return;
        run("Membuat akun...", cb -> account.signUp(emailField.getText(), passwordField.getText(), cb));
    }

    private void syncNow() {
        busy = true;
        message.setText("Menyinkronkan...");
        account.sync(() -> {
            busy = false;
            message.setText(UiStyles.escape(account.getStatus()));
        });
    }

    private void signOut() {
        account.signOut();
        build();
        message.setText("Kamu sudah keluar. Progres sekarang hanya tersimpan di laptop ini.");
    }

    private void run(String waiting, java.util.function.Consumer<CloudCallback<String>> call) {
        busy = true;
        message.setText(waiting);
        call.accept(new CloudCallback<String>() {
            @Override
            public void onSuccess(String result) {
                busy = false;
                build();
                message.setText(UiStyles.escape(result));
            }

            @Override
            public void onError(String error) {
                busy = false;
                message.setText(UiStyles.escape(error));
            }
        });
    }

    private void back() {
        if (leaving) return;
        leaving = true;
        curtain.clearActions();
        curtain.addAction(Actions.sequence(Actions.fadeIn(0.4f), Actions.run(() -> game.changeScreen(new MainMenu(game)))));
    }

    @Override
    public void show() {
        InputMultiplexer mux = new InputMultiplexer(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (busy || leaving) return keycode == Keys.ENTER || keycode == Keys.ESCAPE;
                switch (keycode) {
                    case Keys.ESCAPE:
                        back();
                        return true;
                    case Keys.ENTER:
                    case Keys.NUMPAD_ENTER:
                        if (emailField != null) signIn();
                        return true;
                    case Keys.TAB:
                        if (emailField != null) {
                            stage.setKeyboardFocus(stage.getKeyboardFocus() == emailField ? passwordField : emailField);
                        }
                        return true;
                    default:
                        return false;
                }
            }
        }, stage);
        Gdx.input.setInputProcessor(mux);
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
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        stage.dispose();
    }
}