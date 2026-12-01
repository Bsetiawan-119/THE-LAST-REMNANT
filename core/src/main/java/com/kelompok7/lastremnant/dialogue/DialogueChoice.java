package com.kelompok7.lastremnant.dialogue;

import com.badlogic.gdx.utils.Array;

public final class DialogueChoice {
    private final String text;
    private final String nextId;
    private final String condition;
    private final Array<DialogueAction> actions;

    public DialogueChoice(String text, String nextId, String condition, Array<DialogueAction> actions) {
        this.text = text;
        this.nextId = nextId;
        this.condition = condition;
        this.actions = actions != null ? actions : new Array<>();
    }

    public String getText() {
        return text;
    }

    public String getNextId() {
        return nextId;
    }

    public String getCondition() {
        return condition;
    }

    public Array<DialogueAction> getActions() {
        return actions;
    }
}
