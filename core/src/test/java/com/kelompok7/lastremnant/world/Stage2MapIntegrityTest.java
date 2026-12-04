package com.kelompok7.lastremnant.world;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.XmlReader;
import com.kelompok7.lastremnant.combat.Supply;
import com.kelompok7.lastremnant.combat.WeaponFactory;
import com.kelompok7.lastremnant.dialogue.DialogueRepository;
import com.kelompok7.lastremnant.puzzle.DialLock;
import com.kelompok7.lastremnant.util.Constants;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.BeforeClass;
import org.junit.Test;

public class Stage2MapIntegrityTest {
    private static final String[] KEYS = {"key_perunggu", "key_perak", "key_kuningan", "key_besi", "key_akar"};

    private static final class Obj {
        String name;
        String kind;
        Rectangle rect;
        ObjectMap<String, String> props = new ObjectMap<>();

        int footTileX() {
            return (int) ((rect.x + rect.width / 2f) / Constants.TILE_SIZE);
        }

        int footTileY() {
            return (int) ((rect.y + rect.height - 1f) / Constants.TILE_SIZE);
        }
    }

    private static Path assetsDir;
    private static int width;
    private static int height;
    private static final Array<String> layers = new Array<>();
    private static final Array<Rectangle> solids = new Array<>();
    private static final List<Obj> objects = new ArrayList<>();
    private static final ObjectMap<String, String> mapProps = new ObjectMap<>();
    private static XmlReader.Element root;

    @BeforeClass
    public static void load() throws IOException {
        for (String c : new String[]{"../assets", "assets", "."}) {
            if (Files.exists(Paths.get(c).resolve(Constants.STAGE2_MAP))) {
                assetsDir = Paths.get(c);
                break;
            }
        }
        if (assetsDir == null) throw new IllegalStateException("Peta Stage 2 tidak ditemukan: " + Constants.STAGE2_MAP);
        String xml = new String(Files.readAllBytes(assetsDir.resolve(Constants.STAGE2_MAP)), StandardCharsets.UTF_8);
        root = new XmlReader().parse(xml);
        width = root.getIntAttribute("width");
        height = root.getIntAttribute("height");
        XmlReader.Element mp = root.getChildByName("properties");
        if (mp != null) {
            for (XmlReader.Element p : mp.getChildrenByName("property")) mapProps.put(p.get("name"), p.get("value"));
        }
        for (XmlReader.Element l : root.getChildrenByName("layer")) layers.add(l.get("name"));
        for (XmlReader.Element g : root.getChildrenByName("objectgroup")) {
            layers.add(g.get("name"));
            for (XmlReader.Element o : g.getChildrenByName("object")) {
                Rectangle r = new Rectangle(o.getFloatAttribute("x"), o.getFloatAttribute("y"),
                        o.getFloatAttribute("width", 0f), o.getFloatAttribute("height", 0f));
                if ("collision".equals(g.get("name"))) {
                    solids.add(r);
                    continue;
                }
                Obj obj = new Obj();
                obj.name = o.get("name", "");
                obj.rect = r;
                XmlReader.Element props = o.getChildByName("properties");
                if (props != null) {
                    for (XmlReader.Element p : props.getChildrenByName("property")) {
                        obj.props.put(p.get("name"), p.get("value"));
                    }
                }
                obj.kind = obj.props.get("kind", "");
                objects.add(obj);
            }
        }
    }

    @Test
    public void layerWajibAda() {
        for (String l : new String[]{"ground", "detail", "overhead", "collision", "entities"}) {
            assertTrue("layer hilang: " + l, layers.contains(l, false));
        }
    }

    @Test
    public void tilesetAda() {
        String img = root.getChildByName("tileset").getChildByName("image").get("source");
        assertTrue("tileset tidak ada: " + img, Files.exists(assetsDir.resolve("maps").resolve(img)));
    }

