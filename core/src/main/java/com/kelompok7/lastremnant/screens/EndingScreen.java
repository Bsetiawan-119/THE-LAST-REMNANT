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
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.kelompok7.lastremnant.LastRemnantGame;
import com.kelompok7.lastremnant.assets.GameAssets;
import com.kelompok7.lastremnant.ui.UiStyles;
import com.kelompok7.lastremnant.util.Constants;

public class EndingScreen extends ScreenAdapter {

    private enum Step { TITLE, LINES, MESSAGE, CREDITS, DREAM, DONE }

    private final LastRemnantGame game;
    private final GameAssets assets;
    private final Stage stage;
    private final UiStyles st;
    private final String endingId;
    private final Array<String[]> lines = new Array<>();
    private final Image curtain;
    private final Table titleCard = new Table();
    private final Table textBox = new Table();
    private final Label speakerLabel;
    private final Label textLabel;
    private final Label hintLabel;
    private final Table messageCard = new Table();
    private final Table credits = new Table();
    private final Table dreamCard = new Table();
    private final Image background = new Image();
    private final Image crack;
    private final Image portrait = new Image();
    private final Cell<Image> portraitCell;
    private final ObjectMap<String, String> portraits = new ObjectMap<>();
    private String currentScene;

    private String message = "";
    private boolean dreamAfter;
    private Step step = Step.TITLE;
    private int index = -1;
    private boolean busy;

