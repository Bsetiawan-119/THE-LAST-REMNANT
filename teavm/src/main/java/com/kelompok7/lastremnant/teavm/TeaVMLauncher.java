package com.kelompok7.lastremnant.teavm;

import com.github.xpenatan.gdx.teavm.backends.web.WebApplication;
import com.github.xpenatan.gdx.teavm.backends.web.WebApplicationConfiguration;
import com.kelompok7.lastremnant.LastRemnantGame;

/** Launcher versi browser (dipakai saat build web dengan TeaVM). */
public class TeaVMLauncher {
    public static void main(String[] args) {
        WebApplicationConfiguration config = new WebApplicationConfiguration();
        // 0 = pakai seluruh ukuran jendela browser
        config.width = 0;
        config.height = 0;
        // Nama tempat penyimpanan save di browser, supaya tidak bentrok dengan web lain
        config.storagePrefix = "lastremnant";
        new WebApplication(new LastRemnantGame(), config);
    }
}
