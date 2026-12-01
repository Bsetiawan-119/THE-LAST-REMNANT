package com.kelompok7.lastremnant.memory;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectSet;
import com.kelompok7.lastremnant.util.Constants;

public class MemoryDevice {
    private final Journal journal;
    private final ObjectSet<String> scanned = new ObjectSet<>();
    private final Array<MemoryFragment> fragments = new Array<>();
    private final int capacity;
    private boolean active;

    public MemoryDevice(Journal journal) {
        this(journal, Constants.FRAGMENTS_NEEDED);
    }

    public MemoryDevice(Journal journal, int fragmentCapacity) {
        if (journal == null) throw new IllegalArgumentException("journal wajib ada");
        if (fragmentCapacity <= 0) throw new IllegalArgumentException("kapasitas harus > 0");
        this.journal = journal;
        this.capacity = fragmentCapacity;
    }

    public void activate() {
        active = true;
    }

    public boolean isActive() {
        return active;
    }

    public boolean hasScanned(String echoId) {
        return scanned.contains(echoId);
    }

    // iwan: [INTERAKSI] The Remnant memindai benda: catat id benda dan tambah entri jurnal
    public JournalEntry scan(MemoryEcho echo) {
        if (!active) throw new IllegalStateException("The Remnant belum aktif");
        if (!scanned.add(echo.getId())) return null;
        JournalEntry entry = new JournalEntry("echo_" + echo.getId(), JournalEntry.Category.ECHO,
                echo.getJournalTitle(), echo.getJournalText());
        journal.addEntry(entry);
        return entry;
    }

    public int getScannedCount() {
        return scanned.size;
    }

    public Array<String> getScannedIds() {
        Array<String> out = new Array<>(scanned.size);
        for (String id : scanned) out.add(id);
        return out;
    }

    public void restoreScanned(String echoId) {
        if (echoId != null && !echoId.isEmpty()) scanned.add(echoId);
    }

    public boolean addFragment(MemoryFragment fragment) {
        if (!active || isComplete()) return false;
        for (MemoryFragment f : fragments) {
            if (f.getId().equals(fragment.getId())) return false;
        }
        fragments.add(fragment);
        journal.addEntry(new JournalEntry("fragment_" + fragment.getId(), JournalEntry.Category.FRAGMENT,
                fragment.getTitle(), fragment.getText()));
        return true;
    }

    public boolean collectAmulet(Amulet amulet) {
        return addFragment(amulet.fragment());
    }

    public boolean hasAmulet(Amulet amulet) {
        for (MemoryFragment fragment : fragments) {
            if (fragment.getId().equals(amulet.fragment().getId())) return true;
        }
        return false;
    }

    public int getFragmentCount() {
        return fragments.size;
    }

    public int getCapacity() {
        return capacity;
    }

    public boolean isComplete() {
        return fragments.size >= capacity;
    }

    public Journal getJournal() {
        return journal;
    }
}