    public EndingScreen(LastRemnantGame game, String endingId, boolean maaf) {
        this.game = game;
        this.assets = game.getAssets();
        this.endingId = endingId;
        this.st = new UiStyles(assets);
        this.stage = new Stage(new FitViewport(Constants.UI_WIDTH, Constants.UI_HEIGHT), game.getBatch());

        String title = "ENDING";
        String subtitle = "";
        String image = null;
        JsonValue all = new JsonReader().parse(assets.readData("endings.json"));
        for (JsonValue e = all.get("endings").child; e != null; e = e.next) {
            if (!endingId.equals(e.getString("id", ""))) continue;
            title = e.getString("title", title);
            subtitle = e.getString("subtitle", "");
            image = e.getString("image", null);
            message = e.getString("message", "");
            dreamAfter = "dream".equals(e.getString("after", "menu"));
            readLines(e.get("lines"));
            JsonValue ps = e.get("portraits");
            if (ps != null) for (JsonValue v = ps.child; v != null; v = v.next) portraits.put(v.name, v.asString());
            String extraFlag = e.getString("extraFlag", null);
            if (maaf && "maaf".equals(extraFlag)) readLines(e.get("extra"));
        }

        background.setFillParent(true);
        stage.addActor(background);
        crack = new Image(assets.region("sky_crack"));
        crack.setFillParent(true);
        crack.setVisible(false);
        stage.addActor(crack);
        if (image != null) setScene(image, false);
        Image shade = new Image(st.solid(new Color(0f, 0f, 0f, 0.25f)));
        shade.setFillParent(true);
        stage.addActor(shade);

        Label t = new Label(title, st.warm);
        t.setFontScale(2.5f);
        Label s = new Label(subtitle, st.body);
        s.setFontScale(1.5f);
        titleCard.setFillParent(true);
        titleCard.setBackground(st.solid(new Color(0.02f, 0.01f, 0.04f, 0.85f)));
        titleCard.add(t).row();
        titleCard.add(s).padTop(10);
        stage.addActor(titleCard);

        speakerLabel = new Label("", st.warm);
        textLabel = new Label("", st.body);
        textLabel.setWrap(true);
        hintLabel = new Label(UiStyles.escape("[E / Spasi / klik] lanjut    [Esc] lewati"), st.dim);
        Table panel = new Table();
        panel.setBackground(st.panel);
        panel.pad(10, 16, 10, 16);
        portraitCell = panel.add(portrait).size(64, 64).top().padRight(12);
        Table words = new Table();
        words.add(speakerLabel).left().height(16).row();
        words.add(textLabel).width(Constants.UI_WIDTH - 170f).left().padTop(4).row();
        panel.add(words).top().left().row();
        panel.add(hintLabel).colspan(2).right().padTop(6);
        textBox.setFillParent(true);
        textBox.bottom().padBottom(14);
        textBox.add(panel);
        textBox.setVisible(false);
        stage.addActor(textBox);

        Label m = new Label(message, st.warm);
        m.setWrap(true);
        m.setAlignment(Align.center);
        messageCard.setFillParent(true);
        messageCard.setBackground(st.solid(new Color(0.02f, 0.01f, 0.04f, 0.88f)));
        messageCard.add(m).width(Constants.UI_WIDTH - 140f);
        messageCard.setVisible(false);
        stage.addActor(messageCard);

        buildCredits();
        buildDream();

        Table input = new Table();
        input.setFillParent(true);
        input.setTouchable(Touchable.enabled);
        input.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                next();
            }
        });
        stage.addActor(input);

        curtain = st.fadeCurtain();
        stage.addActor(curtain);
    }

    private void readLines(JsonValue arr) {
        if (arr == null) return;
        for (JsonValue l = arr.child; l != null; l = l.next) {
            lines.add(new String[]{l.getString(0), l.getString(1), l.size > 2 ? l.getString(2) : null});
        }
    }

    private void buildCredits() {
        credits.setFillParent(true);
        credits.setBackground(st.solid(new Color(0.02f, 0.01f, 0.04f, 1f)));
        credits.setVisible(false);
        stage.addActor(credits);
    }

    private void buildDream() {
        Label l = new Label("Depok Selatan. Sore, pukul 16.40.", st.body);
        l.setFontScale(1.5f);
        dreamCard.setFillParent(true);
        dreamCard.setBackground(new TextureRegionDrawable(assets.region("menu_sky_dream")));
        TextureRegion logo = assets.region("logo_dream");
        dreamCard.add(new Image(logo)).size(logo.getRegionWidth() * 1.5f, logo.getRegionHeight() * 1.5f).row();
        dreamCard.add(l).padTop(18);
        dreamCard.setVisible(false);
        stage.addActor(dreamCard);
    }

    @Override
    public void show() {
        assets.playMusic("ending_" + endingId);
        InputMultiplexer mux = new InputMultiplexer(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                switch (keycode) {
                    case Keys.E: case Keys.SPACE: case Keys.ENTER: case Keys.NUMPAD_ENTER:
                        next();
                        return true;
                    case Keys.ESCAPE:
                        skip();
                        return true;
                    default:
                        return false;
                }
            }
        }, stage);
        Gdx.input.setInputProcessor(mux);
        game.markEnding(endingId);
        curtain.addAction(Actions.sequence(Actions.alpha(1f), Actions.fadeOut(1.2f)));
        titleCard.addAction(Actions.sequence(Actions.delay(3.2f), Actions.run(() -> {
            if (step == Step.TITLE) next();
        })));
    }

    private void next() {
        if (busy) return;
        switch (step) {
            case TITLE:
                titleCard.clearActions();
                titleCard.addAction(Actions.sequence(Actions.fadeOut(0.6f), Actions.visible(false)));
                step = Step.LINES;
                index = -1;
                textBox.setVisible(true);
                nextLine();
                break;
            case LINES:
                nextLine();
                break;
            case MESSAGE:
                startCredits();
                break;
            case CREDITS:
                finishCredits();
                break;
            case DREAM:
                toMenu();
                break;
            default:
                break;
        }
    }

    private void nextLine() {
        index++;
        if (index >= lines.size) {
            textBox.setVisible(false);
            step = Step.MESSAGE;
            messageCard.setVisible(true);
            messageCard.addAction(Actions.sequence(Actions.alpha(0f), Actions.fadeIn(0.8f)));
            return;
        }
        String[] l = lines.get(index);
        if (l[2] != null) setScene(l[2], true);
        String face = portraits.get(l[0]);
        if (face != null && assets.has(face)) {
            portrait.setDrawable(new TextureRegionDrawable(assets.region(face)));
            portrait.setVisible(true);
            portraitCell.size(64, 64).padRight(12);
        } else {
            portrait.setVisible(false);
            portraitCell.size(0, 0).padRight(0);
        }
        textBox.invalidateHierarchy();
        speakerLabel.setText(l[0]);
        textLabel.setText(UiStyles.escape(l[1]));
        textLabel.setStyle(l[0].isEmpty() ? st.dim : st.body);
        assets.play("blip", 0.4f, 1f);
    }

    private void setScene(String key, boolean animate) {
        String[] parts = key.split("\\+");
        boolean withCrack = parts.length > 1 && "crack".equals(parts[1]);
        if (!parts[0].equals(currentScene)) {
            if (!assets.has(parts[0])) {
                Gdx.app.error("EndingScreen", "Gambar ending tidak ada: " + parts[0]);
                return;
            }
            currentScene = parts[0];
            background.setDrawable(new TextureRegionDrawable(assets.region(parts[0])));
            if (animate) {
                background.clearActions();
                background.addAction(Actions.sequence(Actions.alpha(0.2f), Actions.fadeIn(0.9f)));
                assets.play("scan", 0.4f, 0.7f);
            }
        }
        if (withCrack && !crack.isVisible()) {
            crack.clearActions();
            crack.setVisible(true);
            crack.addAction(Actions.sequence(Actions.alpha(0f), Actions.delay(0.6f), Actions.fadeIn(0.2f),
                    Actions.alpha(0.5f, 0.1f), Actions.alpha(1f, 0.1f)));
            assets.play("rustle", 0.6f, 0.5f);
        } else if (!withCrack) {
            crack.clearActions();
            crack.setVisible(false);
        }
    }

    private void startCredits() {
        step = Step.CREDITS;
        messageCard.setVisible(false);
        credits.clearChildren();
        credits.setVisible(true);
        Table roll = new Table();
        String[] rows = {"THE LAST REMNANT", "", "Kelompok 7", "", "Cerita, kode, gambar, dan suara",
                "dibuat oleh Kelompok 7", "", "Terima kasih sudah bermain."};
        for (String r : rows) {
            Label l = new Label(r, r.equals("THE LAST REMNANT") ? st.warm : st.body);
            if (r.equals("THE LAST REMNANT")) l.setFontScale(2f);
            roll.add(l).padBottom(8).row();
        }
        credits.add(roll);
        roll.addAction(Actions.sequence(Actions.moveBy(0f, -260f), Actions.moveBy(0f, 260f, 6f),
                Actions.delay(2.5f), Actions.run(this::finishCredits)));
    }

    private void finishCredits() {
        if (step != Step.CREDITS) return;
        if (dreamAfter) {
            step = Step.DREAM;
            credits.setVisible(false);
            dreamCard.setVisible(true);
            dreamCard.addAction(Actions.sequence(Actions.alpha(0f), Actions.fadeIn(1.5f), Actions.delay(3f),
                    Actions.run(this::toMenu)));
        } else {
            toMenu();
        }
    }

    private void skip() {
        if (step == Step.TITLE || step == Step.LINES || step == Step.MESSAGE) {
            titleCard.setVisible(false);
            textBox.setVisible(false);
            messageCard.setVisible(false);
            startCredits();
        } else {
            next();
        }
    }

    private void toMenu() {
        if (busy) return;
        busy = true;
        step = Step.DONE;
        curtain.clearActions();
        curtain.addAction(Actions.sequence(Actions.fadeIn(1f), Actions.run(() -> game.changeScreen(new MainMenu(game)))));
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0f, 0f, 0f, 1f);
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
