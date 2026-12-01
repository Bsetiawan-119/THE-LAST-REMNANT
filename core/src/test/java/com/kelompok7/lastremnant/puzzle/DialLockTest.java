package com.kelompok7.lastremnant.puzzle;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.kelompok7.lastremnant.entity.Direction;
import org.junit.Test;

public class DialLockTest {
    @Test
    public void semuaPanahMulaiKeAtasDanTertutup() {
        DialLock lock = DialLock.parse("1,3,3");
        assertEquals(3, lock.getDialCount());
        for (int i = 0; i < 3; i++) assertEquals(Direction.UP, lock.getDirection(i));
        assertFalse(lock.isSolved());
    }

    @Test
    public void putarSearahJarumJam() {
        DialLock lock = DialLock.parse("1,3,3");
        lock.rotate(0);
        assertEquals(Direction.RIGHT, lock.getDirection(0));
        lock.rotate(0);
        assertEquals(Direction.DOWN, lock.getDirection(0));
        lock.rotate(0);
        assertEquals(Direction.LEFT, lock.getDirection(0));
        lock.rotate(0);
        assertEquals("putaran penuh kembali ke atas", Direction.UP, lock.getDirection(0));
    }

    @Test
    public void jawabanKiri1Tengah3Kanan3MembukaKotak() {
        DialLock lock = DialLock.parse("1,3,3");
        lock.rotate(0);
        for (int i = 0; i < 3; i++) lock.rotate(1);
        assertFalse("kanan belum diputar", lock.isSolved());
        for (int i = 0; i < 3; i++) lock.rotate(2);
        assertTrue(lock.isSolved());
        assertEquals(7, lock.getTouches());
    }

    @Test
    public void jawabanSalahTetapTertutup() {
        DialLock lock = DialLock.parse("1,3,3");
        lock.rotate(0);
        lock.rotate(1);
        lock.rotate(2);
        assertFalse(lock.isSolved());
    }

    @Test
    public void setelahTerbukaTidakBisaDiputarLagi() {
        DialLock lock = new DialLock(1, 3, 3);
        lock.rotate(0);
        for (int i = 0; i < 3; i++) lock.rotate(1);
        for (int i = 0; i < 3; i++) lock.rotate(2);
        assertFalse(lock.rotate(0));
        assertTrue(lock.isSolved());
    }

    @Test
    public void resetMengembalikanKePosisiAwal() {
        DialLock lock = DialLock.parse("1,3,3");
        lock.rotate(1);
        lock.select(2);
        lock.reset();
        assertEquals(Direction.UP, lock.getDirection(1));
        assertEquals(0, lock.getSelected());
        assertEquals(0, lock.getTouches());
    }

    @Test
    public void pilihanBerhentiDiUjung() {
        DialLock lock = DialLock.parse("1,3,3");
        lock.moveSelection(10);
        assertEquals(2, lock.getSelected());
        lock.moveSelection(-10);
        assertEquals(0, lock.getSelected());
        assertTrue(lock.rotateSelected());
        assertEquals(Direction.RIGHT, lock.getDirection(0));
    }

    @Test
    public void indexDiLuarJangkauanDiabaikan() {
        DialLock lock = DialLock.parse("1,3,3");
        assertFalse(lock.rotate(-1));
        assertFalse(lock.rotate(3));
    }

    @Test(expected = IllegalArgumentException.class)
    public void jawabanSemuaKeAtasDitolak() {
        DialLock.parse("0,4,8");
    }

    @Test(expected = IllegalArgumentException.class)
    public void formatSalahDitolak() {
        DialLock.parse("1,x,3");
    }
}
