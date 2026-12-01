package com.kelompok7.lastremnant.memory;

@FunctionalInterface
public interface JournalListener {
    void onEntryAdded(JournalEntry entry);
}