    @Test
    public void propertiPetaUntukIntroDanGelombang() {
        assertEquals("STAGE 2", mapProps.get("stageTitle"));
        assertNotNull("introDialogue", mapProps.get("introDialogue"));
        assertNotNull("objective", mapProps.get("objective"));
        assertTrue("sprite gelombang tidak ada", Files.exists(assetsDir.resolve("sprites/" + mapProps.get("waveEnemy") + ".png")));
        assertEquals(String.valueOf(Constants.WAVE_SIZE), mapProps.get("waveSize"));
        assertEquals("3", mapProps.get("initialWaveSize"));
    }

    @Test
    public void isiLayerTileLengkapDanGidValid() {
        int tilecount = root.getChildByName("tileset").getIntAttribute("tilecount");
        for (XmlReader.Element l : root.getChildrenByName("layer")) {
            String[] cells = l.getChildByName("data").getText().trim().split("\\s*,\\s*");
            assertEquals("jumlah tile layer " + l.get("name"), width * height, cells.length);
            for (String c : cells) {
                int gid = Integer.parseInt(c.trim());
                assertTrue("gid di luar tileset: " + gid, gid >= 0 && gid <= tilecount);
            }
        }
    }

    @Test
    public void asetPerpustakaanAda() {
        for (String s : new String[]{"penghapus", "puzzle_box", "puzzle_box_open"}) {
            assertTrue("sprite tidak ada: " + s, Files.exists(assetsDir.resolve("sprites/" + s + ".png")));
        }
        for (String s : new String[]{"puzzle_panel", "puzzle_dial_sel",
                "puzzle_emblem_kenang", "puzzle_emblem_sesal", "puzzle_emblem_rindu"}) {
            assertTrue("ui tidak ada: " + s, Files.exists(assetsDir.resolve("ui/" + s + ".png")));
        }
        for (String s : new String[]{"dial", "unlock", "rustle"}) {
            assertTrue("sfx tidak ada: " + s, Files.exists(assetsDir.resolve("sfx/" + s + ".wav")));
        }
    }

    @Test
    public void tepatSatuPlayerDanEnamRuangan() {
        int players = 0;
        int rooms = 0;
        for (Obj o : objects) {
            if ("player".equals(o.kind)) players++;
            if ("room".equals(o.kind)) rooms++;
        }
        assertEquals(1, players);
        assertEquals("aula + 6 ruangan", 7, rooms);
    }

    @Test
    public void semuaObjekDiDalamPeta() {
        Rectangle map = new Rectangle(0, 0, width * Constants.TILE_SIZE, height * Constants.TILE_SIZE);
        for (Obj o : objects) {
            Rectangle r = o.rect;
            assertTrue("di luar peta: " + o.name,
                    r.x >= map.x && r.y >= map.y
                            && r.x + r.width <= map.x + map.width
                            && r.y + r.height <= map.y + map.height);
        }
    }

    @Test
    public void propertiObjekValid() throws IOException {
        DialogueRepository dialogues = DialogueRepository.fromJson(new String(
                Files.readAllBytes(assetsDir.resolve("data/dialogues.json")), StandardCharsets.UTF_8));
        assertTrue("dialog pembuka tidak ada", dialogues.has(mapProps.get("introDialogue")));
        Set<String> names = new HashSet<>();
        for (Obj o : objects) {
            assertTrue("nama objek ganda: " + o.name, names.add(o.name));
        }
        for (Obj o : objects) {
            switch (o.kind) {
                case "weapon":
                    assertTrue(o.name + ": weaponId tidak dikenal", WeaponFactory.isKnown(o.props.get("weaponId")));
                    break;
                case "supply":
                    assertTrue(o.name + ": supplyId tidak dikenal", Supply.isKnown(o.props.get("supplyId")));
                    break;
                case "warp":
                    assertNotNull(o.name + ": target warp tidak ada", find(o.props.get("target")));
                    break;
                case "inspect":
                    assertTrue(o.name + ": dialog tidak ada di dialogues.json", dialogues.has(o.props.get("dialogueId")));
                    break;
                case "puzzle":
                    assertNotNull(o.name + ": solvedFlag kosong", o.props.get("solvedFlag"));
                    assertNotNull(o.name + ": jawaban tidak valid", DialLock.parse(o.props.get("answer")));
                    assertTrue(o.name + ": dialog hadiah tidak ada", dialogues.has(o.props.get("dialogueId")));
                    assertTrue("sprite kotak", Files.exists(assetsDir.resolve("sprites/" + o.props.get("sprite") + ".png")));
                    break;
                case "player": case "marker": case "room": case "spawn": case "checkpoint":
                    break;
                default:
                    fail(o.name + ": kind tidak dikenal '" + o.kind + "'");
            }
        }
    }

