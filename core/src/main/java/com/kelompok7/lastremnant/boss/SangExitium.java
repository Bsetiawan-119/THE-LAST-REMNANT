package com.kelompok7.lastremnant.boss;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.kelompok7.lastremnant.combat.Attack;
import com.kelompok7.lastremnant.combat.Damageable;
import com.kelompok7.lastremnant.dialogue.FlagQuery;
import com.kelompok7.lastremnant.entity.CharacterSprites;
import com.kelompok7.lastremnant.entity.Direction;
import com.kelompok7.lastremnant.entity.Entity;
import com.kelompok7.lastremnant.entity.Player;
import com.kelompok7.lastremnant.world.CollisionSystem;

public class SangExitium extends Entity implements Damageable {

    public static final String FLAG_AWAKE = "exitium_bicara";
    public static final String FLAG_PHASE2 = "exitium_fase2";
    public static final String FLAG_PHASE3 = "exitium_fase3";
    public static final String FLAG_MASK = "kruk_terungkap";

    public static final int CORE_HP = 12;
    public static final int SMALL_HP = 5;
    public static final float SPIKE_INTERVAL_1 = 1.9f;
    public static final float SPIKE_INTERVAL_2 = 3.2f;
    public static final float IDLE_TIME = 3.0f;
    public static final float SING_TIME = 3.4f;
    public static final float STUN_TIME = 1.8f;
    public static final float SMALL_SPEED = 56f;
    public static final float CONTACT_INTERVAL = 1.0f;
    public static final int MINIONS_PER_SONG = 2;
    public static final float LIGHT_HOLD = 0.3f;

    public enum Phase {
        DORMANT("") {
            @Override void update(SangExitium b, float dt) {
                if (b.flags.hasFlag(FLAG_AWAKE)) b.change(b.startPhase());
            }
        },
        // iwan: [PUZZLE] boss fase 1: kebal, akar muncul di bawah MC; hancurkan 4 kepompong daya untuk lanjut
        KENANG("Fase 1: Kenang") {
            @Override void enter(SangExitium b) {
                b.spikeTimer = 1.4f;
                b.listener.onBossHint("Hancurkan 4 kepompong pemberi daya di sekeliling arena!");
            }

            @Override void update(SangExitium b, float dt) {
                b.tickSpikes(dt, SPIKE_INTERVAL_1);
                if (b.aliveCocoons() == 0) b.change(SESAL);
            }

            @Override void hit(SangExitium b, int amount, Attack a) {
                b.listener.onBossHint("Sang Exitium kebal. Kepompong daya masih menyala.");
            }
        },
        // iwan: [PUZZLE] boss fase 2: diam dan bernyanyi bergantian; inti hanya bisa ditembak saat bernyanyi
        SESAL("Fase 2: Sesal") {
            @Override void enter(SangExitium b) {
                b.singing = false;
                b.timer = IDLE_TIME;
                b.spikeTimer = 2.0f;
                b.listener.setBossSinging(false);
                b.listener.onBossHint("Tunggu ia bernyanyi. Saat itu intinya terbuka: tembak!");
            }

            @Override void update(SangExitium b, float dt) {
                b.timer -= dt;
                if (!b.singing) b.tickSpikes(dt, SPIKE_INTERVAL_2);
                if (b.timer > 0f) return;
                b.singing = !b.singing;
                b.timer = b.singing ? SING_TIME : IDLE_TIME;
                b.listener.setBossSinging(b.singing);
                if (b.singing) b.listener.spawnMinions(MINIONS_PER_SONG);
            }

            @Override void hit(SangExitium b, int amount, Attack a) {
                if (!b.singing) {
                    b.listener.onBossHint("Intinya tertutup.");
                    return;
                }
                b.coreHp = Math.max(0, b.coreHp - amount);
                b.flash = 0.15f;
                if (!b.maskBroken) {
                    b.maskBroken = true;
                    b.listener.onBossMaskBroken(b);
                }
                if (b.coreHp == 0) {
                    b.singing = false;
                    b.listener.setBossSinging(false);
                    b.change(RINDU);
                }
            }
        },
        // iwan: [PUZZLE] boss fase 3: wujud kecil mengejar; bekukan dengan senter lalu tusuk pisau 5x
        RINDU("Fase 3: Rindu") {
            @Override void enter(SangExitium b) {
                b.singing = false;
                b.stun = 0f;
                b.smallHp = SMALL_HP;
                b.listener.onBossHint("Sorot dengan senter [tahan L] untuk membekukannya, lalu tusuk dengan pisau!");
            }

            @Override void update(SangExitium b, float dt) {
                b.contactCooldown = Math.max(0f, b.contactCooldown - dt);
                if (b.stun > 0f) {
                    b.stun = Math.max(0f, b.stun - dt);
                    b.moving = false;
                    return;
                }
                b.chase(dt);
                if (b.contactCooldown <= 0f && b.hitbox.overlaps(b.player.getHitbox())) {
                    b.player.getHealth().damage(1);
                    b.contactCooldown = CONTACT_INTERVAL;
                }
            }

            @Override void hit(SangExitium b, int amount, Attack a) {
                if (a != null && a.getKind() == Attack.Kind.PROJECTILE) {
                    b.listener.onBossHint("Peluru menembus bayangannya. Sorot dengan senter [tahan L]!");
                    return;
                }
                if (b.stun <= 0f) {
                    b.listener.onBossHint("Terlalu cepat! Bekukan dulu dengan cahaya senter.");
                    return;
                }
                b.smallHp = Math.max(0, b.smallHp - 1);
                b.flash = 0.15f;
                if (b.smallHp == 0) b.change(DEFEATED);
            }
        },
        DEFEATED("") {
            @Override void enter(SangExitium b) {
                b.listener.setBossSinging(false);
                b.listener.onBossDefeated(b);
            }
        };

