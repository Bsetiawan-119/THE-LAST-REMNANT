package com.kelompok7.lastremnant.world;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.kelompok7.lastremnant.dialogue.Dialogue;
import com.kelompok7.lastremnant.entity.Direction;
import com.kelompok7.lastremnant.entity.InteractionContext;
import com.kelompok7.lastremnant.entity.Player;
import com.kelompok7.lastremnant.memory.Journal;
import com.kelompok7.lastremnant.memory.JournalEntry;
import com.kelompok7.lastremnant.memory.MemoryDevice;
import com.kelompok7.lastremnant.memory.MemoryEcho;
import com.kelompok7.lastremnant.puzzle.DialLock;
import com.kelompok7.lastremnant.puzzle.PuzzleBox;
import com.kelompok7.lastremnant.story.StoryManager;
import org.junit.Before;
import org.junit.Test;

public class LibraryObjectsTest {
    private StoryManager story;
    private Player player;
    private FakeContext ctx;

    private class FakeContext implements InteractionContext {
        String lastDialogueId;
        Dialogue lastDialogue;
        String lastTrigger;
        PuzzleBox openedPuzzle;
        int teleports;

        @Override public Player getPlayer() { return player; }
        @Override public StoryManager getStory() { return story; }
        @Override public MemoryDevice getMemoryDevice() { return new MemoryDevice(new Journal()); }
        @Override public void onEchoScanned(MemoryEcho echo, JournalEntry entry) { }

        @Override
        public void startDialogue(String dialogueId, Runnable onFinished) {
            lastDialogueId = dialogueId;
            if (onFinished != null) onFinished.run();
        }

        @Override
        public void startDialogue(Dialogue dialogue, Runnable onFinished) {
            lastDialogue = dialogue;
        }

        @Override
        public void teleportPlayer(float x, float y, Direction facing) {
            teleports++;
            player.setPosition(x, y);
        }

        @Override
        public void openPuzzle(PuzzleBox box) {
            openedPuzzle = box;
        }

        @Override
        public void onWarpTrigger(String trigger, float x, float y) {
            lastTrigger = trigger;
        }
    }

    @Before
    public void setUp() {
        story = new StoryManager();
        player = new Player(100, 50, new CollisionSystem(new Array<>(), new Rectangle(0, 0, 4000, 4000)));
        ctx = new FakeContext();
    }

    @Test
    public void pintuTerkunciTidakMemindahkanPemain() {
        Warp door = lockedDoor();
        assertTrue(door.isLocked());
        assertEquals("Pintu II - Ruang Koran (terkunci)", door.getInteractLabel(ctx));
        door.interact(ctx);
        assertEquals(0, ctx.teleports);
        assertEquals("terkunci_key_perunggu", ctx.lastDialogue.getId());
    }

    @Test
    public void pintuTerbukaSetelahKunciDidapat() {
        Warp door = lockedDoor();
        story.setFlag("key_perunggu");
        assertFalse(door.isLocked());
        assertEquals("Masuk II - Ruang Koran", door.getInteractLabel(ctx));
        door.interact(ctx);
        assertEquals(1, ctx.teleports);
        assertEquals(500, player.getX(), 0.001f);
        assertNull("pintu masuk tidak memicu gelombang", ctx.lastTrigger);
    }

    @Test
    public void keluarRuanganMemicuGelombang() {
        World.Spawn exit = spawn("warp", "keluar_1", 900, 10, 32, 8, "target", "luar", "trigger", "wave");
        World.Spawn outside = spawn("marker", "luar", 100, 400, 16, 16, "facing", "down");
        Warp w = Warp.fromSpawn(exit, name -> "luar".equals(name) ? outside : null, story);
        w.interact(ctx);
        assertEquals(1, ctx.teleports);
        assertEquals("wave", ctx.lastTrigger);
    }

    @Test
    public void warpLamaTanpaFlagTetapBerfungsi() {
        Warp w = new Warp(new Rectangle(0, 0, 16, 12), "Masuk", 300, 320, Direction.UP);
        assertFalse(w.isLocked());
        w.interact(ctx);
        assertEquals(1, ctx.teleports);
    }

