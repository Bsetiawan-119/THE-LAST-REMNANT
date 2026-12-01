package com.kelompok7.lastremnant.state;

import com.badlogic.gdx.Input.Keys;
import com.kelompok7.lastremnant.puzzle.PuzzleBox;
import com.kelompok7.lastremnant.screens.GameScreen;
import com.kelompok7.lastremnant.ui.PuzzleUI;

public class PuzzleState implements GameState {
    private final GameScreen screen;
    private final PuzzleBox box;

    public PuzzleState(GameScreen screen, PuzzleBox box) {
        this.screen = screen;
        this.box = box;
    }

    @Override
    public void enter() {
        screen.getInputHandler().setEnabled(false);
        screen.getPlayer().stop();
        screen.setFocus(null);
        screen.getHud().setExplorationVisible(false);
        screen.getAssets().play("select", 0.6f, 0.8f);
        // iwan: [PUZZLE] tampilkan layar kotak; saat benar, tutup layar lalu beri hadiah
        screen.getPuzzleUI().show(box.getLock(), box.getTitle(), () -> {
            if (screen.getStateManager().current() == this) screen.getStateManager().pop();
            screen.onPuzzleSolved(box);
        });
    }

    @Override
    public void exit() {
        screen.getPuzzleUI().hide();
        screen.getHud().setExplorationVisible(true);
    }

    @Override
    public void update(float delta) {
    }

    @Override
    // iwan: [PUZZLE] kontrol kotak: A/D pilih lambang, E/W putar, 1-4 putar langsung, R ulang, Esc keluar
    public boolean keyDown(int keycode) {
        PuzzleUI ui = screen.getPuzzleUI();
        switch (keycode) {
            case Keys.A:
            case Keys.LEFT:
                ui.moveSelection(-1);
                break;
            case Keys.D:
            case Keys.RIGHT:
                ui.moveSelection(1);
                break;
            case Keys.E:
            case Keys.SPACE:
            case Keys.ENTER:
            case Keys.NUMPAD_ENTER:
            case Keys.W:
            case Keys.UP:
                ui.rotateSelected();
                break;
            case Keys.R:
                ui.reset();
                break;
            case Keys.NUM_1: case Keys.NUM_2: case Keys.NUM_3: case Keys.NUM_4:
                ui.rotate(keycode - Keys.NUM_1);
                break;
            case Keys.ESCAPE:
            case Keys.BACKSPACE:
            case Keys.J:
            case Keys.TAB:
                if (!ui.isSolving()) {
                    screen.getAssets().play("select", 0.5f, 0.7f);
                    screen.getStateManager().pop();
                }
                break;
            default:
                break;
        }
        return true;
    }
}
