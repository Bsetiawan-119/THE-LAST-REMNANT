package com.kelompok7.lastremnant.entity;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public interface Interactable {
    Rectangle getInteractBounds();

    String getInteractLabel(InteractionContext ctx);

    Vector2 getIndicatorPosition(Vector2 out);

    void interact(InteractionContext ctx);

    default boolean canInteract() {
        return true;
    }
}
