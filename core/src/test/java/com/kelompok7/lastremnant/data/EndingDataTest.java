package com.kelompok7.lastremnant.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;
import org.junit.Test;

public class EndingDataTest {

    private static Path assets() {
        for (String c : new String[]{"../assets", "assets", "."}) {
            if (Files.exists(Paths.get(c).resolve("data/endings.json"))) return Paths.get(c);
        }
        throw new IllegalStateException("assets tidak ditemukan");
    }

    private static JsonValue read(String file) throws IOException {
        return new JsonReader().parse(new String(Files.readAllBytes(assets().resolve(file)), StandardCharsets.UTF_8));
    }

    @Test
    public void tigaEndingLengkapDenganGambar() throws IOException {
        Set<String> ids = new HashSet<>();
        for (JsonValue e = read("data/endings.json").get("endings").child; e != null; e = e.next) {
            ids.add(e.getString("id"));
            assertTrue("gambar ending " + e.getString("id"), imageExists(e.getString("image")));
            assertTrue(e.get("lines").size > 0);
            for (JsonValue l = e.get("lines").child; l != null; l = l.next) {
                assertTrue(l.size == 2 || l.size == 3);
                if (l.size == 3) assertTrue("adegan " + l.getString(2), imageExists(l.getString(2).split("\\+")[0]));
            }
            JsonValue ps = e.get("portraits");
            if (ps != null) {
                for (JsonValue v = ps.child; v != null; v = v.next) {
                    String key = v.asString();
                    String file = key.startsWith("portrait_") ? "portraits/" + key.substring(9) : "sprites/" + key;
                    assertTrue("potret " + key, Files.exists(assets().resolve(file + ".png")));
                }
            }
        }
        assertEquals(new HashSet<>(java.util.Arrays.asList("a", "b", "c")), ids);
    }

    private static boolean imageExists(String key) {
        return Files.exists(assets().resolve("backgrounds/" + key + ".png")) || Files.exists(assets().resolve("ui/" + key + ".png"));
    }

    @Test
    public void endingCHanyaMunculBilaRagu() throws IOException {
        JsonValue found = null;
        for (JsonValue d = read("data/dialogues.json").get("dialogues").child; d != null; d = d.next) {
            if ("s3_kebenaran".equals(d.getString("id"))) found = d;
        }
        assertNotNull(found);
        int conditioned = 0;
        int endings = 0;
        for (JsonValue n = found.get("nodes").child; n != null; n = n.next) {
            JsonValue choices = n.get("choices");
            if (choices == null) continue;
            for (JsonValue c = choices.child; c != null; c = c.next) {
                String action = c.get("actions").child.asString();
                assertTrue(action.startsWith("ending:"));
                endings++;
                if (action.equals("ending:c")) {
                    assertEquals("ragu", c.getString("if"));
                    conditioned++;
                }
            }
        }
        assertEquals(3, endings);
        assertEquals(1, conditioned);
    }
}
