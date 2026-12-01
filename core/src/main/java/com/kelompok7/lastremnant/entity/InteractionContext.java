package com.kelompok7.lastremnant.entity;

import com.kelompok7.lastremnant.dialogue.Dialogue;
import com.kelompok7.lastremnant.memory.JournalEntry;
import com.kelompok7.lastremnant.memory.MemoryDevice;
import com.kelompok7.lastremnant.memory.MemoryEcho;
import com.kelompok7.lastremnant.puzzle.PuzzleBox;
import com.kelompok7.lastremnant.story.StoryManager;

public interface InteractionContext {
    Player getPlayer();

    StoryManager getStory();

    MemoryDevice getMemoryDevice();

    void startDialogue(String dialogueId, Runnable onFinished);

    void startDialogue(Dialogue dialogue, Runnable onFinished);

    void onEchoScanned(MemoryEcho echo, JournalEntry entry);

    default void teleportPlayer(float x, float y, Direction facing) {
        getPlayer().setPosition(x, y);
        if (facing != null) getPlayer().setFacing(facing);
    }

    default void openPuzzle(PuzzleBox box) {
    }

    default void onWarpTrigger(String trigger, float x, float y) {
    }
}
