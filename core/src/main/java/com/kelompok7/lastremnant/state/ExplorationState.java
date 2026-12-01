package com.kelompok7.lastremnant.state;

import com.badlogic.gdx.Input.Keys;
import com.kelompok7.lastremnant.entity.Interactable;
import com.kelompok7.lastremnant.screens.GameScreen;

public class ExplorationState implements GameState {
    private final GameScreen screen;

    public ExplorationState(GameScreen screen) {
        this.screen = screen;
    }

    @Override
    public void enter() {
        screen.getInputHandler().setEnabled(true);
    }

    @Override
    public void resume() {
        screen.getInputHandler().setEnabled(true);
    }

    @Override
    public void pause() {
        freeze();
    }

    @Override
    public void exit() {
        freeze();
    }

    private void freeze() {
        screen.getInputHandler().setEnabled(false);
        screen.getPlayer().stop();
        screen.setFocus(null);
    }

    @Override
    public void update(float delta) {
        // iwan: [GERAK] tiap frame saat jelajah: baca tombol lalu gerakkan MC
        screen.getInputHandler().handleInput(screen.getPlayer());
        screen.updateWorld(delta);

        // iwan: [INTERAKSI] cari benda terdekat di depan MC (radio, layangan, foto, NPC, pintu)
        Interactable target = screen.findInteractTarget();
        screen.setFocus(target);

        if (screen.getPlayer().consumeInteractRequest() && target != null) {
            // iwan: [INTERAKSI] E ditekan dan ada benda: jalankan interaksi benda itu
            target.interact(screen);
        }
    }

    @Override
    public boolean keyDown(int keycode) {
        switch (keycode) {
            case Keys.J:
            case Keys.TAB:
                screen.openJournal();
                return true;
            case Keys.F5:
                screen.saveGame();
                return true;
            case Keys.ESCAPE:

                screen.returnToMenu();
                return true;
            default:
                return false;
        }
    }
}