    @Test
    public void tekaTekiYangSudahSelesaiTidakDiulang() {
        InspectPoint laci = new InspectPoint(new Rectangle(0, 0, 64, 8), "s2_r1_laci", "Buka laci katalog",
                null, null, "key_perunggu", "Laci sudah terbuka.", story);
        laci.interact(ctx);
        assertEquals("s2_r1_laci", ctx.lastDialogueId);

        story.setFlag("key_perunggu");
        ctx.lastDialogueId = null;
        laci.interact(ctx);
        assertTrue(laci.isDone());
        assertNull("dialog teka-teki tidak dibuka lagi", ctx.lastDialogueId);
        assertEquals("selesai_s2_r1_laci", ctx.lastDialogue.getId());
    }

    @Test
    public void kotakMembukaLayarTekaTekiDariPosisiAwal() {
        PuzzleBox box = box();
        box.getLock().rotate(0);
        box.interact(ctx);
        assertSame(box, ctx.openedPuzzle);
        assertEquals(Direction.UP, box.getLock().getDirection(0));
        assertEquals("Periksa kotak berlambang panah", box.getInteractLabel(ctx));
    }

    @Test
    public void kotakYangSudahTerbukaHanyaMenampilkanTeks() {
        PuzzleBox box = box();
        story.setFlag("kotak_r5_terbuka");
        assertTrue(box.isSolved());
        box.interact(ctx);
        assertNull(ctx.openedPuzzle);
        assertEquals("Lihat kotak yang terbuka", box.getInteractLabel(ctx));
        assertEquals("s2_r5_brankas", box.getRewardDialogueId());
    }

    @Test
    public void kotakDariSpawnMembacaJawaban() {
        World.Spawn s = spawn("puzzle", "kotak_panah", 100, 100, 16, 16,
                "answer", "1,3,3", "solvedFlag", "kotak_r5_terbuka", "dialogueId", "s2_r5_brankas");
        PuzzleBox box = PuzzleBox.fromSpawn(s, story, null, null);
        DialLock lock = box.getLock();
        lock.rotate(0);
        for (int i = 0; i < 3; i++) lock.rotate(1);
        for (int i = 0; i < 3; i++) lock.rotate(2);
        assertTrue(lock.isSolved());
        assertEquals("KOTAK BERKUNCI", box.getTitle());
    }

    @Test(expected = IllegalArgumentException.class)
    public void kotakTanpaSolvedFlagDitolak() {
        new PuzzleBox(new Rectangle(0, 0, 16, 16), DialLock.parse("1,3,3"), story, "", null,
                null, null, null, null, null);
    }

    private Warp lockedDoor() {
        World.Spawn door = spawn("warp", "pintu_2", 100, 50, 16, 12, "target", "dalam",
                "label", "Masuk II - Ruang Koran", "requiresFlag", "key_perunggu",
                "lockedText", "Terkunci. Lubang kuncinya berwarna perunggu.",
                "lockedLabel", "Pintu II - Ruang Koran (terkunci)");
        World.Spawn inside = spawn("marker", "dalam", 500, 600, 16, 16, "facing", "up");
        return Warp.fromSpawn(door, name -> "dalam".equals(name) ? inside : null, story);
    }

    private PuzzleBox box() {
        return new PuzzleBox(new Rectangle(0, 0, 16, 16), DialLock.parse("1,3,3"), story, "kotak_r5_terbuka",
                "s2_r5_brankas", "Periksa kotak berlambang panah", null, null, null, null);
    }

    private static World.Spawn spawn(String kind, String name, float x, float y, float w, float h, String... kv) {
        MapProperties p = new MapProperties();
        p.put("kind", kind);
        for (int i = 0; i + 1 < kv.length; i += 2) p.put(kv[i], kv[i + 1]);
        return new World.Spawn(kind, name, x, y, w, h, p);
    }
}
