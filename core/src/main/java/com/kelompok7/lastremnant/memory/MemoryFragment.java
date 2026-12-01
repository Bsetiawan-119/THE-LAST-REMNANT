package com.kelompok7.lastremnant.memory;

public final class MemoryFragment {
    private final String id;
    private final String title;
    private final String text;

    public MemoryFragment(String id, String title, String text) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("id fragmen kosong");
        this.id = id;
        this.title = title;
        this.text = text;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getText() { return text; }
}
