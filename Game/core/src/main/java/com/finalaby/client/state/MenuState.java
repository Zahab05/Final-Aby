package com.finalaby.client.state;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.finalaby.client.model.PlayerManager;
import com.finalaby.client.network.SessionManager;

public class MenuState extends State {
    private BitmapFont titleFont;
    private BitmapFont font;
    private BitmapFont smallFont;
    private ShapeRenderer shapeRenderer;
    private int currentSelection = 0;
    private String[] options = {"New Game", "Load Game", "Quit"};

    public MenuState(GameStateManager gsm) {
        super(gsm);
        titleFont = new BitmapFont();
        titleFont.getData().setScale(3f);
        titleFont.setColor(Color.valueOf("FF6B35"));

        font = new BitmapFont();
        font.getData().setScale(1.5f);

        smallFont = new BitmapFont();
        smallFont.getData().setScale(1f);

        shapeRenderer = new ShapeRenderer();
    }

    @Override
    public void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.W)) {
            currentSelection = (currentSelection - 1 + options.length) % options.length;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN) || Gdx.input.isKeyJustPressed(Input.Keys.S)) {
            currentSelection = (currentSelection + 1) % options.length;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            switch (currentSelection) {
                case 0: // New Game
                    PlayerManager.getInstance().resetToDefault();
                    SessionManager.setSlot(-1);
                    SessionManager.setLoadedPlaytime(0);
                    SessionManager.updateMapInfo(0, "Kampus");
                    SessionManager.updatePlayerPosition(400, 300);
                    gsm.set(new ExplorationState(gsm));
                    break;
                case 1: // Load Game
                    gsm.push(new SaveLoadState(gsm, SaveLoadState.Mode.LOAD));
                    break;
                case 2: // Quit
                    Gdx.app.exit();
                    break;
            }
        }
    }

    @Override
    public void update(float dt) {}

    @Override
    public void render(SpriteBatch sb) {
        Gdx.gl.glClearColor(0.12f, 0.06f, 0.1f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Decorative panel
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.18f, 0.1f, 0.16f, 0.7f);
        shapeRenderer.rect(150, 100, 500, 420);
        shapeRenderer.setColor(1f, 0.42f, 0.21f, 1f);
        shapeRenderer.rect(150, 515, 500, 4);
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        sb.begin();

        titleFont.draw(sb, "FINAL ABY", 240, 490);

        smallFont.setColor(Color.LIGHT_GRAY);
        smallFont.draw(sb, "Petualangan Akademik Seorang Mahasiswa", 200, 415);

        // Logged in user
        String user = SessionManager.getCurrentUsername();
        if (user != null) {
            smallFont.setColor(Color.valueOf("4FC3F7"));
            smallFont.draw(sb, "Logged in: " + user, 290, 380);
        }

        // Options
        for (int i = 0; i < options.length; i++) {
            if (i == currentSelection) {
                font.setColor(Color.valueOf("FF6B35"));
                font.draw(sb, ">> " + options[i] + " <<", 290, 310 - i * 55);
            } else {
                font.setColor(Color.LIGHT_GRAY);
                font.draw(sb, "   " + options[i], 290, 310 - i * 55);
            }
        }

        // Tips
        smallFont.setColor(Color.DARK_GRAY);
        smallFont.draw(sb, "W/S: Navigasi  |  ENTER: Pilih", 270, 120);

        sb.end();
    }

    @Override
    public void dispose() {
        titleFont.dispose();
        font.dispose();
        smallFont.dispose();
        shapeRenderer.dispose();
    }
}
