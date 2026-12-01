package com.kelompok7.lastremnant.dialogue;

import com.badlogic.gdx.utils.Array;

public class DialogueSession {
    private final Dialogue dialogue;
    private final FlagQuery flags;
    private final DialogueActionHandler handler;
    private final Array<DialogueChoice> visibleChoices = new Array<>();

    private DialogueNode current;
    private boolean started;
    private boolean finished;

    public DialogueSession(Dialogue dialogue, FlagQuery flags, DialogueActionHandler handler) {
        this.dialogue = dialogue;
        this.flags = flags != null ? flags : f -> false;
        this.handler = handler != null ? handler : a -> { };
    }

    public void start() {
        if (started) return;
        started = true;
        enter(dialogue.getStartId());
    }

    public boolean advance() {
        if (finished || current == null || isWaitingForChoice()) return false;
        enter(current.getNextId());
        return true;
    }

    // iwan: [PUZZLE] pemain memilih jawaban; pilihan benar ke node ok, salah ke node salah (teka-teki ruang I-IV)
    public boolean choose(int index) {
        if (!isWaitingForChoice() || index < 0 || index >= visibleChoices.size) return false;
        DialogueChoice choice = visibleChoices.get(index);
        fire(choice.getActions());
        enter(choice.getNextId());
        return true;
    }

    private void enter(String nodeId) {
        visibleChoices.clear();
        if (nodeId == null) {
            current = null;
            finished = true;
            return;
        }
        current = dialogue.getNode(nodeId);
        if (current == null) {
            throw new IllegalStateException("Node '" + nodeId + "' tidak ditemukan di dialog '" + dialogue.getId() + "'");
        }
        fire(current.getActions());
        for (DialogueChoice c : current.getChoices()) {
            if (Conditions.test(c.getCondition(), flags)) visibleChoices.add(c);
        }
    }

    private void fire(Array<DialogueAction> actions) {
        for (DialogueAction a : actions) handler.onDialogueAction(a);
    }

    public boolean isWaitingForChoice() {
        return current != null && visibleChoices.size > 0;
    }

    public Array<DialogueChoice> getVisibleChoices() {
        return visibleChoices;
    }

    public DialogueNode getCurrentNode() {
        return current;
    }

    public boolean isFinished() {
        return finished;
    }

    public Dialogue getDialogue() {
        return dialogue;
    }
}
