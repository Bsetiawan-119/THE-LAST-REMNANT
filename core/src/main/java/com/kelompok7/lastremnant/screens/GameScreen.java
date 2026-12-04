package com.kelompok7.lastremnant.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectSet;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.kelompok7.lastremnant.LastRemnantGame;
import com.kelompok7.lastremnant.assets.GameAssets;
import com.kelompok7.lastremnant.combat.Attack;
import com.kelompok7.lastremnant.combat.Damageable;
import com.kelompok7.lastremnant.boss.BossArt;
import com.kelompok7.lastremnant.boss.BossListener;
import com.kelompok7.lastremnant.boss.Flashlight;
import com.kelompok7.lastremnant.boss.FxBurst;
import com.kelompok7.lastremnant.boss.PowerCocoon;
import com.kelompok7.lastremnant.boss.RootSpike;
import com.kelompok7.lastremnant.boss.SangExitium;
import com.kelompok7.lastremnant.combat.Enemy;
import com.kelompok7.lastremnant.ui.BossBar;
import com.kelompok7.lastremnant.combat.Health;
import com.kelompok7.lastremnant.combat.Inventory;
import com.kelompok7.lastremnant.combat.InventoryListener;
import com.kelompok7.lastremnant.combat.PickupResult;
import com.kelompok7.lastremnant.combat.RangedWeapon;
import com.kelompok7.lastremnant.combat.Supply;
import com.kelompok7.lastremnant.combat.SupplyPickup;
import com.kelompok7.lastremnant.combat.TargetDummy;
import com.kelompok7.lastremnant.combat.Weapon;
import com.kelompok7.lastremnant.combat.WeaponPickup;
import com.kelompok7.lastremnant.combat.WeaponSystem;
import com.kelompok7.lastremnant.combat.WeaponSystemListener;
import com.kelompok7.lastremnant.dialogue.Dialogue;
import com.kelompok7.lastremnant.dialogue.DialogueAction;
import com.kelompok7.lastremnant.dialogue.DialogueActionHandler;
import com.kelompok7.lastremnant.dialogue.DialogueRepository;
import com.kelompok7.lastremnant.dialogue.DialogueSession;
import com.kelompok7.lastremnant.entity.CharacterSprites;
import com.kelompok7.lastremnant.entity.Decor;
import com.kelompok7.lastremnant.entity.Direction;
import com.kelompok7.lastremnant.entity.Entity;
import com.kelompok7.lastremnant.entity.Interactable;
import com.kelompok7.lastremnant.entity.InteractionContext;
import com.kelompok7.lastremnant.entity.MemoryObject;
import com.kelompok7.lastremnant.entity.NPC;
import com.kelompok7.lastremnant.entity.Player;
import com.kelompok7.lastremnant.input.InputHandler;
import com.kelompok7.lastremnant.memory.Amulet;
import com.kelompok7.lastremnant.memory.Journal;
import com.kelompok7.lastremnant.memory.JournalEntry;
import com.kelompok7.lastremnant.memory.MemoryDatabase;
import com.kelompok7.lastremnant.memory.MemoryDevice;
import com.kelompok7.lastremnant.memory.MemoryEcho;
import com.kelompok7.lastremnant.puzzle.PuzzleBox;
import com.kelompok7.lastremnant.save.CheckpointFacade;
import com.kelompok7.lastremnant.save.SaveData;
import com.kelompok7.lastremnant.state.DialogueState;
import com.kelompok7.lastremnant.state.ExplorationState;
import com.kelompok7.lastremnant.state.GameStateManager;
import com.kelompok7.lastremnant.state.JournalState;
import com.kelompok7.lastremnant.state.PuzzleState;
import com.kelompok7.lastremnant.story.CharacterDatabase;
import com.kelompok7.lastremnant.story.CharacterInfo;
import com.kelompok7.lastremnant.story.StoryManager;
import com.kelompok7.lastremnant.ui.DialogueUI;
import com.kelompok7.lastremnant.ui.Hud;
import com.kelompok7.lastremnant.ui.WeaponHud;
import com.kelompok7.lastremnant.ui.JournalUI;
import com.kelompok7.lastremnant.ui.PuzzleUI;
import com.kelompok7.lastremnant.ui.UiStyles;
import com.kelompok7.lastremnant.util.Constants;
import com.kelompok7.lastremnant.world.Barrier;
import com.kelompok7.lastremnant.world.CollisionSystem;
import com.kelompok7.lastremnant.world.InspectPoint;
import com.kelompok7.lastremnant.world.Warp;
import com.kelompok7.lastremnant.world.World;

