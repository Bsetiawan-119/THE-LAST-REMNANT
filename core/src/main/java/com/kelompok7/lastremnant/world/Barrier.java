package com.kelompok7.lastremnant.world;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.kelompok7.lastremnant.dialogue.FlagQuery;
import com.kelompok7.lastremnant.entity.Entity;

// iwan: [PUZZLE] penghalang (rak rahasia, puing gang): padat sampai flag openFlag terpenuhi
public class Barrier extends Entity {
    private final FlagQuery flags;
    private final String openFlag;
    private final TextureRegion closedSprite;
    private final TextureRegion openSprite;
    private boolean open;
    private Runnable onOpened;

    public Barrier(Rectangle area, FlagQuery flags, String openFlag,
                   TextureRegion closedSprite, TextureRegion openSprite) {
        super(area.x + area.width / 2f, area.y, area.width, area.height);
        if (flags == null) throw new IllegalArgumentException("flags wajib ada");
        if (openFlag == null || openFlag.isEmpty()) throw new IllegalArgumentException("openFlag wajib diisi");
        this.flags = flags;
        this.openFlag = openFlag;
        this.closedSprite = closedSprite;
        this.openSprite = openSprite;
        this.open = flags.hasFlag(openFlag);
    }

    public void setOnOpened(Runnable onOpened) {
        this.onOpened = onOpened;
    }

    @Override
    public void update(float delta) {
        // iwan: [PUZZLE] cek tiap frame: begitu flag syarat ada, penghalang terbuka dan bisa dilewati
        if (!open && flags.hasFlag(openFlag)) {
            open = true;
            if (onOpened != null) onOpened.run();
        }
    }

    @Override
    public void render(SpriteBatch batch) {
        TextureRegion r = open ? openSprite : closedSprite;
        if (r != null) batch.draw(r, hitbox.x, hitbox.y);
    }

    @Override
    // iwan: [PUZZLE] selama tertutup, penghalang memblokir gerak MC
    public boolean isSolid() {
        return !open;
    }

    public boolean isOpen() {
        return open;
    }

    public String getOpenFlag() {
        return openFlag;
    }
}
