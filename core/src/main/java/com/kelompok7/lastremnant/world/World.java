package com.kelompok7.lastremnant.world;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.IntArray;

public class World implements Disposable {
    public static final class Spawn {
        public final String kind;
        public final String name;
        public final float x;
        public final float y;

        public final float width;
        public final float height;
        public final MapProperties properties;

        Spawn(String kind, String name, float x, float y, MapProperties properties) {
            this(kind, name, x, y, 0f, 0f, properties);
        }

        public Spawn(String kind, String name, float x, float y, float width, float height, MapProperties properties) {
            this.kind = kind;
            this.name = name;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.properties = properties;
        }

        public Rectangle bounds(Rectangle out) {
            return out.set(x - width / 2f, y, width, height);
        }

        public String prop(String key) {
            return properties.get(key, String.class);
        }
    }

    private final TiledMap map;
    private final OrthogonalTiledMapRenderer renderer;
    private final Array<Rectangle> solids = new Array<>();
    private final Array<Spawn> spawns = new Array<>();
    private final Rectangle bounds;
    private final int[] belowLayers;
    private final int[] aboveLayers;
    private final String displayName;

    public World(String mapPath, Batch batch) {
        map = new TmxMapLoader().load(mapPath);
        renderer = new OrthogonalTiledMapRenderer(map, 1f, batch);

        MapProperties p = map.getProperties();
        int tileW = p.get("tilewidth", Integer.class);
        int tileH = p.get("tileheight", Integer.class);
        int w = p.get("width", Integer.class);
        int h = p.get("height", Integer.class);
        bounds = new Rectangle(0, 0, w * tileW, h * tileH);
        displayName = p.get("displayName", "Tanpa Nama", String.class);

        belowLayers = layerIndices("ground", "detail");
        aboveLayers = layerIndices("overhead");
        readCollision();
        readSpawns();
    }

    private int[] layerIndices(String... names) {
        IntArray result = new IntArray();
        for (String n : names) {
            int i = map.getLayers().getIndex(n);
            if (i >= 0) result.add(i);
        }
        return result.toArray();
    }

    private void readCollision() {
        MapLayer layer = map.getLayers().get("collision");
        if (layer == null) return;
        for (MapObject o : layer.getObjects()) {
            if (o instanceof RectangleMapObject) {
                solids.add(new Rectangle(((RectangleMapObject) o).getRectangle()));
            }
        }
    }

    private void readSpawns() {
        MapLayer layer = map.getLayers().get("entities");
        if (layer == null) return;
        for (MapObject o : layer.getObjects()) {
            if (!(o instanceof RectangleMapObject)) continue;
            Rectangle r = ((RectangleMapObject) o).getRectangle();
            String kind = o.getProperties().get("kind", "", String.class);
            spawns.add(new Spawn(kind, o.getName(), r.x + r.width / 2f, r.y, r.width, r.height, o.getProperties()));
        }
    }

    public void renderBelow(OrthographicCamera camera) {
        renderer.setView(camera);
        if (belowLayers.length > 0) renderer.render(belowLayers);
    }

    public void renderAbove(OrthographicCamera camera) {
        renderer.setView(camera);
        if (aboveLayers.length > 0) renderer.render(aboveLayers);
    }

    public Array<Rectangle> getSolids() {
        return solids;
    }

    public Array<Spawn> getSpawns() {
        return spawns;
    }

    public Spawn findSpawn(String kind) {
        for (int i = 0; i < spawns.size; i++) {
            if (spawns.get(i).kind.equals(kind)) return spawns.get(i);
        }
        return null;
    }

    public Spawn findSpawnByName(String name) {
        return findByName(spawns, name);
    }

    public static Spawn findByName(Array<Spawn> spawns, String name) {
        if (name == null) return null;
        for (int i = 0; i < spawns.size; i++) {
            if (name.equals(spawns.get(i).name)) return spawns.get(i);
        }
        return null;
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getProperty(String key, String fallback) {
        Object v = map.getProperties().get(key);
        return v == null ? fallback : String.valueOf(v);
    }

    @Override
    public void dispose() {
        renderer.dispose();
        map.dispose();
    }
}
