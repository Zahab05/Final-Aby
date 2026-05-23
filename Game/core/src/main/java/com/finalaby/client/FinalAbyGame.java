package com.finalaby.client;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.finalaby.client.state.GameStateManager;
import com.finalaby.client.state.LoginState;

public class FinalAbyGame extends ApplicationAdapter {
    private SpriteBatch sb;
    private GameStateManager gsm;

    @Override
    public void create () {
        sb = new SpriteBatch();
        gsm = new GameStateManager();
        // Start with Login screen — no more hardcoded auto-load
        gsm.push(new LoginState(gsm));
    }

    @Override
    public void render () {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        gsm.update(Gdx.graphics.getDeltaTime());
        gsm.render(sb);
    }
    
    @Override
    public void dispose () {
        sb.dispose();
        GameAssets.getInstance().dispose();
    }
}
