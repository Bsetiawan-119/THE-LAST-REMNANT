package com.kelompok7.lastremnant.memory;

public final class JournalEntry {
    public enum Category {
        NOTE("CATATAN"),
        ECHO("GEMA"),
        FRAGMENT("AMULET");

        public final String label;

        Category(String label) {
            this.label = label;
        }
    }

    private final String id;
    private final Category category;
    private final String title;
    private final String body;
    private boolean read;

    public JournalEntry(String id, Category category, String title, String body) {
        this.id = id;
        this.category = category;
        this.title = title;
        this.body = body;
    }

    public String getId() { return id; }
    public Category getCategory() { return category; }
    public String getTitle() { return title; }
    public String getBody() { return body; }
    public boolean isRead() { return read; }

    void markRead() {
        read = true;
    }
}
