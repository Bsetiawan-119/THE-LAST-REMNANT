package com.kelompok7.lastremnant;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.kelompok7.lastremnant.assets.GameAssets;
import com.kelompok7.lastremnant.save.LocalSaveStore;
import com.kelompok7.lastremnant.save.SaveStore;
import com.kelompok7.lastremnant.screens.MainMenu;

public class LastRemnantGame extends Game {
    private GameAssets assets;
    private SpriteBatch batch;
    private SaveStore saveStore;

    @Override
    public void create() {
        assets = new GameAssets();
        assets.loadAll();
        saveStore = new LocalSaveStore();
        batch = new SpriteBatch();
        setScreen(new MainMenu(this));
    }

    @Override
    public void render() {
        if (Gdx.input.isKeyJustPressed(Keys.F11)) toggleFullscreen();
        super.render();
    }

    public void changeScreen(Screen next) {
        Gdx.app.postRunnable(() -> {
            Screen old = getScreen();
            setScreen(next);
            if (old != null) old.dispose();
        });
    }

    private void toggleFullscreen() {
        if (Gdx.graphics.isFullscreen()) {
            Gdx.graphics.setWindowedMode(1280, 720);
        } else {
            Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
        }
    }

    public GameAssets getAssets() {
        return assets;
    }

    public SpriteBatch getBatch() {
        return batch;
    }
    public SaveStore getSaveStore() {
        return saveStore;
        }
    @Override
    public void dispose() {
        Screen s = getScreen();
        if (s != null) {
            s.hide();
            s.dispose();
        }
        batch.dispose();
        assets.dispose();
    }
}
