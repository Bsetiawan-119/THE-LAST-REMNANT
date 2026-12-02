package com.kelompok7.lastremnant.boss;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.kelompok7.lastremnant.combat.Attack;
import com.kelompok7.lastremnant.entity.Direction;
import com.kelompok7.lastremnant.entity.Player;
import com.kelompok7.lastremnant.world.CollisionSystem;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.Before;
import org.junit.Test;

public class SangExitiumTest {

    private static final float DT = 1f / 30f;

    private final Set<String> flags = new HashSet<>();
    private final List<String> events = new ArrayList<>();
    private Player player;
    private Array<PowerCocoon> cocoons;
    private SangExitium boss;
    private final List<Float> spikeXs = new ArrayList<>();
    private int spikes;
    private int minions;
    private final Attack shot = Attack.projectile("pistol", 2, Direction.UP, new Rectangle(0, 0, 2, 2), 200, 100);
    private final Attack knife = Attack.melee("knife", 1, Direction.UP, new Rectangle(0, 0, 10, 10));

    private final BossListener listener = new BossListener() {
        @Override public void onBossPhaseChanged(SangExitium b, SangExitium.Phase phase) { events.add("phase:" + phase); }
        @Override public void onBossMaskBroken(SangExitium b) { events.add("mask"); }
        @Override public void onBossDefeated(SangExitium b) { events.add("defeated"); }
        @Override public void spawnRootSpike(float x, float y) { spikes++; spikeXs.add(x); }
        @Override public void spawnMinions(int count) { minions += count; }
        @Override public void setBossSinging(boolean singing) { events.add("sing:" + singing); }
        @Override public void onBossHint(String text) { }
    };

    @Before
    public void setUp() {
        player = new Player(320, 100, new CollisionSystem(new Array<>(), new Rectangle(0, 0, 640, 480)));
        cocoons = new Array<>();
        for (int i = 0; i < 4; i++) cocoons.add(new PowerCocoon(100 + i * 100, 300, null));
        boss = new SangExitium(320, 340, player, null, flags::contains, listener, cocoons, null);
    }

    private void tick(int frames) {
        for (int i = 0; i < frames; i++) boss.update(DT);
    }

    private void toPhase2() {
        flags.add(SangExitium.FLAG_AWAKE);
        tick(1);
        for (PowerCocoon c : cocoons) {
            c.takeDamage(2, shot);
            c.takeDamage(1, knife);
        }
        tick(1);
    }

    @Test
    public void diamSampaiDialogSelesai() {
        tick(60);
        assertEquals(SangExitium.Phase.DORMANT, boss.getPhase());
        flags.add(SangExitium.FLAG_AWAKE);
        tick(1);
        assertEquals(SangExitium.Phase.KENANG, boss.getPhase());
    }

    @Test
    public void fase1KebalDanAkarMuncul() {
        flags.add(SangExitium.FLAG_AWAKE);
        tick(300);
        assertTrue(spikes >= 4);
        boss.takeDamage(2, shot);
        assertEquals(1f, boss.getProgress(), 0.001f);
        assertEquals(SangExitium.Phase.KENANG, boss.getPhase());
    }

    @Test
    public void kenangMenjadwalkanAkarKeduaDiPosisiPemainTerbaru() {
        flags.add(SangExitium.FLAG_AWAKE);
        tick(1);
        for (int i = 0; i < 60 && spikes == 0; i++) tick(1);
        assertEquals(1, spikes);
        assertEquals(320f, spikeXs.get(0), 0.01f);
        player.setPosition(370, 100);
        tick(10);
        assertEquals(1, spikes);
        tick(12);
        assertEquals(2, spikes);
        assertEquals(370f, spikeXs.get(1), 0.01f);
    }