    // [W5 Iqbal] senjata & perlengkapan perpustakaan: lengkap, dan semuanya bisa dicapai setelah semua kunci
    @Test
    public void senjataDanPerlengkapanPerpustakaanTerjangkau() {
        Set<String> weaponIds = new HashSet<>();
        Set<String> supplyIds = new HashSet<>();
        boolean[][] reach = flood(first("player"), grid(), new HashSet<>(Arrays.asList(KEYS)));
        for (Obj o : objects) {
            if ("weapon".equals(o.kind)) weaponIds.add(o.props.get("weaponId"));
            else if ("supply".equals(o.kind)) supplyIds.add(o.props.get("supplyId"));
            else continue;
            assertReachable(reach, o, o.name);
        }
        for (String id : new String[]{"pistol", "crowbar", "axe", "shotgun"}) {
            assertTrue("senjata " + id + " belum ada di perpustakaan", weaponIds.contains(id));
        }
        for (Supply s : Supply.values()) {
            assertTrue("perlengkapan " + s.getId() + " belum ada di perpustakaan", supplyIds.contains(s.getId()));
        }
    }

    @Test
    public void linggisBisaDiambilSebelumKunciPertama() {
        boolean[][] reach = flood(first("player"), grid(), new HashSet<>());
        assertReachable(reach, find("linggis_aula"), "linggis_aula");
    }

    @Test
    public void jawabanKotakRuangKerjaSesuaiNaskah() {
        DialLock lock = DialLock.parse(find("kotak_panah").props.get("answer"));
        lock.rotate(0);
        for (int i = 0; i < 3; i++) lock.rotate(1);
        for (int i = 0; i < 3; i++) lock.rotate(2);
        assertTrue("kiri 1x, tengah 3x, kanan 3x harus membuka kotak", lock.isSolved());
    }

    @Test
    public void titikBerdiriTidakDiDalamTembok() {
        boolean[][] blocked = grid();
        for (Obj o : objects) {
            switch (o.kind) {
                case "player": case "marker": case "weapon": case "supply": case "spawn": case "checkpoint":
                    assertFalse(o.name + " berada di dalam tembok (tile " + o.footTileX() + "," + o.footTileY() + ")",
                            blocked[o.footTileY()][o.footTileX()]);
                    break;
                default:
                    break;
            }
        }
    }

    @Test
    public void alurEnamRuanganBerurutan() {
        Obj start = first("player");
        String[][] mustReach = {
                {"laci_katalog", "catatan_pustakawan", "pistol_lobi", "keluar_1"},
                {"rak_arsip_koran", "koran_1", "koran_4"},
                {"pemutar_kaset", "label_kaset"},
                {"generator", "coretan_sekring"},
                {"kotak_panah", "catatan_riset", "kartu_nama"},
                {"panel_lift", "jantung_akar"},
        };
        String[] lockedUntilNext = {"rak_arsip_koran", "pemutar_kaset", "generator", "kotak_panah", "panel_lift", null};
        for (int step = 0; step < mustReach.length; step++) {
            Set<String> flags = new HashSet<>(Arrays.asList(KEYS).subList(0, step));
            boolean[][] reach = flood(start, grid(), flags);
            for (String n : mustReach[step]) assertReachable(reach, find(n), n + " (kunci: " + flags + ")");
            if (lockedUntilNext[step] != null) {
                assertFalse(lockedUntilNext[step] + " terbuka terlalu cepat (kunci: " + flags + ")",
                        touches(reach, find(lockedUntilNext[step])));
            }
        }
    }