        private final String title;

        Phase(String title) {
            this.title = title;
        }

        public String getTitle() {
            return title;
        }

        void enter(SangExitium b) {
        }

        void update(SangExitium b, float dt) {
        }

        void hit(SangExitium b, int amount, Attack a) {
        }
    }

    private final Player player;
    private final CollisionSystem collision;
    private final FlagQuery flags;
    private final BossListener listener;
    private final Array<PowerCocoon> cocoons;
    private final BossArt art;
    private final float homeX;
    private final float homeY;
    private final Rectangle hurtbox = new Rectangle();

    private Phase phase = Phase.DORMANT;
    private float timer;
    private float spikeTimer;
    private float stun;
    private float contactCooldown;
    private float flash;
    private float animTime;
    private int coreHp = CORE_HP;
    private int smallHp = SMALL_HP;
    private boolean singing;
    private boolean maskBroken;
    private boolean moving;
    private Direction facing = Direction.DOWN;

    public SangExitium(float x, float y, Player player, CollisionSystem collision, FlagQuery flags,
                       BossListener listener, Array<PowerCocoon> cocoons, BossArt art) {
        super(x, y, 10f, 8f);
        if (player == null || flags == null || listener == null) throw new IllegalArgumentException("boss butuh player, flags, listener");
        this.player = player;
        this.collision = collision;
        this.flags = flags;
        this.listener = listener;
        this.cocoons = cocoons == null ? new Array<>() : cocoons;
        this.art = art;
        this.homeX = x;
        this.homeY = y;
        this.maskBroken = flags.hasFlag(FLAG_MASK);
    }

    // iwan: [CHECKPOINT] saat hidup lagi, boss lanjut dari fase yang tersimpan di flag checkpoint
    Phase startPhase() {
        if (flags.hasFlag(FLAG_PHASE3)) return Phase.RINDU;
        if (flags.hasFlag(FLAG_PHASE2)) {
            for (PowerCocoon c : cocoons) c.destroy();
            return Phase.SESAL;
        }
        return Phase.KENANG;
    }

    void change(Phase next) {
        phase = next;
        next.enter(this);
        if (next != Phase.DEFEATED) listener.onBossPhaseChanged(this, next);
    }

    private void tickSpikes(float dt, float interval) {
        spikeTimer -= dt;
        if (spikeTimer > 0f) return;
        spikeTimer = interval;
        listener.spawnRootSpike(player.getX(), player.getY());
    }

    private void chase(float dt) {
        float dx = player.getX() - position.x;
        float dy = player.getY() - position.y;
        float len = Vector2.len(dx, dy);
        if (len < 0.5f) {
            moving = false;
            return;
        }
        float step = Math.min(1f, SMALL_SPEED * dt / len);
        if (collision != null) {
            collision.move(hitbox, dx * step, dy * step, this);
            syncPositionFromHitbox();
        } else {
            setPosition(position.x + dx * step, position.y + dy * step);
        }
        facing = Direction.fromVector(dx, dy, facing);
        moving = true;
    }

    int aliveCocoons() {
        int n = 0;
        for (PowerCocoon c : cocoons) if (c.isAlive()) n++;
        return n;
    }

