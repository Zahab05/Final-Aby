package com.finalaby.client.state;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class PauseState extends State {
    private BitmapFont titleFont;
    private BitmapFont font;
    private ShapeRenderer shapeRenderer;
    private int currentSelection = 0;
    private String[] options = {"Resume", "Save Game", "Load Game", "Main Menu", "Quit"};

    public PauseState(GameStateManager gsm) {
        super(gsm);
        titleFont = new BitmapFont();
        titleFont.getData().setScale(2f);
        titleFont.setColor(Color.WHITE);

        font = new BitmapFont();
        font.getData().setScale(1.2f);

        shapeRenderer = new ShapeRenderer();
    }

    @Override
    public void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            gsm.pop();
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.W)) {
            currentSelection = (currentSelection - 1 + options.length) % options.length;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN) || Gdx.input.isKeyJustPressed(Input.Keys.S)) {
            currentSelection = (currentSelection + 1) % options.length;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            switch (currentSelection) {
                case 0: // Resume
                    gsm.pop();
                    break;
                case 1: // Save Game → open slot selection
                    gsm.push(new SaveLoadState(gsm, SaveLoadState.Mode.SAVE));
                    break;
                case 2: // Load Game → open slot selection
                    gsm.push(new SaveLoadState(gsm, SaveLoadState.Mode.LOAD));
                    break;
                case 3: // Main Menu
                    gsm.set(new MenuState(gsm));
                    break;
                case 4: // Quit
                    Gdx.app.exit();
                    break;
            }
        }
    }

    @Override
    public void update(float dt) {}

    @Override
    public void render(SpriteBatch sb) {
        // Semi-transparent overlay (renders over ExplorationState beneath)
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0, 0, 0, 0.7f);
        shapeRenderer.rect(0, 0, 800, 600);
        // Menu panel
        shapeRenderer.setColor(0.15f, 0.08f, 0.12f, 0.95f);
        shapeRenderer.rect(240, 130, 320, 380);
        // Orange top accent
        shapeRenderer.setColor(1f, 0.42f, 0.21f, 1f);
        shapeRenderer.rect(240, 507, 320, 4);
        shapeRenderer.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);

        sb.begin();
        titleFont.draw(sb, "PAUSED", 330, 495);

        for (int i = 0; i < options.length; i++) {
            if (i == currentSelection) {
                font.setColor(Color.valueOf("FF6B35"));
                font.draw(sb, ">> " + options[i] + " <<", 280, 430 - i * 50);
            } else {
                font.setColor(Color.LIGHT_GRAY);
                font.draw(sb, "   " + options[i], 280, 430 - i * 50);
            }
        }

        font.setColor(Color.DARK_GRAY);
        font.getData().setScale(0.9f);
        font.draw(sb, "ESC: Kembali", 340, 145);
        font.getData().setScale(1.2f);
        sb.end();
    }

    @Override
    public void dispose() {
        titleFont.dispose();
        font.dispose();
        shapeRenderer.dispose();
    }
}