    @Test
    public void titikGelombangDiAulaDanTerjangkau() {
        boolean[][] reach = flood(first("player"), grid(), new HashSet<>());
        Obj hall = find("aula");
        int n = 0;
        for (Obj o : objects) {
            if (!"spawn".equals(o.kind)) continue;
            n++;
            assertTrue(o.name + " di luar aula", hall.rect.contains(o.rect));
            assertTrue(o.name + " tidak bisa dicapai", reach[o.footTileY()][o.footTileX()]);
        }
        assertTrue("titik gelombang minimal sebanyak WAVE_SIZE", n >= Constants.WAVE_SIZE);
    }

    @Test
    public void setiapRuanganBisaDitinggalkanDanMemicuGelombang() {
        for (int i = 1; i <= 6; i++) {
            Obj exit = find("keluar_" + i);
            assertEquals("keluar_" + i + " harus memicu gelombang", "wave", exit.props.get("trigger"));
            boolean[][] reach = flood(find("ruang" + i + "_dalam"), grid(), new HashSet<>());
            assertReachable(reach, exit, "pintu keluar ruang " + i);
        }
    }

    private static boolean[][] grid() {
        int t = Constants.TILE_SIZE;
        boolean[][] b = new boolean[height][width];
        Rectangle cell = new Rectangle();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                cell.set(x * t + 3, y * t + 3, t - 6, t - 6);
                for (Rectangle r : solids) {
                    if (r.overlaps(cell)) {
                        b[y][x] = true;
                        break;
                    }
                }
            }
        }
        return b;
    }

    private static boolean[][] flood(Obj start, boolean[][] blocked, Set<String> flags) {
        boolean[][] seen = new boolean[height][width];
        ArrayDeque<int[]> q = new ArrayDeque<>();
        push(q, seen, blocked, start.footTileX(), start.footTileY());
        boolean changed = true;
        while (changed) {
            while (!q.isEmpty()) {
                int[] c = q.poll();
                push(q, seen, blocked, c[0] + 1, c[1]);
                push(q, seen, blocked, c[0] - 1, c[1]);
                push(q, seen, blocked, c[0], c[1] + 1);
                push(q, seen, blocked, c[0], c[1] - 1);
            }
            changed = false;
            for (Obj w : objects) {
                if (!"warp".equals(w.kind) || !touches(seen, w)) continue;
                String req = w.props.get("requiresFlag");
                if (req != null && !flags.contains(req)) continue;
                Obj target = find(w.props.get("target"));
                int tx = target.footTileX();
                int ty = target.footTileY();
                if (!seen[ty][tx] && !blocked[ty][tx]) {
                    push(q, seen, blocked, tx, ty);
                    changed = true;
                }
            }
        }
        return seen;
    }

    private static void push(ArrayDeque<int[]> q, boolean[][] seen, boolean[][] blocked, int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= height || seen[y][x] || blocked[y][x]) return;
        seen[y][x] = true;
        q.add(new int[]{x, y});
    }

    private static boolean touches(boolean[][] reach, Obj o) {
        int t = Constants.TILE_SIZE;
        int x0 = (int) (o.rect.x / t) - 1;
        int y0 = (int) (o.rect.y / t) - 1;
        int x1 = (int) ((o.rect.x + Math.max(1f, o.rect.width) - 1f) / t) + 1;
        int y1 = (int) ((o.rect.y + Math.max(1f, o.rect.height) - 1f) / t) + 1;
        for (int y = Math.max(0, y0); y <= Math.min(height - 1, y1); y++) {
            for (int x = Math.max(0, x0); x <= Math.min(width - 1, x1); x++) {
                if (reach[y][x]) return true;
            }
        }
        return false;
    }

    private static void assertReachable(boolean[][] reach, Obj o, String what) {
        assertNotNull("objek tidak ada: " + what, o);
        assertTrue("tidak bisa dicapai: " + what, touches(reach, o));
    }

    private static Obj find(String name) {
        for (Obj o : objects) if (o.name.equals(name)) return o;
        return null;
    }

    private static Obj first(String kind) {
        for (Obj o : objects) if (o.kind.equals(kind)) return o;
        throw new AssertionError("tidak ada objek kind=" + kind);
    }
}
