package com.kelompok7.lastremnant.world;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.XmlReader;
import com.kelompok7.lastremnant.combat.WeaponFactory;
import com.kelompok7.lastremnant.dialogue.DialogueRepository;
import com.kelompok7.lastremnant.util.Constants;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import org.junit.BeforeClass;
import org.junit.Test;

public class Stage3MapIntegrityTest {

    private static final String MAP = "maps/jantung_kalpataru.tmx";
    private static Path assets;
    private static XmlReader.Element root;
    private static final Array<Rectangle> solids = new Array<>();
    private static final Map<String, Integer> kinds = new HashMap<>();
    private static final Array<XmlReader.Element> objects = new Array<>();

    @BeforeClass
    public static void load() throws IOException {
        for (String c : new String[]{"../assets", "assets", "."}) {
            if (Files.exists(Paths.get(c).resolve(MAP))) assets = Paths.get(c);
        }
        root = new XmlReader().parse(new String(Files.readAllBytes(assets.resolve(MAP)), StandardCharsets.UTF_8));
        for (XmlReader.Element g : root.getChildrenByName("objectgroup")) {
            for (XmlReader.Element o : g.getChildrenByName("object")) {
                if ("collision".equals(g.get("name"))) {
                    solids.add(new Rectangle(o.getFloatAttribute("x"), o.getFloatAttribute("y"),
                            o.getFloatAttribute("width"), o.getFloatAttribute("height")));
                } else {
                    objects.add(o);
                    kinds.merge(prop(o, "kind"), 1, Integer::sum);
                }
            }
        }
    }

    private static String prop(XmlReader.Element o, String name) {
        XmlReader.Element ps = o.getChildByName("properties");
        if (ps == null) return "";
        for (XmlReader.Element p : ps.getChildrenByName("property")) if (name.equals(p.get("name"))) return p.get("value");
        return "";
    }

    @Test
    public void isiArenaLengkap() {
        assertEquals(Integer.valueOf(1), kinds.get("player"));
        assertEquals(Integer.valueOf(1), kinds.get("boss"));
        assertEquals(Integer.valueOf(4), kinds.get("power"));
        assertTrue(kinds.getOrDefault("spawn", 0) >= 4);
        assertTrue(kinds.getOrDefault("weapon", 0) >= 2);
    }

    @Test
    public void asetDanDialogAda() throws IOException {
        String img = root.getChildByName("tileset").getChildByName("image").get("source");
        assertTrue(Files.exists(assets.resolve("maps").resolve(img)));
        for (String s : new String[]{"exitium", "exitium_kecil", "exitium_kecil_hit", "obj_cocoon", "fx_root", "fx_warning",
                "fx_note", "fx_cotton", "fx_light_cone", "wpn_flashlight_held", "obj_cocoon_z01", "obj_cocoon_z02"}) {
            assertTrue("sprite " + s, Files.exists(assets.resolve("sprites/" + s + ".png")));
        }
        DialogueRepository d = DialogueRepository.fromJson(new String(
                Files.readAllBytes(assets.resolve("data/dialogues.json")), StandardCharsets.UTF_8));
        for (String id : new String[]{"s3_exitium", "s3_kruk", "s3_senter", "s3_mimpi", "s3_kebenaran"}) assertTrue(id, d.has(id));
    }

    @Test
    public void dekorMemakaiGambarYangAda() {
        for (XmlReader.Element o : objects) {
            if (!"decor".equals(prop(o, "kind"))) continue;
            assertTrue(o.get("name"), Files.exists(assets.resolve("sprites/" + prop(o, "img") + ".png")));
        }
    }

    @Test
    public void titikBerdiriTidakDiTembok() {
        int t = Constants.TILE_SIZE;
        for (XmlReader.Element o : objects) {
            String k = prop(o, "kind");
            if (!k.equals("player") && !k.equals("spawn") && !k.equals("weapon") && !k.equals("power")) continue;
            float cx = o.getFloatAttribute("x") + o.getFloatAttribute("width") / 2f;
            float fy = o.getFloatAttribute("y") + o.getFloatAttribute("height") - 1f;
            Rectangle cell = new Rectangle((int) (cx / t) * t + 3, (int) (fy / t) * t + 3, t - 6, t - 6);
            for (Rectangle s : solids) assertFalse(o.get("name") + " di dalam tembok", s.overlaps(cell));
            if (k.equals("weapon")) assertTrue(WeaponFactory.isKnown(prop(o, "weaponId")));
        }
    }
}
