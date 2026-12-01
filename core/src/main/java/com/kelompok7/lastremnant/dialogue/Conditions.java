package com.kelompok7.lastremnant.dialogue;

public final class Conditions {
    private Conditions() {
    }

    public static boolean test(String expression, FlagQuery flags) {
        if (expression == null || expression.isBlank()) return true;
        for (String raw : expression.split(",")) {
            String term = raw.trim();
            if (term.isEmpty()) continue;
            boolean negate = term.startsWith("!");
            String flag = negate ? term.substring(1).trim() : term;
            if (flags.hasFlag(flag) == negate) return false;
        }
        return true;
    }
}