    @Test
    public void sesalButuhSetidaknyaDuaNyanyianUntukMenghabiskanInti() {
        toPhase2();
        for (int i = 0; i < 200 && !boss.isSinging(); i++) tick(1);
        assertTrue(boss.isSinging());
        boss.takeDamage(SangExitium.CORE_HP, shot);
        assertEquals(SangExitium.Phase.SESAL, boss.getPhase());
        assertEquals(6, boss.getCoreHp());
        assertFalse(boss.isSinging());
        boss.takeDamage(2, shot);
        assertEquals(6, boss.getCoreHp());
        for (int i = 0; i < 200 && !boss.isSinging(); i++) tick(1);
        assertTrue(boss.isSinging());
        assertEquals(2 * SangExitium.MINIONS_PER_SONG, minions);
        for (int i = 0; i < 3; i++) boss.takeDamage(2, shot);
        assertEquals(SangExitium.Phase.RINDU, boss.getPhase());
    }

    @Test
    public void faseRinduMemakaiAkarSetelahJedaDanBerhentiSaatKalah() {
        flags.addAll(Arrays.asList(SangExitium.FLAG_AWAKE, SangExitium.FLAG_PHASE3));
        tick(1);
        player.setPosition(580, 30);
        tick(100);
        assertEquals(0, spikes);
        tick(37);
        assertEquals(1, spikes);
        assertTrue(boss.illuminate());
        for (int i = 0; i < SangExitium.SMALL_HP; i++) boss.takeDamage(1, knife);
        tick(160);
        assertEquals(1, spikes);
    }

    @Test
    public void kepompongHancurMasukFase2() {
        toPhase2();
        assertEquals(SangExitium.Phase.SESAL, boss.getPhase());
    }

    @Test
    public void intiHanyaTerbukaSaatBernyanyi() {
        toPhase2();
        boss.takeDamage(2, shot);
        assertEquals(SangExitium.CORE_HP, boss.getCoreHp());
        for (int i = 0; i < 200 && !boss.isSinging(); i++) tick(1);
        assertTrue(boss.isSinging());
        assertEquals(SangExitium.MINIONS_PER_SONG, minions);
        boss.takeDamage(2, shot);
        assertEquals(SangExitium.CORE_HP - 2, boss.getCoreHp());
        assertTrue(boss.isMaskBroken());
        assertTrue(events.contains("mask"));
    }

    @Test
    public void fase3BekukanLaluTusuk() {
        toPhase2();
        int guard = 0;
        while (boss.getPhase() == SangExitium.Phase.SESAL && guard++ < 3000) {
            if (boss.isSinging()) boss.takeDamage(2, shot);
            tick(1);
        }
        assertEquals(SangExitium.Phase.RINDU, boss.getPhase());
        boss.takeDamage(1, knife);
        assertEquals(SangExitium.SMALL_HP, boss.getSmallHp());
        boss.takeDamage(2, shot);
        assertFalse(boss.isStunned());
        assertTrue(boss.illuminate());
        assertTrue(boss.isStunned());
        for (int i = 0; i < SangExitium.SMALL_HP; i++) boss.takeDamage(1, knife);
        assertEquals(SangExitium.Phase.DEFEATED, boss.getPhase());
        assertFalse(boss.isAlive());
        assertTrue(events.contains("defeated"));
    }

    @Test
    public void respawnMelanjutkanFase2() {
        flags.addAll(Arrays.asList(SangExitium.FLAG_AWAKE, SangExitium.FLAG_PHASE2, SangExitium.FLAG_MASK));
        tick(1);
        assertEquals(SangExitium.Phase.SESAL, boss.getPhase());
        assertTrue(boss.isMaskBroken());
        for (PowerCocoon c : cocoons) assertFalse(c.isAlive());
    }

    @Test
    public void respawnMelanjutkanFase3() {
        flags.addAll(Arrays.asList(SangExitium.FLAG_AWAKE, SangExitium.FLAG_PHASE2, SangExitium.FLAG_PHASE3));
        tick(1);
        assertEquals(SangExitium.Phase.RINDU, boss.getPhase());
        for (PowerCocoon cocoon : cocoons) assertFalse(cocoon.isAlive());
    }
}
