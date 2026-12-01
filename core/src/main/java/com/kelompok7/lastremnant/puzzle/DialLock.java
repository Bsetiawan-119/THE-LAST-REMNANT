package com.kelompok7.lastremnant.puzzle;

import com.kelompok7.lastremnant.entity.Direction;

// iwan: [PUZZLE] logika kotak berlambang ruang V: tiap lambang punya 4 posisi searah jarum jam
public final class DialLock {
    private static final Direction[] CLOCKWISE = {Direction.UP, Direction.RIGHT, Direction.DOWN, Direction.LEFT};
    public static final int POSITIONS = CLOCKWISE.length;

    private final int[] target;
    private final int[] current;
    private int selected;
    private int touches;

    public DialLock(int... targetTouches) {
        if (targetTouches == null || targetTouches.length == 0) {
            throw new IllegalArgumentException("kunci minimal punya satu lambang");
        }
        target = new int[targetTouches.length];
        boolean allZero = true;
        for (int i = 0; i < targetTouches.length; i++) {
            if (targetTouches[i] < 0) throw new IllegalArgumentException("jumlah sentuhan tidak boleh negatif");
            target[i] = targetTouches[i] % POSITIONS;
            if (target[i] != 0) allZero = false;
        }

        if (allZero) throw new IllegalArgumentException("jawaban tidak boleh sama dengan posisi awal (semua ke atas)");
        current = new int[target.length];
    }

    // iwan: [PUZZLE] baca jawaban dari peta, mis. "1,3,3" = kiri diputar 1x, tengah 3x, kanan 3x
    public static DialLock parse(String answer) {
        if (answer == null || answer.trim().isEmpty()) throw new IllegalArgumentException("jawaban kosong");
        String[] parts = answer.split(",");
        int[] t = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            try {
                t[i] = Integer.parseInt(parts[i].trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("jawaban kotak tidak valid: '" + answer + "'");
            }
        }
        return new DialLock(t);
    }

    // iwan: [PUZZLE] putar satu lambang 90 derajat searah jarum jam (posisi 0..3 berulang)
    public boolean rotate(int dial) {
        if (isSolved() || dial < 0 || dial >= current.length) return false;
        current[dial] = (current[dial] + 1) % POSITIONS;
        touches++;
        return true;
    }

    public boolean rotateSelected() {
        return rotate(selected);
    }

    public void moveSelection(int delta) {
        selected = Math.max(0, Math.min(current.length - 1, selected + delta));
    }

    public void select(int dial) {
        if (dial >= 0 && dial < current.length) selected = dial;
    }

    // iwan: [PUZZLE] tombol ULANG: semua lambang kembali menghadap atas
    public void reset() {
        for (int i = 0; i < current.length; i++) current[i] = 0;
        selected = 0;
        touches = 0;
    }

    // iwan: [PUZZLE] kotak terbuka kalau posisi semua lambang sama dengan jawaban
    public boolean isSolved() {
        for (int i = 0; i < current.length; i++) {
            if (current[i] != target[i]) return false;
        }
        return true;
    }

    public Direction getDirection(int dial) {
        return CLOCKWISE[current[dial]];
    }

    public int getDialCount() {
        return current.length;
    }

    public int getSelected() {
        return selected;
    }

    public int getTouches() {
        return touches;
    }
}