public class GameScreen extends ScreenAdapter implements InteractionContext, DialogueActionHandler,
        WeaponSystemListener, InventoryListener, Health.Listener, BossListener {
    public static final String MAP_PROPERTY = "lastremnant.map";

    private final LastRemnantGame game;
    private final GameAssets assets;
    private final SpriteBatch batch;

    private final OrthographicCamera camera = new OrthographicCamera();
    private final FitViewport viewport = new FitViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
    private final Vector2 cameraPos = new Vector2();
    private final Stage uiStage;

    private final World world;
    private final CollisionSystem collision;
    private final Player player;
    private final InputHandler inputHandler = InputHandler.withDefaultBindings();
    private final GameStateManager stateManager = new GameStateManager();
    private final StoryManager story = new StoryManager();
    private final CharacterDatabase characters;
    private final DialogueRepository dialogues;
    private final MemoryDatabase memories;
    private final Journal journal;
    private final MemoryDevice device;
    private final String mapPath;
    private final WeaponSystem weapons;
    private final CheckpointFacade checkpoint;
    private final SaveData restoreData;
    private boolean combatHintShown;

    private final UiStyles styles;
    private final Hud hud;
    private final WeaponHud weaponHud;
    private int lastHp;
    private int lastArmor;
    private final DialogueUI dialogueUI;
    private final JournalUI journalUI;
    private final PuzzleUI puzzleUI;
    private final Image curtain;

    private final Array<Entity> entities = new Array<>();
    private final Array<Interactable> interactables = new Array<>();
    private final Array<Interactable> candidates = new Array<>();
    private final Array<Rectangle> rooms = new Array<>();
    private final TextureRegion indicator;
    private final Vector2 tmpVec = new Vector2();
    private Interactable focus;
    private float time;
    private boolean leaving;

    private final Array<Vector2> waveSpawns = new Array<>();
    private final Array<Enemy> wave = new Array<>();
    private String pendingStage;
    private String pendingEnding;
    private SangExitium boss;
    private final Array<PowerCocoon> cocoons = new Array<>();
    private final Array<RootSpike> spikes = new Array<>();
    private final Array<Enemy> minions = new Array<>();
    private final Array<Entity> pendingAdd = new Array<>();
    private BossBar bossBar;
    private boolean clearMinions;
    private boolean clearSpikes;
    private BossArt bossArt;
    private Flashlight flashlight;
    private boolean huskAdded;
    private final Array<FxBurst> bursts = new Array<>();
    private final ObjectSet<Object> burstDone = new ObjectSet<>();
    private Image sceneImage;
    private Image sceneCrack;

    public GameScreen(LastRemnantGame game) {
        this(game, System.getProperty(MAP_PROPERTY, Constants.TEST_MAP));
    }

    public GameScreen(LastRemnantGame game, String mapPath) {
        this(game, mapPath, new Journal(), null);
    }

    public GameScreen(LastRemnantGame game, SaveData data) {
        this(game, data.mapPath, new Journal(), data);
    }

    private GameScreen(LastRemnantGame game, String mapPath, Journal journal, SaveData restoreData) {
        this.journal = journal;
        this.restoreData = restoreData;
        this.device = new MemoryDevice(journal);
        this.game = game;
        this.mapPath = mapPath;
        this.assets = game.getAssets();
        this.batch = game.getBatch();

        characters = CharacterDatabase.fromJson(assets.readData("characters.json"));
        dialogues = DialogueRepository.fromJson(assets.readData("dialogues.json"));
        memories = MemoryDatabase.fromJson(assets.readData("memories.json"));

        world = new World(mapPath, batch);
        collision = new CollisionSystem(world.getSolids(), world.getBounds());
        World.Spawn ps = world.findSpawn("player");
        player = new Player(ps != null ? ps.x : 48f, ps != null ? ps.y : 48f, collision);
        // iwan: [COSTUM] "zentra" otomatis diarahkan ke kostum yang dipilih di Profil
        player.setSprites(assets.characterSprites("zentra"));
        player.setFacing(ps != null ? Direction.parse(ps.prop("facing"), Direction.RIGHT) : Direction.RIGHT);
        entities.add(player);
        weapons = new WeaponSystem(collision, assets::region);
        weapons.spawnFromWorld(world);

        checkpoint = new CheckpointFacade(game.getSaveStore(), story, device, journal, player, weapons);
        // iwan: [CHECKPOINT] kalau layar dibuka dari simpanan, pulihkan kondisi game dari checkpoint
        checkpoint.restore(restoreData);
        // [W5 Iqbal] rompi/P3K/peluru yang sudah dipakai sebelum checkpoint tidak muncul lagi
        weapons.discardTakenSupplies(story::hasFlag);
        spawnEntities();
        createBoss();

        uiStage = new Stage(new FitViewport(Constants.UI_WIDTH, Constants.UI_HEIGHT), batch);
        styles = new UiStyles(assets);
        Image vignette = new Image(styles.vignette);
        vignette.setFillParent(true);
        vignette.setTouchable(Touchable.disabled);
        uiStage.addActor(vignette);
        bossBar = new BossBar(uiStage, styles);
        bossBar.setPlayerHp(player.getHealth().getCurrent(), player.getHealth().getMaximum());
        hud = new Hud(uiStage, styles, device, journal);
        weaponHud = new WeaponHud(uiStage, styles, assets::region, player.getInventory(), player.getHealth());
        sceneImage = new Image();
        sceneImage.setFillParent(true);
        sceneImage.setTouchable(Touchable.disabled);
        sceneImage.setVisible(false);
        uiStage.addActor(sceneImage);
        sceneCrack = new Image(assets.region("sky_crack"));
        sceneCrack.setFillParent(true);
        sceneCrack.setTouchable(Touchable.disabled);
        sceneCrack.setVisible(false);
        uiStage.addActor(sceneCrack);
        dialogueUI = new DialogueUI(uiStage, styles, assets, characters);
        journalUI = new JournalUI(uiStage, styles, assets, journal, device);
        puzzleUI = new PuzzleUI(uiStage, styles, assets);
        curtain = styles.fadeCurtain();
        uiStage.addActor(curtain);
        indicator = assets.region("indicator");

        story.addListener(hud);
        journal.addListener(hud);

        hud.onObjectiveChanged(story.getObjective());

        weapons.addListener(this);
        player.getInventory().addListener(this);
        player.getHealth().addListener(this);
        lastHp = player.getHealth().getCurrent();
        lastArmor = player.getHealth().getArmor();
    }

    private World.Spawn bossSpawn;

    private void spawnEntities() {
        for (World.Spawn s : world.getSpawns()) {
            switch (s.kind) {
                case "npc": {
                    CharacterInfo info = characters.get(s.prop("npcId"));
                    NPC npc = new NPC(info, assets.characterSprites(info.getSpriteKey()), s.x, s.y,
                            Direction.parse(s.prop("facing"), Direction.DOWN));
                    entities.add(npc);
                    interactables.add(npc);
                    collision.addEntity(npc);
                    break;
                }
                // iwan: [INTERAKSI] objek kind=memory di peta (layangan, foto, radio) dibuat jadi MemoryObject
                case "memory": {
                    MemoryEcho echo = memories.getEcho(s.prop("memoryId"));
                    MemoryObject obj = new MemoryObject(echo, device, assets.region(echo.getSpriteKey()),
                            assets.region("glow"), assets.region("pixel"), s.x, s.y);
                    entities.add(obj);
                    interactables.add(obj);
                    break;
                }

                case "enemy": {
                    if ("boneka".equals(s.prop("enemyId"))) {
                        Enemy enemy = new Enemy(s.x, s.y, player, collision, assets.characterSprites("boneka"));
                        entities.add(enemy);
                        weapons.addTarget(enemy);
                    }
                    break;
                }
                case "dummy": {
                    TargetDummy d = new TargetDummy(s.x, s.y, parseInt(s.prop("hp"), 3),
                            assets.region("dummy"), assets.region("dummy_broken"));
                    entities.add(d);
                    collision.addEntity(d);
                    weapons.addTarget(d);
                    break;
                }
                case "warp": {
                    Warp w = Warp.fromSpawn(s, world::findSpawnByName, story);
                    entities.add(w);
                    interactables.add(w);
                    break;
                }
                // iwan: [PUZZLE] objek kind=barrier di peta: rak rahasia (scanned_radio) dan puing (tv_watched)
                case "barrier": {
                    String closed = s.prop("sprite");
                    String opened = s.prop("openSprite");
                    Barrier b = new Barrier(s.bounds(new Rectangle()), this::canOpenBarrier, s.prop("openFlag"),
                            closed != null ? assets.region(closed) : null,
                            opened != null ? assets.region(opened) : null);
                    b.setOnOpened(() -> {
                        assets.play("confirm", 0.6f, 0.7f);
                        hud.showToast("Sesuatu bergeser...");
                    });
                    entities.add(b);
                    collision.addEntity(b);
                    break;
                }
                case "inspect": {
                    InspectPoint ip = InspectPoint.fromSpawn(s, story);
                    entities.add(ip);
                    interactables.add(ip);
                    break;
                }
                case "room": {
                    rooms.add(s.bounds(new Rectangle()));
                    break;
                }

                case "puzzle": {
                    String closed = s.prop("sprite");
                    String opened = s.prop("openSprite");
                    PuzzleBox box = PuzzleBox.fromSpawn(s, story,
                            closed != null ? assets.region(closed) : null,
                            opened != null ? assets.region(opened) : null);
                    entities.add(box);
                    interactables.add(box);
                    break;
                }
                case "spawn": {
                    waveSpawns.add(new Vector2(s.x, s.y));
                    break;
                }
                case "power": {
                    PowerCocoon c = new PowerCocoon(s.x, s.y, assets.frames("obj_cocoon", 16, 32));
                    cocoons.add(c);
                    entities.add(c);
                    weapons.addTarget(c);
                    break;
                }
                case "boss": {
                    bossSpawn = s;
                    break;
                }
                case "decor": {
                    String img = s.prop("img");
                    if (img == null || !assets.has(img)) {
                        Gdx.app.error("GameScreen", "Gambar dekor tidak terdaftar: " + img);
                        break;
                    }
                    TextureRegion r = assets.region(img);
                    if (s.prop("iw") != null) {
                        r = new TextureRegion(r.getTexture(), parseInt(s.prop("ix"), 0), parseInt(s.prop("iy"), 0),
                                parseInt(s.prop("iw"), 16), parseInt(s.prop("ih"), 16));
                    }
                    entities.add(new Decor(s.x, s.y, r, s.prop("showFlag"), story));
                    break;
                }
                default:
                    break;
            }
        }
    }

    // iwan: [PUZZLE] puing gang Stage 1 butuh flag tv_watched DAN Amulet Kenang; lainnya cukup flag
    private boolean canOpenBarrier(String flag) {
        if ("tv_watched".equals(flag) && !device.hasAmulet(Amulet.KENANG)) return false;
        return story.hasFlag(flag);
    }

    @Override
    public void show() {
        InputMultiplexer mux = new InputMultiplexer();
        mux.addProcessor(uiStage);
        mux.addProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                return !leaving && stateManager.keyDown(keycode);
            }
        });
        mux.addProcessor(inputHandler);
        Gdx.input.setInputProcessor(mux);

        snapCamera();
        stateManager.set(new ExplorationState(this));
        curtain.addAction(Actions.sequence(Actions.alpha(1f), Actions.fadeOut(1.1f)));
        boolean stageStart = restoreData == null || restoreData.stageStart;
        if (!stageStart) {
            // iwan: [CHECKPOINT] tampilkan tulisan CHECKPOINT saat hidup lagi dari checkpoint
            hud.showLocation("CHECKPOINT", world.getDisplayName());
        } else if (Constants.TEST_MAP.equals(mapPath)) {
            hud.showLocation("DEPOK SELATAN", world.getDisplayName() + "  -  16.40");
            startDialogue("intro", null);
        } else {
            device.activate();
            hud.showLocation(world.getProperty("stageTitle", "STAGE " + world.getProperty("stage", "1")),
                    world.getDisplayName());
            story.setObjective(world.getProperty("objective", "Ambil pistol di pos ronda, lalu cari rumah No. 17."));
            String intro = world.getProperty("introDialogue", null);
            int initialWaveSize = parseInt(world.getProperty("initialWaveSize", null), 0);
            Runnable onIntroFinished = initialWaveSize > 0
                    ? () -> spawnWave(player.getX(), player.getY(), initialWaveSize)
                    : null;
            if (intro != null) {
                startDialogue(intro, onIntroFinished);
            } else if (onIntroFinished != null) {
                onIntroFinished.run();
            }
        }

        // iwan: [CHECKPOINT] stage dimulai dari awal: langsung buat checkpoint awal stage
        if (restoreData == null) checkpoint.autoSaveStageStart(mapPath);
        String pending = game.takePendingDialogue();
        if (pending != null && dialogues.has(pending)) startDialogue(pending, null);
        if (boss != null && boss.getPhase() != SangExitium.Phase.DORMANT) showBossBar();
        assets.playMusic(musicForStage());
    }

    private String musicForStage() {
        if (boss != null && boss.getPhase() != SangExitium.Phase.DORMANT) return "boss";
        if (Constants.TEST_MAP.equals(mapPath)) return "intro";
        if (Constants.STAGE2_MAP.equals(mapPath)) return "stage2";
        if ("maps/jantung_kalpataru.tmx".equals(mapPath)) return "stage3";
        return "stage1";
    }

    private void createBoss() {
        if (bossSpawn == null) return;
        bossArt = new BossArt(assets.frames("exitium", BossArt.FRAME, BossArt.FRAME),
                assets.characterSprites("exitium_kecil"), assets.characterSprites("exitium_kecil_hit"),
                assets.frames("fx_note", 8, 8));
        flashlight = new Flashlight(assets.region("fx_light_cone"), assets.region("wpn_flashlight_held"));
        boss = new SangExitium(bossSpawn.x, bossSpawn.y, player, collision, story, this, cocoons, bossArt);
        entities.add(boss);
        weapons.addTarget(boss);
    }

    private void showBossBar() {
        bossBar.show();
        bossBar.setPhase(boss.getPhase().getTitle());
        bossBar.setPlayerHp(player.getHealth().getCurrent(), player.getHealth().getMaximum());
        if (boss.getPhase() == SangExitium.Phase.RINDU) {
            bossBar.setDream(true);
            enterRinduVisuals();
        }
    }

    private void enterRinduVisuals() {
        if (!flashlight.isOwned()) {
            flashlight.give();
            hud.showToast("Zentra menemukan senter Kruk. Tahan [L] untuk menyorot.");
        }
        if (!huskAdded && bossArt.fallen() != null) {
            huskAdded = true;
            pendingAdd.add(new Decor(bossSpawn.x, bossSpawn.y - 6f, bossArt.fallen(), null, null)
                    .tint(0.5f, 0.45f, 0.58f, 1f));
        }
    }

    @Override
    public void onBossPhaseChanged(SangExitium b, SangExitium.Phase phase) {
        assets.playMusic("boss");
        showBossBar();
        hud.showToast("Sang Exitium - " + phase.getTitle());
        if (phase == SangExitium.Phase.SESAL) {
            clearSpikes = true;
            // iwan: [CHECKPOINT] boss masuk fase 2: simpan checkpoint supaya mati tidak mengulang fase 1
            story.setFlag(SangExitium.FLAG_PHASE2);
            story.setObjective("Saat Sang Exitium bernyanyi, tembak intinya.");
            checkpoint.saveCheckpoint(mapPath);
        } else if (phase == SangExitium.Phase.RINDU) {
            story.setFlag(SangExitium.FLAG_PHASE2);
            // iwan: [CHECKPOINT] boss masuk fase 3: simpan checkpoint fase 3
            story.setFlag(SangExitium.FLAG_PHASE3);
            story.setObjective("Sorot Exitium dengan senter [L] sampai membeku, lalu tusuk dengan pisau.");
            clearMinions = true;
            clearSpikes = true;
            bossBar.setDream(true);
            checkpoint.saveCheckpoint(mapPath);
            if (!story.hasFlag("senter_kruk") && dialogues.has("s3_senter")) startDialogue("s3_senter", null);
        }
    }

    @Override
    public void onBossMaskBroken(SangExitium b) {
        story.setFlag(SangExitium.FLAG_MASK);
        if (dialogues.has("s3_kruk")) startDialogue("s3_kruk", null);
    }

    @Override
    public void onBossDefeated(SangExitium b) {
        assets.playMusic("stage3");
        bossBar.hide();
        flashlight.take();
        burst(b.getX(), b.getY(), "fx_hit", 16, 0.08f);
        assets.play("scan", 0.8f, 0.7f);
        player.setSpeed(Constants.PLAYER_SPEED);
        clearMinions = true;
        clearSpikes = true;
        story.setFlag("exitium_kalah");
        startDialogue("s3_kebenaran", null);
    }

    @Override
    public void spawnRootSpike(float x, float y) {
        RootSpike sp = new RootSpike(x, y, player, assets.frames("fx_warning", 16, 16), assets.frames("fx_root", 16, 48));
        spikes.add(sp);
        pendingAdd.add(sp);
    }

    @Override
    public void spawnMinions(int count) {
        if (waveSpawns.size == 0) return;
        CharacterSprites sprites = assets.characterSprites(world.getProperty("minionEnemy", "boneka"));
        int spawned = 0;
        for (Vector2 p : findEnemySpawnPoints(player.getX(), player.getY())) {
            if (minions.size >= 4 || spawned >= count) break;
            if (minionNear(p)) continue;
            Enemy e = new Enemy(p.x, p.y, player, collision, sprites);
            minions.add(e);
            pendingAdd.add(e);
            weapons.addTarget(e);
            spawned++;
        }
    }

    private boolean minionNear(Vector2 point) {
        for (Enemy minion : minions) {
            if (minion.isAlive() && point.dst2(minion.getPosition()) < 24f * 24f) return true;
        }
        return false;
    }

    @Override
    public void setBossSinging(boolean singing) {
        bossBar.setSinging(singing);
        player.setSpeed(singing ? Constants.PLAYER_SPEED * 0.6f : Constants.PLAYER_SPEED);
        if (singing) {
            assets.play("rustle", 0.7f, 0.6f);
            hud.showToast("Sang Exitium bernyanyi nina bobo... intinya terbuka!");
        }
    }

    @Override
    public void onBossHint(String text) {
        hud.showToast(text);
    }

    private void burst(float x, float y, String key, int size, float frameTime) {
        FxBurst fx = new FxBurst(x, y, assets.frames(key, size, size), frameTime);
        bursts.add(fx);
        pendingAdd.add(fx);
    }

    private void checkBursts() {
        for (PowerCocoon c : cocoons) {
            if (!c.isAlive() && burstDone.add(c)) {
                burst(c.getX(), c.getY() + 4f, "fx_cotton", 24, 0.07f);
                assets.play("rustle", 0.6f, 1.3f);
            }
        }
        for (int i = minions.size - 1; i >= 0; i--) {
            Enemy minion = minions.get(i);
            if (minion.isAlive()) continue;
            burst(minion.getX(), minion.getY(), "fx_cotton", 24, 0.07f);
            entities.removeValue(minion, true);
            weapons.removeTarget(minion);
            minions.removeIndex(i);
        }
        for (int i = bursts.size - 1; i >= 0; i--) {
            FxBurst fx = bursts.get(i);
            if (fx.isFinished()) {
                bursts.removeIndex(i);
                entities.removeValue(fx, true);
            }
        }
    }

    private void updateFlashlight(float delta) {
        if (flashlight == null) return;
        boolean want = inputHandler.isEnabled() && Gdx.input.isKeyPressed(Keys.L);
        flashlight.update(delta, want);
        if (boss != null && boss.getPhase() == SangExitium.Phase.RINDU
                && flashlight.covers(player.getX(), player.getY() + 10f, player.getFacing(), boss.getX(), boss.getY() + 8f)
                && boss.illuminate()) {
            assets.play("scan", 0.5f, 1.4f);
        }
        bossBar.setFlashlight(flashlight.isOwned(), flashlight.getCharge(), flashlight.isOn());
    }

    private void showScene(String v) {
        if (v == null || v.isEmpty() || "off".equals(v)) {
            sceneImage.clearActions();
            sceneImage.addAction(Actions.sequence(Actions.fadeOut(0.6f), Actions.visible(false)));
            sceneCrack.clearActions();
            sceneCrack.addAction(Actions.sequence(Actions.fadeOut(0.6f), Actions.visible(false)));
            return;
        }
        String[] parts = v.split("\\+");
        if (!assets.has(parts[0])) {
            Gdx.app.error("GameScreen", "Gambar adegan tidak ada: " + parts[0]);
            return;
        }
        sceneImage.setDrawable(new TextureRegionDrawable(assets.region(parts[0])));
        sceneImage.clearActions();
        sceneImage.setVisible(true);
        sceneImage.addAction(Actions.sequence(Actions.alpha(0f), Actions.fadeIn(0.8f)));
        boolean crack = parts.length > 1 && "crack".equals(parts[1]);
        sceneCrack.clearActions();
        sceneCrack.setVisible(crack);
        if (crack) sceneCrack.addAction(Actions.sequence(Actions.alpha(0f), Actions.delay(0.4f), Actions.fadeIn(0.3f),
                Actions.alpha(0.6f, 0.15f), Actions.alpha(1f, 0.15f)));
    }

    private void goToEnding(String endingId) {
        if (leaving) return;
        leaving = true;
        inputHandler.setEnabled(false);
        player.stop();
        boolean maaf = story.hasFlag("maaf");
        curtain.clearActions();
        curtain.addAction(Actions.sequence(Actions.fadeIn(1.4f),
                Actions.run(() -> game.changeScreen(new EndingScreen(game, endingId, maaf)))));
    }

    @Override
    public void render(float delta) {
        delta = Math.min(delta, Constants.MAX_DELTA);
        time += delta;

        stateManager.update(delta);
        hud.update(delta);
        weaponHud.setVisible(!leaving && stateManager.isCurrent(ExplorationState.class));
        weaponHud.update(delta);

        ScreenUtils.clear(0.06f, 0.05f, 0.09f, 1f);
        viewport.apply();

        camera.position.set(Math.round(cameraPos.x), Math.round(cameraPos.y), 0f);
        camera.update();

        batch.setColor(1f, 1f, 1f, 1f);
        world.renderBelow(camera);
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        weapons.renderFloor(batch);
        entities.sort((a, b) -> Float.compare(b.getDepth(), a.getDepth()));
        for (Entity e : entities) {
            e.render(batch);
        }
        if (flashlight != null) flashlight.render(batch, player.getX(), player.getY() + 10f, player.getFacing());
        weapons.renderEffects(batch);
        batch.end();
        world.renderAbove(camera);

        if (focus != null) {
            batch.begin();
            Vector2 p = focus.getIndicatorPosition(tmpVec);
            float bob = Math.round(MathUtils.sin(time * 5f) * 1.5f);
            batch.draw(indicator, Math.round(p.x - indicator.getRegionWidth() / 2f), Math.round(p.y + 3f + bob));
            batch.end();
        }

        uiStage.getViewport().apply();
        uiStage.act(delta);
        uiStage.draw();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, false);
        uiStage.getViewport().update(width, height, true);
    }

    @Override
    public void pause() {
        inputHandler.reset();
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        story.removeListener(hud);
        journal.removeListener(hud);
        weapons.removeListener(this);
        player.getInventory().removeListener(this);
        player.getHealth().removeListener(this);
        world.dispose();
        uiStage.dispose();
    }

    public void updateWorld(float delta) {
        if (leaving) return;
        if (clearMinions) {
            clearMinions = false;
            for (Enemy m : minions) {
                entities.removeValue(m, true);
                weapons.removeTarget(m);
            }
            minions.clear();
        }
        boolean frozen = !inputHandler.isEnabled();
        for (Entity e : entities) {
            if (clearSpikes && e instanceof RootSpike) continue;
            if (frozen && (e instanceof Enemy || e instanceof SangExitium || e instanceof RootSpike
                    || e instanceof PowerCocoon)) continue;
            e.update(delta);
        }
        if (clearSpikes) {
            for (RootSpike spike : spikes) {
                entities.removeValue(spike, true);
                pendingAdd.removeValue(spike, true);
            }
            spikes.clear();
            clearSpikes = false;
        }
        if (pendingAdd.size > 0) {
            entities.addAll(pendingAdd);
            pendingAdd.clear();
        }
        for (int i = spikes.size - 1; i >= 0; i--) {
            RootSpike sp = spikes.get(i);
            if (sp.isFinished()) {
                spikes.removeIndex(i);
                entities.removeValue(sp, true);
            }
        }
        if (boss != null) {
            bossBar.setProgress(boss.getProgress());
            bossBar.update(delta);
            updateFlashlight(delta);
            checkBursts();
        }
        weapons.update(delta, player);
        updateCamera(delta);
    }

    // iwan: [INTERAKSI] pilih benda yang bisa diinteraksi paling dekat dengan kotak probe MC
    public Interactable findInteractTarget() {
        Rectangle probe = player.getInteractionProbe();
        Interactable best = null;
        float bestDist = Float.MAX_VALUE;
        candidates.clear();
        candidates.addAll(interactables);
        for (WeaponPickup wp : weapons.getFloorItems()) candidates.add(wp);
        for (SupplyPickup sp : weapons.getSupplies()) candidates.add(sp);
        for (Interactable it : candidates) {
            if (!it.canInteract()) continue;
            Rectangle b = it.getInteractBounds();
            if (!b.overlaps(probe)) continue;
            float cx = b.x + b.width / 2f - player.getX();
            float cy = b.y + b.height / 2f - player.getY();
            float d = cx * cx + cy * cy;
            if (d < bestDist) {
                bestDist = d;
                best = it;
            }
        }
        return best;
    }

    // iwan: [INTERAKSI] tampilkan tulisan petunjuk [E] di HUD untuk benda yang sedang dituju
    public void setFocus(Interactable target) {
        focus = target;
        hud.setPrompt(target != null ? target.getInteractLabel(this) : null);
    }

    public void openJournal() {
        stateManager.push(new JournalState(this));
    }

    public void returnToMenu() {
        if (leaving) return;
        leaving = true;
        inputHandler.setEnabled(false);
        assets.play("select", 0.6f, 0.8f);
        curtain.clearActions();
        curtain.addAction(Actions.sequence(Actions.fadeIn(0.5f),
                Actions.run(() -> game.changeScreen(new MainMenu(game)))));
    }

    private void updateCamera(float delta) {
        float tx = player.getX();
        float ty = player.getY() + 12f;
        float k = Math.min(1f, delta * Constants.CAMERA_LERP);
        cameraPos.x += (tx - cameraPos.x) * k;
        cameraPos.y += (ty - cameraPos.y) * k;
        clampCamera();
    }

    private void snapCamera() {
        cameraPos.set(player.getX(), player.getY() + 12f);
        clampCamera();
    }

    private void clampCamera() {
        Rectangle room = currentRoom();
        Rectangle b = room != null ? room : world.getBounds();
        float hw = Constants.WORLD_WIDTH / 2f;
        float hh = Constants.WORLD_HEIGHT / 2f;
        cameraPos.x = b.width <= hw * 2 ? b.x + b.width / 2f : MathUtils.clamp(cameraPos.x, b.x + hw, b.x + b.width - hw);
        cameraPos.y = b.height <= hh * 2 ? b.y + b.height / 2f : MathUtils.clamp(cameraPos.y, b.y + hh, b.y + b.height - hh);
    }

    private Rectangle currentRoom() {
        for (Rectangle r : rooms) {
            if (r.contains(player.getX(), player.getY())) return r;
        }
        return null;
    }

    @Override
    public Player getPlayer() {
        return player;
    }

    @Override
    public StoryManager getStory() {
        return story;
    }

    @Override
    public MemoryDevice getMemoryDevice() {
        return device;
    }

    @Override
    public void startDialogue(String dialogueId, Runnable onFinished) {
        if (!dialogues.has(dialogueId)) {
            Gdx.app.error("GameScreen", "Dialog tidak ditemukan: " + dialogueId);
            if (onFinished != null) onFinished.run();
            return;
        }
        startDialogue(dialogues.get(dialogueId), onFinished);
    }

    @Override
    public void startDialogue(Dialogue dialogue, Runnable onFinished) {
        DialogueSession session = new DialogueSession(dialogue, story, this);
        Runnable next = () -> {
            if (onFinished != null) onFinished.run();

            if (pendingEnding != null) {
                String ending = pendingEnding;
                pendingEnding = null;
                goToEnding(ending);
                return;
            }
            if (pendingStage != null) {
                String target = pendingStage;
                pendingStage = null;
                goToStage(target);
                return;
            }
            if ("sari_photo".equals(dialogue.getId()) && story.hasFlag("bangun_done")) {
                enterStage1();
            }
        };
        stateManager.push(new DialogueState(this, session, next));
    }

    public void enterStage1() {
        goToStage(Constants.STAGE1_MAP);
    }

    public void goToStage(String nextMapPath) {
        if (leaving) return;
        leaving = true;
        inputHandler.setEnabled(false);
        player.stop();
        assets.play("scan", 0.8f, 0.75f);
        // iwan: [CHECKPOINT] pindah stage: simpan dulu lalu buka peta stage berikutnya
        SaveData next = checkpoint.saveForNextStage(nextMapPath);
        curtain.clearActions();
        curtain.addAction(Actions.sequence(
                Actions.fadeIn(0.8f),
                Actions.run(() -> game.changeScreen(new GameScreen(game, next)))
        ));
    }

    public void saveGame() {
        if (leaving || !player.getHealth().isAlive()) return;
        // iwan: [CHECKPOINT] F5: simpan manual
        if (checkpoint.manualSave(mapPath)) {
            assets.play("confirm", 0.6f, 1.1f);
            hud.showToast("Permainan disimpan.");
        } else {
            hud.showToast("Gagal menyimpan permainan.");
        }
    }

    // iwan: [CHECKPOINT] MC mati: muat checkpoint AUTO terakhir lalu buka ulang peta dari situ
    public void respawn() {
        if (leaving) return;
        leaving = true;
        inputHandler.setEnabled(false);
        player.stop();
        hud.showToast("Zentra tumbang... kembali ke checkpoint.");
        if (boss != null && boss.getPhase() == SangExitium.Phase.RINDU) game.setPendingDialogue("s3_mimpi");

        SaveData point = checkpoint.loadRespawnPoint();
        if (point == null || !mapPath.equals(point.mapPath)) point = restoreData;
        final SaveData target = point;
        curtain.clearActions();
        curtain.addAction(Actions.sequence(
                Actions.delay(0.8f),
                Actions.fadeIn(0.8f),
                Actions.run(() -> game.changeScreen(target != null
                        ? new GameScreen(game, target)
                        : new GameScreen(game, mapPath)))
        ));
    }

    @Override
    // iwan: [INTERAKSI] setelah radio/layangan/foto dipindai: perbarui tujuan (x/3 benda terpindai)
    public void onEchoScanned(MemoryEcho echo, JournalEntry entry) {
        assets.play("scan", 0.8f, 1f);

        if (Constants.STAGE1_MAP.equals(mapPath) && "radio".equals(echo.getId())) {
            story.setObjective("Masuk ke ruang rahasia dan nyalakan TV.");
            return;
        }
        int done = device.getScannedCount();
        int total = memories.echoCount();
        if (done < total) {
            story.setObjective("Pindai benda bermakna dengan The Remnant (" + done + "/" + total + ").");
        } else {
            story.setObjective("Tunjukkan foto lama dari bangku taman kepada Bu Sari.");
        }
    }

    @Override
    public void teleportPlayer(float x, float y, Direction facing) {
        inputHandler.setEnabled(false);
        player.stop();
        assets.play("select", 0.5f, 0.7f);
        curtain.clearActions();
        curtain.addAction(Actions.sequence(Actions.fadeIn(0.18f), Actions.run(() -> {
            player.setPosition(x, y);
            if (facing != null) player.setFacing(facing);
            snapCamera();
            if (stateManager.isCurrent(ExplorationState.class)) inputHandler.setEnabled(true);
            // iwan: [CHECKPOINT] perpustakaan: tiap masuk/keluar ruangan otomatis simpan checkpoint (checkpoint per ruangan)
            if ("true".equals(world.getProperty("checkpointOnWarp", "false")) && checkpoint.saveCheckpoint(mapPath)) {
                hud.showToast("Checkpoint tersimpan.");
            }
        }), Actions.fadeOut(0.25f)));
    }

    @Override
    public void openPuzzle(PuzzleBox box) {
        if (leaving) return;
        stateManager.push(new PuzzleState(this, box));
    }

    // iwan: [PUZZLE] kotak terbuka: set flag lalu putar dialog hadiah (Amulet Sesal + kunci akar)
    public void onPuzzleSolved(PuzzleBox box) {
        story.setFlag(box.getSolvedFlag());
        if (box.getRewardDialogueId() != null) startDialogue(box.getRewardDialogueId(), null);
    }

    @Override
    public void onWarpTrigger(String trigger, float x, float y) {
        if ("wave".equals(trigger)) {
            int size = parseInt(world.getProperty("waveSize", null), Constants.WAVE_SIZE);
            spawnWave(x, y, size);
        }
    }

    private void spawnWave(float px, float py, int size) {
        if (waveSpawns.size == 0) return;
        for (Enemy old : wave) {
            entities.removeValue(old, true);
            weapons.removeTarget(old);
        }
        wave.clear();

        if (size <= 0) return;
        String spriteKey = world.getProperty("waveEnemy", "penghapus");
        CharacterSprites sprites;
        try {
            sprites = assets.characterSprites(spriteKey);
        } catch (IllegalArgumentException e) {
            Gdx.app.error("GameScreen", "Sprite gelombang tidak terdaftar: " + spriteKey + ", pakai boneka");
            sprites = assets.characterSprites("boneka");
        }

        Enemy.Profile profile = "penghapus".equals(spriteKey) ? Enemy.Profile.PENGHAPUS : Enemy.Profile.BONEKA;
        for (Vector2 point : findEnemySpawnPoints(px, py)) {
            if (wave.size >= size) break;
            Enemy enemy = new Enemy(point.x, point.y, player, collision, sprites, profile);
            entities.add(enemy);
            weapons.addTarget(enemy);
            wave.add(enemy);
        }
        if (wave.notEmpty()) {
            assets.play("rustle", 0.9f, 1f);
            hud.showToast("Kertas-kertas berdesir... sesuatu bangun di antara rak.");
        }
    }

    private Array<Vector2> findEnemySpawnPoints(float x, float y) {
        Array<Vector2> available = new Array<>();
        Rectangle feet = new Rectangle();
        float minimumDistance2 = Constants.WAVE_MIN_DISTANCE * Constants.WAVE_MIN_DISTANCE;
        for (Vector2 point : waveSpawns) {
            if (point.dst2(x, y) < minimumDistance2) continue;
            feet.set(point.x - 5f, point.y, 10f, 8f);
            if (!collision.isBlocked(feet, null)) available.add(point);
        }
        available.shuffle();
        return available;
    }

    @Override
    public void onHealthChanged(Health health) {
        // [W5 Iqbal] darah & rompi sudah tampil di panel senjata; di sini cukup suara + toast rompi robek
        boolean hurt = health.getCurrent() < lastHp || health.getArmor() < lastArmor;
        if (hurt && health.getLastAbsorbed() > 0) {
            assets.play("armor", 0.6f, 0.7f);
            if (health.getArmor() == 0) hud.showToast("Rompi Zentra robek!");
        } else if (hurt) {
            assets.play("hurt", 0.7f, MathUtils.random(0.95f, 1.05f));
        }
        lastHp = health.getCurrent();
        lastArmor = health.getArmor();
        if (bossBar != null) bossBar.setPlayerHp(health.getCurrent(), health.getMaximum());
        // iwan: [CHECKPOINT] darah MC habis: kembali ke checkpoint
        if (!health.isAlive()) respawn();
    }

    @Override
    public void onAttack(Attack attack) {
        if (attack.getKind() == Attack.Kind.MELEE) {
            assets.play("slash", 0.6f, MathUtils.random(0.9f, 1.1f));
        } else if (com.kelompok7.lastremnant.combat.Shotgun.ID.equals(attack.getWeaponId())) {
            assets.play("shotgun", 0.8f, MathUtils.random(0.95f, 1.05f));
        } else {
            assets.play("shot", 0.7f, MathUtils.random(0.95f, 1.05f));
        }
    }

    @Override
    public void onHit(Damageable target, Attack attack) {
        assets.play("blip", 0.6f, target.isAlive() ? 0.7f : 0.45f);
    }

    @Override
    public void onPickedUp(Weapon weapon, PickupResult result) {
        assets.play("pickup", 0.8f, 1f);
        if (result.getType() == PickupResult.Type.MERGED) {
            hud.showToast("Peluru " + weapon.getDisplayName().toLowerCase() + " ditambahkan.");
        } else if (!combatHintShown) {
            combatHintShown = true;
            hud.showToast("K serang  -  R isi ulang  -  Q / roda / 1-3 ganti  -  G buang");
        }
    }

    @Override
    public void onDropped(Weapon weapon) {
        assets.play("select", 0.5f, 0.6f);
        hud.showToast(weapon.getDisplayName() + " dibuang.");
    }

    // [W5 Iqbal] rompi / P3K / kotak peluru dipakai
    @Override
    public void onSupplyUsed(SupplyPickup p) {
        if (p.getTakenFlag() != null) story.setFlag(p.getTakenFlag());
        Supply s = p.getSupply();
        switch (s) {
            case ARMOR:
                assets.play("armor", 0.8f, 1f);
                hud.showToast("Rompi dipakai. Rompi " + player.getHealth().getArmor() + "/" + player.getHealth().getMaxArmor());
                break;
            case MEDKIT:
                assets.play("heal", 0.8f, 1f);
                hud.showToast("Luka dibalut. Darah " + player.getHealth().getCurrent() + "/" + player.getHealth().getMaximum());
                break;
            default:
                assets.play("pickup", 0.8f, 0.85f);
                hud.showToast("+" + p.getAmount() + " " + s.getDisplayName().toLowerCase());
                break;
        }
    }

    @Override
    public void onActionRejected(String reason) {
        hud.showToast(reason);
    }

    @Override
    public void onActiveWeaponChanged(Weapon weapon, int slot) {
        String ammo = weapon.getAmmoText();
        hud.showToast("[" + (slot + 1) + "] " + weapon.getDisplayName() + (ammo != null ? "  " + ammo : ""));
    }

    @Override
    public void onAmmoChanged(Weapon weapon) {
        if (weapon instanceof RangedWeapon) {
            RangedWeapon r = (RangedWeapon) weapon;
            if (r.isReloading()) {
                assets.play("reload", 0.7f, 1f);
            } else if (r.isEmpty() && r.getReserve() == 0) {
                assets.play("empty", 0.7f, 1f);
                hud.showToast(weapon.getDisplayName() + " kosong.");
            }
        }
    }

    private static int parseInt(String s, int fallback) {
        try {
            return s == null ? fallback : Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    @Override
    public void onDialogueAction(DialogueAction action) {
        String v = action.getValue();
        switch (action.getType()) {
            // iwan: [PUZZLE] aksi flag dari dialog: mis. key_perunggu didapat setelah urutan laci benar
            case "flag":
                story.setFlag(v);
                break;
            case "amulet":
                Amulet amulet = Amulet.fromId(v);
                if (device.collectAmulet(amulet)) {
                    assets.play("confirm");
                    hud.showToast(amulet.fragment().getTitle() + " diperoleh!");
                }
                if (device.hasAmulet(amulet)) story.setFlag("amulet_" + v);
                break;
            case "unflag":
                story.clearFlag(v);
                break;
            case "objective":
                story.setObjective(v);
                break;
            case "device":
                if ("on".equals(v)) device.activate();
                break;
            case "note":
                journal.addEntry(memories.createNote(v));
                break;
            case "sfx":
                assets.play(v);
                break;
            case "toast":
                hud.showToast(v);
                break;
            case "stage":
                if (Gdx.files.internal(v).exists()) {
                    pendingStage = v;
                } else {
                    Gdx.app.error("GameScreen", "Peta stage belum ada: " + v);
                    hud.showToast("(Peta belum dibuat: " + v + ")");
                }
                break;
            // iwan: [CHECKPOINT] aksi checkpoint dari dialog (mis. setelah dapat kunci) menyimpan checkpoint
            case "checkpoint":
                if (checkpoint.saveCheckpoint(mapPath)) hud.showToast("Checkpoint tersimpan.");
                break;
            case "ending":
                pendingEnding = v;
                break;
            case "scene":
                showScene(v);
                break;
            default:
                Gdx.app.error("GameScreen", "Aksi dialog tidak dikenal: " + action);
        }
    }

    public InputHandler getInputHandler() {
        return inputHandler;
    }

    public GameStateManager getStateManager() {
        return stateManager;
    }

    public Hud getHud() {
        return hud;
    }

    public DialogueUI getDialogueUI() {
        return dialogueUI;
    }

    public JournalUI getJournalUI() {
        return journalUI;
    }

    public PuzzleUI getPuzzleUI() {
        return puzzleUI;
    }

    public Journal getJournal() {
        return journal;
    }

    public GameAssets getAssets() {
        return assets;
    }

    public WeaponSystem getWeaponSystem() {
        return weapons;
    }

    public Inventory getInventory() {
        return player.getInventory();
    }
}