    @Override
    public void update(float delta) {
        if (delta <= 0f || !player.getHealth().isAlive()) return;
        flash = Math.max(0f, flash - delta);
        animTime += delta;
        phase.update(this, delta);
    }

    // iwan: [PUZZLE] dipanggil saat sorot senter mengenai boss fase 3: boss membeku
    public boolean illuminate() {
        if (phase != Phase.RINDU) return false;
        if (stun <= 0f) {
            stun = STUN_TIME;
            flash = 0.12f;
            return true;
        }
        stun = Math.max(stun, LIGHT_HOLD);
        return false;
    }

    @Override
    public void render(SpriteBatch batch) {
        if (phase == Phase.RINDU) {
            renderSmall(batch);
        } else {
            renderBig(batch);
        }
        batch.setColor(1f, 1f, 1f, 1f);
    }

    private void renderSmall(SpriteBatch batch) {
        if (art == null || art.small == null) return;
        CharacterSprites sheet = flash > 0f && art.smallHit != null ? art.smallHit : art.small;
        if (stun > 0f) batch.setColor(0.6f, 0.8f, 1f, 1f);
        TextureRegion f = sheet.frame(facing, moving, animTime);
        batch.draw(f, Math.round(getX() - f.getRegionWidth() / 2f), Math.round(getY()));
    }

    private void renderBig(SpriteBatch batch) {
        if (art == null || art.big == null) return;
        int beat = ((int) (animTime * 2.2f)) % 2;
        float dx = Math.round(homeX - BossArt.FRAME / 2f);
        float dy = Math.round(homeY - 6f);
        if (phase == Phase.DEFEATED) {
            batch.draw(art.big[BossArt.FALLEN], dx, dy);
            return;
        }
        if (flash > 0f) {
            batch.draw(art.big[BossArt.HIT], dx, dy);
            return;
        }
        if (maskBroken) {
            batch.draw(art.big[BossArt.MASK_A + beat], dx, dy);
            if (!singing) {
                batch.draw(art.chestClosed[beat], dx + BossArt.CHEST_X,
                        dy + BossArt.FRAME - BossArt.CHEST_TOP - BossArt.CHEST_H);
            }
        } else {
            batch.draw(art.big[(singing ? BossArt.SING_A : BossArt.IDLE_A) + beat], dx, dy);
        }
        if (singing) renderNotes(batch, dx, dy);
    }

    private void renderNotes(SpriteBatch batch, float dx, float dy) {
        if (art.notes == null || art.notes.length == 0) return;
        for (int i = 0; i < 4; i++) {
            float t = (animTime * 0.6f + i * 0.25f) % 1f;
            float side = i % 2 == 0 ? -1f : 1f;
            float nx = dx + BossArt.FRAME / 2f + side * (18f + 14f * t) + MathUtils.sin(animTime * 3f + i) * 4f;
            float ny = dy + 52f + t * 40f;
            batch.setColor(1f, 1f, 1f, 1f - t);
            batch.draw(art.notes[(i + (int) (animTime * 4f)) % art.notes.length], Math.round(nx), Math.round(ny));
        }
        batch.setColor(1f, 1f, 1f, 1f);
    }

    @Override
    public Rectangle getHurtbox() {
        if (phase == Phase.RINDU) return hurtbox.set(getX() - 6f, getY(), 12f, 18f);
        return hurtbox.set(homeX - 22f, homeY + 8f, 44f, 60f);
    }

    @Override
    public float getDepth() {
        return phase == Phase.RINDU ? position.y : homeY;
    }

    @Override
    public boolean isAlive() {
        return phase != Phase.DEFEATED;
    }

    @Override
    public void takeDamage(int amount, Attack source) {
        if (amount <= 0) return;
        phase.hit(this, amount, source);
    }

    public float getProgress() {
        switch (phase) {
            case KENANG: return cocoons.size == 0 ? 1f : aliveCocoons() / (float) cocoons.size;
            case SESAL: return coreHp / (float) CORE_HP;
            case RINDU: return smallHp / (float) SMALL_HP;
            default: return phase == Phase.DEFEATED ? 0f : 1f;
        }
    }

    public Phase getPhase() {
        return phase;
    }

    public boolean isSinging() {
        return singing;
    }

    public boolean isMaskBroken() {
        return maskBroken;
    }

    public boolean isStunned() {
        return stun > 0f;
    }

    public int getCoreHp() {
        return coreHp;
    }

    public int getSmallHp() {
        return smallHp;
    }

    public void forceTimer(float t) {
        timer = t;
    }
}
