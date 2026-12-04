package com.kelompok7.lastremnant;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.kelompok7.lastremnant.assets.GameAssets;
import com.badlogic.gdx.Preferences;
import com.kelompok7.lastremnant.cloud.AccountService;
import com.kelompok7.lastremnant.cloud.SupabaseClient;
import com.kelompok7.lastremnant.cloud.SupabaseConfig;
import com.kelompok7.lastremnant.profile.Costume;
import com.kelompok7.lastremnant.save.SaveStore;
import com.kelompok7.lastremnant.screens.MainMenu;

public class LastRemnantGame extends Game {
    private GameAssets assets;
    private SpriteBatch batch;
    private AccountService account;
    private Preferences prefs;
    private String pendingDialogue;

    @Override
    public void create() {
        assets = new GameAssets();
        assets.loadAll();
        prefs = Gdx.app.getPreferences("TheLastRemnant");
        // iwan: [COSTUM] pakai lagi kostum terakhir yang dipilih
        assets.setCostume(Costume.fromId(prefs.getString("costume", Costume.DEFAULT.id)));
        SupabaseConfig config = SupabaseConfig.parse(assets.readData("supabase.json"));
        account = new AccountService(new SupabaseClient(config, r -> Gdx.app.postRunnable(r)));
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
        return account.getSaveStore();
    }

    public AccountService getAccount() {
        return account;
    }

    private boolean accountRestored;

    public void restoreAccountOnce(Runnable done) {
        if (accountRestored) {
            account.sync(done);
            return;
        }
        accountRestored = true;
        account.restoreSession(done);
    }

    public void setPendingDialogue(String dialogueId) {
        pendingDialogue = dialogueId;
    }

    public String takePendingDialogue() {
        String d = pendingDialogue;
        pendingDialogue = null;
        return d;
    }

    public void markEnding(String endingId) {
        prefs.putBoolean("ending_" + endingId, true);
        if ("c".equals(endingId)) prefs.putBoolean("lastDream", true);
        else prefs.putBoolean("lastDream", false);
        prefs.flush();
    }

    public Costume getCostume() {
        return assets.getCostume();
    }

    // iwan: [COSTUM] pakai kostum baru dan simpan pilihannya (tetap terpakai saat game dibuka lagi)
    public void setCostume(Costume costume) {
        assets.setCostume(costume);
        prefs.putString("costume", assets.getCostume().id);
        prefs.flush();
    }

    public boolean isLastDream() {
        return prefs.getBoolean("lastDream", false);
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
