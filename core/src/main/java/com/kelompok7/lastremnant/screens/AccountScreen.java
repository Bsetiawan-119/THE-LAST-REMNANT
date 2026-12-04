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
import com.kelompok7.lastremnant.ui.FitToScreen;
import com.kelompok7.lastremnant.ui.UiStyles;
import com.kelompok7.lastremnant.util.Constants;

public class AccountScreen extends ScreenAdapter {

    private final LastRemnantGame game;
    private final AccountService account;
    private final UiStyles st;
    private final Stage stage;
    private final Table root = new Table();
    // kotak form; diperkecil otomatis supaya selalu muat
    private Table box;
    private final Label message;
    private final Array<Label> buttons = new Array<>();
    private final Image curtain;
    private TextField usernameField;
    private TextField emailField;
    private TextField passwordField;
    // false = form MASUK, true = form DAFTAR
    private boolean registerMode;
    private boolean busy;
    private boolean leaving;

    public AccountScreen(LastRemnantGame game) {
        this(game, false);
    }

    public AccountScreen(LastRemnantGame game, boolean registerMode) {
        this.game = game;
        this.registerMode = registerMode;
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
        if (box != null) box.remove();
        buttons.clear();
        usernameField = null;
        emailField = null;
        passwordField = null;

        box = new Table();
        box.setBackground(st.panel);
        box.pad(16, 22, 14, 22);

        if (!account.isCloudAvailable()) {
            box.add(new Label("MASUK", st.warm)).left().row();
            Label info = new Label(UiStyles.escape("Simpanan online belum diatur. Isi url dan anonKey Supabase di "
                    + "assets/data/supabase.json (lihat docs/SUPABASE_SETUP.md), lalu jalankan ulang game."), st.body);
            info.setWrap(true);
            box.add(info).width(420).left().padTop(8).row();
            Table row = new Table();
            row.add(button("KEMBALI", this::back));
            box.add(row).left().padTop(14).row();
        } else if (account.isLoggedIn()) {
            box.add(new Label("AKUN", st.warm)).left().row();
            box.add(new Label(UiStyles.escape("Sudah masuk sebagai " + account.getUsername()), st.body)).left().padTop(8).row();
            Table row = new Table();
            row.add(button("KEMBALI", this::back));
            box.add(row).left().padTop(14).row();
        } else {
            // tab MASUK | DAFTAR
            Table tabs = new Table();
            tabs.add(tab("MASUK", !registerMode, () -> switchMode(false))).padRight(16);
            tabs.add(tab("DAFTAR", registerMode, () -> switchMode(true)));
            box.add(tabs).left().row();

            Label info = new Label(UiStyles.escape(registerMode
                    ? "Buat akun baru. Username ini yang tampil di pojok kanan atas menu."
                    : "Masuk supaya progres tersimpan online dan bisa dilanjutkan di laptop lain."), st.dim);
            info.setWrap(true);
            box.add(info).width(420).left().padTop(8).row();

            TextField.TextFieldStyle fs = fieldStyle();
            if (registerMode) {
                usernameField = new TextField("", fs);
                usernameField.setMessageText("contoh: 2506644753");
                usernameField.setMaxLength(20);
                box.add(new Label("Username", st.body)).left().padTop(10).row();
                box.add(usernameField).width(420).height(26).left().padTop(2).row();
            }
            emailField = new TextField("", fs);
            emailField.setMessageText("email@gmail.com");
            passwordField = new TextField("", fs);
            passwordField.setPasswordMode(true);
            passwordField.setPasswordCharacter('*');
            passwordField.setMessageText("minimal 6 karakter");
            box.add(new Label("Email", st.body)).left().padTop(registerMode ? 8 : 10).row();
            box.add(emailField).width(420).height(26).left().padTop(2).row();
            box.add(new Label("Kata sandi", st.body)).left().padTop(8).row();
            box.add(passwordField).width(420).height(26).left().padTop(2).row();

            Table row = new Table();
            if (registerMode) row.add(button("DAFTAR", this::signUp)).padRight(14);
            else row.add(button("MASUK", this::signIn)).padRight(14);
            row.add(button("KEMBALI", this::back));
            box.add(row).left().padTop(14).row();
            box.add(new Label(UiStyles.escape(registerMode
                    ? "[Tab] pindah kolom   [Enter] daftar   [Esc] kembali"
                    : "[Tab] pindah kolom   [Enter] masuk   [Esc] kembali"), st.dim)).left().padTop(8).row();
        }
        box.add(message).width(420).left().padTop(10);
        stage.addActor(box);
        // perkecil otomatis kalau tidak muat di layar (mis. di browser)
        FitToScreen.fit(box, 8f);
        if (curtain != null) curtain.toFront();
        TextField first = usernameField != null ? usernameField : emailField;
        if (first != null) stage.setKeyboardFocus(first);
    }

    private TextField.TextFieldStyle fieldStyle() {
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
        return fs;
    }

    private Label tab(String text, boolean active, Runnable action) {
        Label t = new Label(UiStyles.escape(active ? "[ " + text + " ]" : "  " + text + "  "), active ? st.warm : st.dim);
        t.setFontScale(1.25f);
        t.setTouchable(Touchable.enabled);
        t.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (!busy && !leaving && !active) action.run();
            }
        });
        return t;
    }

    private void switchMode(boolean register) {
        if (registerMode == register) return;
        String email = emailField != null ? emailField.getText() : "";
        registerMode = register;
        message.setText("");
        build();
        if (emailField != null) emailField.setText(email);
        game.getAssets().play("select", 0.5f, 1f);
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
        if (usernameField != null) {
            String name = usernameField.getText().trim();
            if (name.length() < 3) {
                message.setText("Username minimal 3 karakter.");
                return false;
            }
            for (int i = 0; i < name.length(); i++) {
                char ch = name.charAt(i);
                boolean okChar = Character.isLetterOrDigit(ch) || ch == '_' || ch == '.' || ch == '-';
                if (!okChar) {
                    message.setText("Username hanya boleh huruf, angka, titik, _ atau -.");
                    return false;
                }
            }
        }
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
        run("Membuat akun...", cb -> account.signUp(usernameField.getText(), emailField.getText(),
                passwordField.getText(), cb));
    }

    private void run(String waiting, java.util.function.Consumer<CloudCallback<String>> call) {
        busy = true;
        message.setText(waiting);
        call.accept(new CloudCallback<String>() {
            @Override
            public void onSuccess(String result) {
                busy = false;
                message.setText(UiStyles.escape(result));
                game.getAssets().play("confirm", 0.8f, 1f);
                // berhasil masuk/daftar -> kembali ke menu, pojok kanan atas jadi username
                back();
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
                        if (emailField != null) {
                            if (registerMode) signUp();
                            else signIn();
                        }
                        return true;
                    case Keys.TAB:
                        if (emailField != null) focusNext();
                        return true;
                    default:
                        return false;
                }
            }
        }, stage);
        Gdx.input.setInputProcessor(mux);
        curtain.addAction(Actions.sequence(Actions.alpha(1f), Actions.fadeOut(0.4f)));
    }

    private void focusNext() {
        Array<TextField> order = new Array<>();
        if (usernameField != null) order.add(usernameField);
        order.add(emailField);
        order.add(passwordField);
        int i = order.indexOf((TextField) (stage.getKeyboardFocus() instanceof TextField ? stage.getKeyboardFocus() : null), true);
        stage.setKeyboardFocus(order.get((i + 1) % order.size));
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