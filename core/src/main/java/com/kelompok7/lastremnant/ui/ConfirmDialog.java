package com.kelompok7.lastremnant.ui;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

/**
 * Kotak tanya "yakin atau tidak" di tengah layar (mis. sebelum keluar akun).
 * Keyboard: Kiri/Kanan pilih, Enter pilih tombol, Y = ya, N / Esc = batal.
 */
public class ConfirmDialog extends Table {
    private final UiStyles st;
    private final Runnable onYes;
    private final Label yes;
    private final Label no;
    private final String yesText;
    private final String noText;
    private boolean yesSelected;

    public ConfirmDialog(UiStyles st, String title, String message, String yesText, String noText, Runnable onYes) {
        this.st = st;
        this.onYes = onYes;
        this.yesText = yesText;
        this.noText = noText;
        setFillParent(true);
        setTouchable(Touchable.enabled);
        setBackground(st.solid(new Color(0.03f, 0.02f, 0.06f, 0.72f)));
        // klik di luar kotak = batal
        addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (event.getTarget() == ConfirmDialog.this) close();
            }
        });

        Table box = new Table();
        box.setBackground(st.panel);
        box.setTouchable(Touchable.enabled);
        box.pad(16, 22, 14, 22);
        box.add(new Label(UiStyles.escape(title), st.warm)).left().row();
        Label msg = new Label(UiStyles.escape(message), st.body);
        msg.setWrap(true);
        box.add(msg).width(300).left().padTop(8).row();

        yes = button(yesText, () -> {
            close();
            onYes.run();
        });
        no = button(noText, this::close);
        Table row = new Table();
        row.add(no).padRight(18);
        row.add(yes);
        box.add(row).right().padTop(14).row();
        box.add(new Label(UiStyles.escape("[Enter] pilih   [Esc] batal"), st.dim)).right().padTop(6);
        add(box);

        // default: BATAL yang terpilih supaya tidak keluar tanpa sengaja
        setYesSelected(false);
    }

    private Label button(String text, Runnable action) {
        Label b = new Label(UiStyles.escape(text), st.body);
        b.setTouchable(Touchable.enabled);
        b.addListener(new ClickListener() {
            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                if (pointer == -1) setYesSelected(event.getListenerActor() == yes);
            }

            @Override
            public void clicked(InputEvent event, float x, float y) {
                action.run();
            }
        });
        return b;
    }

    private void setYesSelected(boolean value) {
        yesSelected = value;
        if (yes == null || no == null) return;
        yes.setText(UiStyles.escape((value ? "> " : "  ") + yesText));
        no.setText(UiStyles.escape((!value ? "> " : "  ") + noText));
        yes.setStyle(value ? st.warm : st.body);
        no.setStyle(!value ? st.warm : st.body);
    }

    public void show(Stage stage) {
        stage.addActor(this);
        getColor().a = 0f;
        addAction(Actions.fadeIn(0.12f));
    }

    public boolean isOpen() {
        return getStage() != null;
    }

    public void close() {
        if (getStage() == null) return;
        clearActions();
        remove();
    }

    /** Dipanggil dari InputAdapter layar; mengembalikan true kalau tombol dipakai dialog. */
    public boolean handleKey(int keycode) {
        if (!isOpen()) return false;
        switch (keycode) {
            case Keys.LEFT:
            case Keys.A:
            case Keys.RIGHT:
            case Keys.D:
            case Keys.TAB:
                setYesSelected(!yesSelected);
                return true;
            case Keys.Y:
                close();
                onYes.run();
                return true;
            case Keys.N:
            case Keys.ESCAPE:
                close();
                return true;
            case Keys.ENTER:
            case Keys.NUMPAD_ENTER:
            case Keys.SPACE:
            case Keys.E:
                if (yesSelected) {
                    close();
                    onYes.run();
                } else {
                    close();
                }
                return true;
            default:
                return true;
        }
    }
}
