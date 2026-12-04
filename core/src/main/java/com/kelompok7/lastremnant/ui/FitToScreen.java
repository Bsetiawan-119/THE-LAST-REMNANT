package com.kelompok7.lastremnant.ui;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.kelompok7.lastremnant.util.Constants;

// Mengecilkan sebuah panel supaya selalu muat di layar UI (640x360) dan menaruhnya di tengah.
// Dipakai layar Profil & Masuk supaya tidak kepotong, termasuk di browser.
public final class FitToScreen {
    private FitToScreen() {
    }

    public static void fit(Table content, float margin) {
        content.setTransform(true);
        content.setScale(1f);
        content.pack();
        float w = content.getWidth();
        float h = content.getHeight();
        float s = Math.min(1f, Math.min((Constants.UI_WIDTH - 2f * margin) / w,
                (Constants.UI_HEIGHT - 2f * margin) / h));
        content.setOrigin(0f, 0f);
        content.setScale(s);
        content.setPosition(Math.round((Constants.UI_WIDTH - w * s) / 2f),
                Math.round((Constants.UI_HEIGHT - h * s) / 2f));
    }
}
