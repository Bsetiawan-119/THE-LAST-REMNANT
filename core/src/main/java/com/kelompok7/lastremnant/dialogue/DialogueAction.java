package com.kelompok7.lastremnant.dialogue;

public final class DialogueAction {
    private final String type;
    private final String value;

    public DialogueAction(String type, String value) {
        if (type == null || type.isBlank()) throw new IllegalArgumentException("tipe aksi kosong");
        this.type = type.trim();
        this.value = value == null ? "" : value.trim();
    }

    public static DialogueAction parse(String raw) {
        int sep = raw.indexOf(':');
        if (sep < 0) return new DialogueAction(raw, "");
        return new DialogueAction(raw.substring(0, sep), raw.substring(sep + 1));
    }

    public String getType() {
        return type;
    }

    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return type + ":" + value;
    }
}
