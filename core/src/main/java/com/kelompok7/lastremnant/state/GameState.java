package com.kelompok7.lastremnant.state;

public interface GameState {
    void enter();

    void exit();

    default void pause() {
    }

    default void resume() {
    }

    void update(float delta);

    default boolean keyDown(int keycode) {
        return false;
    }

    default String getName() {
        return getClass().getSimpleName();
    }
}
