package com.finalaby.client.state;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class GameOverState extends State {
    private BitmapFont titleFont;
    private BitmapFont font;
    private ShapeRenderer shapeRenderer;

    public GameOverState(GameStateManager gsm) {
        super(gsm);
        titleFont = new BitmapFont();
        titleFont.getData().setScale(3.0f);
        titleFont.setColor(Color.RED);

        font = new BitmapFont();
        font.getData().setScale(1.5f);
        font.setColor(Color.WHITE);

        shapeRenderer = new ShapeRenderer();
    }

    @Override
    public void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            gsm.set(new SaveLoadState(gsm, SaveLoadState.Mode.LOAD));
        }
    }

    @Override
    public void update(float dt) {}

    @Override
    public void render(SpriteBatch sb) {
        Gdx.gl.glClearColor(0.1f, 0.0f, 0.0f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.3f, 0f, 0f, 0.8f);
        shapeRenderer.rect(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        sb.begin();
        titleFont.draw(sb, "GAME OVER", 270, 380);
        font.draw(sb, "MENTAL HEALTH HABIS / BURNOUT!", 160, 300);
        
        font.setColor(Color.LIGHT_GRAY);
        font.draw(sb, "Tekan [SPACE] atau [ENTER] untuk memuat Save Data", 80, 200);
        sb.end();
    }

    @Override
    public void dispose() {
        titleFont.dispose();
        font.dispose();
        shapeRenderer.dispose();
    }
}
