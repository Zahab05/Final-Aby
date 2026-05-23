package com.finalaby.client;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;

public class GameAssets {
    private static GameAssets instance;
    private final AssetManager manager;

    private GameAssets() {
        manager = new AssetManager();
    }

    public static synchronized GameAssets getInstance() {
        if (instance == null) {
            instance = new GameAssets();
        }
        return instance;
    }

    public AssetManager getManager() {
        return manager;
    }

    public void loadTexture(String path) {
        manager.load(path, Texture.class);
    }

    public Texture getTexture(String path) {
        return manager.get(path, Texture.class);
    }

    public void dispose() {
        manager.dispose();
    }
}
