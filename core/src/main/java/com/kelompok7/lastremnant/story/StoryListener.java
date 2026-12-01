package com.kelompok7.lastremnant.story;

public interface StoryListener {
    default void onFlagChanged(String flag, boolean value) {
    }

    default void onObjectiveChanged(String objective) {
    }
}
