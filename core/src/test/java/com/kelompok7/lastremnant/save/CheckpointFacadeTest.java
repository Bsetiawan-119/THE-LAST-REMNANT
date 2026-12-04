package com.kelompok7.lastremnant.save;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.kelompok7.lastremnant.combat.Knife;
import com.kelompok7.lastremnant.combat.Pistol;
import com.kelompok7.lastremnant.combat.RangedWeapon;
import com.kelompok7.lastremnant.entity.Direction;
import com.kelompok7.lastremnant.entity.Player;
import com.kelompok7.lastremnant.memory.Amulet;
import com.kelompok7.lastremnant.memory.Journal;
import com.kelompok7.lastremnant.memory.JournalEntry;
import com.kelompok7.lastremnant.memory.MemoryDevice;
import com.kelompok7.lastremnant.story.StoryManager;
import java.util.EnumMap;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;

public class CheckpointFacadeTest {
    static final class MemoryStore implements SaveStore {
        final Map<SaveSlot, SaveData> slots = new EnumMap<>(SaveSlot.class);
        boolean failWrites;

        @Override public void save(SaveSlot slot, SaveData data) {
            if (failWrites) throw new RuntimeException("disk penuh");
            slots.put(slot, data);
        }
        @Override public SaveData load(SaveSlot slot) { return slots.get(slot); }
        @Override public boolean exists(SaveSlot slot) { return slots.containsKey(slot); }
        @Override public void delete(SaveSlot slot) { slots.remove(slot); }
    }

    private static final String STAGE1 = "maps/kota_kepompong.tmx";
    private static final String STAGE2 = "maps/perpustakaan_arsip.tmx";

    private MemoryStore store;
    private StoryManager story;
    private Journal journal;
    private MemoryDevice device;
    private Player player;
    private CheckpointFacade facade;

    @Before
    public void setUp() {
        store = new MemoryStore();
        story = new StoryManager();
        journal = new Journal();
        device = new MemoryDevice(journal);
        player = new Player(100, 50, null);
        facade = new CheckpointFacade(store, story, device, journal, player, null);
    }

    private CheckpointFacade freshScreen() {
        story = new StoryManager();
        journal = new Journal();
        device = new MemoryDevice(journal);
        player = new Player(10, 10, null);
        return new CheckpointFacade(store, story, device, journal, player, null);
    }

    private void makeProgress() {
        story.setFlag("bangun_done");
        story.setFlag("scanned_radio");
        story.setObjective("Masuk ke ruang rahasia dan nyalakan TV.");
        device.activate();
        device.restoreScanned("radio");
        journal.addEntry(new JournalEntry("echo_radio", JournalEntry.Category.ECHO, "Radio", "Lagu lama"));
        device.collectAmulet(Amulet.KENANG);
        player.getInventory().pickup(new Pistol(3, 12));
    }

    @Test
    public void masukStageMenyimpanCheckpointOtomatis() {
        assertFalse(store.hasAnySave());
        SaveData data = facade.autoSaveStageStart(STAGE1);
        assertSame(data, store.load(SaveSlot.AUTO));
        assertTrue(data.stageStart);
        assertEquals(STAGE1, data.mapPath);
    }

    @Test
    public void lanjutStageMembawaProgresKePetaBaru() {
        makeProgress();
        SaveData next = facade.saveForNextStage(STAGE2);

        assertEquals(STAGE2, store.load(SaveSlot.AUTO).mapPath);
        assertEquals("tujuan stage lama dikosongkan", "", next.objective);

        CheckpointFacade stage2 = freshScreen();
        stage2.restore(next);
        assertTrue(story.hasFlag("bangun_done"));
        assertTrue(device.isActive());
        assertTrue(device.hasScanned("radio"));
        assertTrue(device.hasAmulet(Amulet.KENANG));
        assertTrue(journal.contains("echo_radio"));
        assertEquals("pistol ikut terbawa", Pistol.ID, player.getInventory().getActive().getId());
        RangedWeapon pistol = (RangedWeapon) player.getInventory().getActive();
        assertEquals(3, pistol.getLoaded());
        assertEquals(12, pistol.getReserve());
    }

