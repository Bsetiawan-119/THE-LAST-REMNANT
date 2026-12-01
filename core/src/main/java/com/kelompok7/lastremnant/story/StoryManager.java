package com.kelompok7.lastremnant.story;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectSet;
import com.kelompok7.lastremnant.dialogue.FlagQuery;

public class StoryManager implements FlagQuery {
    private final ObjectSet<String> flags = new ObjectSet<>();
    private final Array<StoryListener> listeners = new Array<>();
    private String objective = "";

    @Override
    public boolean hasFlag(String flag) {
        return flags.contains(flag);
    }

    public boolean setFlag(String flag) {
        if (flag == null || flag.isBlank()) return false;
        boolean added = flags.add(flag);
        if (added) {
            for (StoryListener l : listeners) l.onFlagChanged(flag, true);
        }
        return added;
    }

    public boolean clearFlag(String flag) {
        boolean removed = flags.remove(flag);
        if (removed) {
            for (StoryListener l : listeners) l.onFlagChanged(flag, false);
        }
        return removed;
    }

    public int getFlagCount() {
        return flags.size;
    }
    public Array<String> getFlags() {
        Array<String> out = new Array<>(flags.size);
        for (String flag : flags) out.add(flag);
        return out;
    }

    public void setObjective(String objective) {
        String value = objective == null ? "" : objective;
        if (value.equals(this.objective)) return;
        this.objective = value;
        for (StoryListener l : listeners) l.onObjectiveChanged(value);
    }

    public String getObjective() {
        return objective;
    }

    public void addListener(StoryListener listener) {
        if (!listeners.contains(listener, true)) listeners.add(listener);
    }

    public void removeListener(StoryListener listener) {
        listeners.removeValue(listener, true);
    }
}
