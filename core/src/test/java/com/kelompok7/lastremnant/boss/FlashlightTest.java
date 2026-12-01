package com.kelompok7.lastremnant.boss;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.kelompok7.lastremnant.entity.Direction;
import org.junit.Test;

public class FlashlightTest {

    @Test
    public void hanyaMenyalaSetelahDiberikan() {
        Flashlight f = new Flashlight(null, null);
        f.update(0.1f, true);
        assertFalse(f.isOn());
        f.give();
        f.update(0.1f, true);
        assertTrue(f.isOn());
    }

    @Test
    public void sorotanMengikutiArahHadap() {
        Flashlight f = new Flashlight(null, null);
        f.give();
        f.update(0.01f, true);
        assertTrue(f.covers(0, 0, Direction.RIGHT, 40, 5));
        assertFalse(f.covers(0, 0, Direction.RIGHT, -40, 0));
        assertFalse(f.covers(0, 0, Direction.RIGHT, 200, 0));
        assertTrue(f.covers(0, 0, Direction.UP, 3, 50));
        assertFalse(f.covers(0, 0, Direction.DOWN, 3, 50));
    }

    @Test
    public void bateraiHabisLaluIsiUlang() {
        Flashlight f = new Flashlight(null, null);
        f.give();
        for (int i = 0; i < 400; i++) f.update(0.01f, true);
        assertFalse(f.isOn());
        f.update(0.01f, true);
        assertFalse(f.isOn());
        for (int i = 0; i < 200; i++) f.update(0.01f, false);
        f.update(0.01f, true);
        assertTrue(f.isOn());
    }
}