    @Test
    public void matiKembaliKeAwalStageBukanAwalGame() {
        story.setFlag("bangun_done");
        facade.autoSaveStageStart(STAGE1);
        story.setFlag("tv_watched");
        player.setPosition(400, 300);

        SaveData point = facade.loadRespawnPoint();
        CheckpointFacade respawned = freshScreen();
        respawned.restore(point);

        assertEquals(STAGE1, point.mapPath);
        assertTrue("progres sebelum stage tetap ada", story.hasFlag("bangun_done"));
        assertFalse("progres setelah checkpoint hilang", story.hasFlag("tv_watched"));
        assertEquals("posisi = titik spawn peta, bukan posisi mati", 10f, player.getX(), 0.001f);
    }

    @Test
    public void simpanManualMenyimpanPosisi() {
        makeProgress();
        player.setPosition(220, 140);
        player.setFacing(Direction.LEFT);
        assertTrue(facade.manualSave(STAGE1));

        SaveData data = store.load(SaveSlot.MANUAL);
        assertFalse(data.stageStart);
        CheckpointFacade loaded = freshScreen();
        loaded.restore(data);
        assertEquals(220f, player.getX(), 0.001f);
        assertEquals(140f, player.getY(), 0.001f);
        assertEquals(Direction.LEFT, player.getFacing());
        assertEquals("Masuk ke ruang rahasia dan nyalakan TV.", story.getObjective());
    }

    @Test
    public void lanjutkanMemilihSimpananTerbaru() {
        SaveData auto = facade.autoSaveStageStart(STAGE1);
        facade.manualSave(STAGE1);
        SaveData manual = store.load(SaveSlot.MANUAL);
        auto.savedAt = 1;
        manual.savedAt = 2;
        assertSame(manual, store.loadLatest());
        auto.savedAt = 3;
        assertSame(auto, store.loadLatest());
    }

    @Test
    public void restoreTidakMenggandakanJurnal() {
        makeProgress();
        int before = journal.size();
        SaveData data = facade.saveForNextStage(STAGE2);
        CheckpointFacade next = freshScreen();
        next.restore(data);
        assertEquals(before, journal.size());
        assertEquals(0, journal.getUnreadCount());
    }

    @Test
    public void gagalMenulisTidakMembuatGameCrash() {
        store.failWrites = true;
        assertFalse(facade.manualSave(STAGE1));
        assertNotNull(facade.saveForNextStage(STAGE2));
        assertNull(facade.loadRespawnPoint());
    }

    @Test
    public void restoreNullTidakMengubahApaPun() {
        facade.restore(null);
        assertEquals(0, story.getFlagCount());
        assertEquals(Knife.ID, player.getInventory().getActive().getId());
    }

    // [W5 Iqbal] senjata perpustakaan & rompi ikut ke Stage 3
    @Test
    public void senjataBaruDanRompiIkutKeStageBerikutnya() {
        player.getInventory().pickup(new com.kelompok7.lastremnant.combat.Crowbar());
        player.getInventory().pickup(new com.kelompok7.lastremnant.combat.Shotgun(1, 4));
        player.getHealth().addArmor(3);
        player.getHealth().damage(1);
        SaveData next = facade.saveForNextStage("maps/jantung_kalpataru.tmx");
        assertEquals(2, next.armor);

        CheckpointFacade stage3 = freshScreen();
        stage3.restore(next);
        assertTrue(player.getInventory().has(com.kelompok7.lastremnant.combat.Crowbar.ID));
        assertEquals(com.kelompok7.lastremnant.combat.Shotgun.ID, player.getInventory().getActive().getId());
        RangedWeapon shotgun = (RangedWeapon) player.getInventory().getActive();
        assertEquals(1, shotgun.getLoaded());
        assertEquals(4, shotgun.getReserve());
        assertEquals("rompi tersisa 2", 2, player.getHealth().getArmor());
    }
}
