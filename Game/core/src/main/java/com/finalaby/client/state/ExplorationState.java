package com.finalaby.client.state;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.finalaby.client.pattern.command.Command;
import com.finalaby.client.pattern.command.InputHandler;
import com.finalaby.client.network.SessionManager;
import java.util.List;

public class ExplorationState extends State {
    private float playerX, playerY;
    private float playerSpeed = 200f;
    private ShapeRenderer shapeRenderer;
    private BitmapFont font;
    
    // Multi-map System
    private int mapId; // 0: Kampus, 1: Kantin, 2: Perpus
    private String mapName;
    private float bgColorR, bgColorG, bgColorB;
    
    // Interaction System
    private String currentDialogue = "";
    private boolean isDialogueActive = false;
    
    // NPC Locations (dynamic based on map)
    private float katingX = -100f, katingY = -100f;
    private float dosenX = -100f, dosenY = -100f;
    private float storageX = -100f, storageY = -100f;
    private float ibuKantinX = -100f, ibuKantinY = -100f;
    private float abangX = -100f, abangY = -100f;
    
    private InputHandler inputHandler;

    public ExplorationState(GameStateManager gsm) {
        this(gsm, 0, 400f, 300f);
    }

    public ExplorationState(GameStateManager gsm, int mapId, float startX, float startY) {
        super(gsm);
        this.mapId = mapId;
        this.playerX = startX;
        this.playerY = startY;
        
        shapeRenderer = new ShapeRenderer();
        font = new BitmapFont();
        inputHandler = new InputHandler();
        
        loadMapData();
    }
    
    private void loadMapData() {
        katingX = -100f; katingY = -100f;
        dosenX = -100f; dosenY = -100f;
        storageX = -100f; storageY = -100f;
        ibuKantinX = -100f; ibuKantinY = -100f;
        abangX = -100f; abangY = -100f;

        if (mapId == 0) {
            mapName = "KAMPUS UTAMA";
            bgColorR = 0.1f; bgColorG = 0.2f; bgColorB = 0.1f; // Greenish
            katingX = 500f; katingY = 400f;
            dosenX = 200f; dosenY = 200f;
            storageX = 600f; storageY = 100f;
        } else if (mapId == 1) {
            mapName = "KANTIN TEKNIK";
            bgColorR = 0.2f; bgColorG = 0.15f; bgColorB = 0.1f; // Brownish orange
            ibuKantinX = 400f; ibuKantinY = 300f;
        } else if (mapId == 2) {
            mapName = "PERPUSTAKAAN PUSAT";
            bgColorR = 0.1f; bgColorG = 0.1f; bgColorB = 0.25f; // Dark Blue
        } else if (mapId == 3) {
            mapName = "ITC DEPOK (PUSAT ELEKTRONIK)";
            bgColorR = 0.18f; bgColorG = 0.18f; bgColorB = 0.2f; // Metallic Grey
            abangX = 400f; abangY = 300f;
        }
    }

    @Override
    public void handleInput() {
        if (isDialogueActive) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.E)) {
                isDialogueActive = false; // Close dialogue
            }
            return; // Block movement and other inputs
        }

        float currentSpeed = playerSpeed;
        if (Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT)) {
            currentSpeed = playerSpeed * 1.8f; // Sprint speed: 360f
        }

        // Execute Movement Commands
        List<Command> commands = inputHandler.handleInput();
        for (Command command : commands) {
            command.execute(this, Gdx.graphics.getDeltaTime());
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.F)) {
            gsm.push(new CombatState(gsm));
        }
        
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            gsm.push(new PauseState(gsm));
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.TAB) || Gdx.input.isKeyJustPressed(Input.Keys.I)) {
            gsm.push(new StatusState(gsm));
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            checkInteractions();
        }
    }

    public void movePlayer(float dx, float dy, float delta) {
        float currentSpeed = playerSpeed;
        if (Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT)) {
            currentSpeed = playerSpeed * 1.8f; // Sprint speed
        }
        playerX += dx * currentSpeed * delta;
        playerY += dy * currentSpeed * delta;
    }

    private void checkInteractions() {
        float interactRange = 50f;
        
        if (Vector2Distance(playerX, playerY, katingX, katingY) < interactRange) {
            isDialogueActive = true;
            currentDialogue = "Kating: 'Tugas besar udah kelar belum, dek? Jangan sampai telat kumpul!'";
        } else if (Vector2Distance(playerX, playerY, dosenX, dosenY) < interactRange) {
            isDialogueActive = true;
            currentDialogue = "Dosen: 'Proposal skripsi kamu harus direvisi lagi. Terlalu klise.'";
        } else if (Vector2Distance(playerX, playerY, storageX, storageY) < interactRange) {
            isDialogueActive = true;
            com.finalaby.client.model.PlayerManager pm = com.finalaby.client.model.PlayerManager.getInstance();
            // Payout is scaled by GPA!
            int amount = (int) (50000 * (pm.getGpa() / 4.0));
            pm.setUangJajan(pm.getUangJajan() + amount);
            currentDialogue = String.format("Loker Mahasiswa: Kamu menemukan uang kiriman Rp%,d! (IPK Anda: %.2f)", amount, pm.getGpa());
        } else if (mapId == 1 && Vector2Distance(playerX, playerY, ibuKantinX, ibuKantinY) < interactRange) {
            gsm.push(new ShopState(gsm, 0)); // Buka toko Ibu Kantin
        } else if (mapId == 3 && Vector2Distance(playerX, playerY, abangX, abangY) < interactRange) {
            gsm.push(new ShopState(gsm, 1)); // Buka toko Abang ITC
        }
    }

    private float Vector2Distance(float x1, float y1, float x2, float y2) {
        return (float) Math.sqrt(Math.pow(x2 - x1, 2) + Math.pow(y2 - y1, 2));
    }

    @Override
    public void update(float dt) {
        // Update session tracking for save/load position
        SessionManager.updateMapInfo(mapId, mapName);
        SessionManager.updatePlayerPosition(playerX, playerY);

        // Multi-map bounds and transitions
        if (playerX < 0) {
            if (mapId == 1) { // from Kantin (East) to Kampus
                gsm.set(new ExplorationState(gsm, 0, 750f, playerY));
            } else {
                playerX = 0; // Hard boundary
            }
        }
        if (playerX > 800 - 32) {
            if (mapId == 0) { // from Kampus to Kantin (East)
                gsm.set(new ExplorationState(gsm, 1, 10f, playerY));
            } else {
                playerX = 800 - 32;
            }
        }
        if (playerY < 0) {
            if (mapId == 2) { // from Perpus (North) to Kampus
                gsm.set(new ExplorationState(gsm, 0, playerX, 550f));
            } else if (mapId == 0) { // from Kampus to ITC Depok (South)
                gsm.set(new ExplorationState(gsm, 3, playerX, 550f));
            } else {
                playerY = 0;
            }
        }
        if (playerY > 600 - 32) {
            if (mapId == 0) { // from Kampus to Perpus (North)
                gsm.set(new ExplorationState(gsm, 2, playerX, 10f));
            } else if (mapId == 3) { // from ITC Depok to Kampus (North)
                gsm.set(new ExplorationState(gsm, 0, playerX, 10f));
            } else {
                playerY = 600 - 32;
            }
        }
    }

    @Override
    public void render(SpriteBatch sb) {
        Gdx.gl.glClearColor(bgColorR, bgColorG, bgColorB, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        
        // Draw Player
        shapeRenderer.setColor(0.2f, 0.5f, 1f, 1f); // Blue
        shapeRenderer.rect(playerX, playerY, 32, 32);
        
        // Draw Map Specific objects
        if (mapId == 0) {
            // Draw Kating
            shapeRenderer.setColor(1f, 0.5f, 0.2f, 1f); // Orange
            shapeRenderer.rect(katingX, katingY, 32, 32);
            // Draw Dosen
            shapeRenderer.setColor(1f, 0.2f, 0.2f, 1f); // Red
            shapeRenderer.rect(dosenX, dosenY, 32, 32);
            // Draw Storage Box
            shapeRenderer.setColor(0.8f, 0.8f, 0.2f, 1f); // Yellow
            shapeRenderer.rect(storageX, storageY, 32, 32);
        } else if (mapId == 1) {
            // Warung Ibu Kantin
            shapeRenderer.setColor(0.9f, 0.4f, 0.4f, 1f);
            shapeRenderer.rect(ibuKantinX, ibuKantinY, 32, 32);
        } else if (mapId == 2) {
            // Rak Buku
            shapeRenderer.setColor(0.4f, 0.3f, 0.1f, 1f);
            shapeRenderer.rect(200f, 400f, 128, 32);
        } else if (mapId == 3) {
            // Abang ITC
            shapeRenderer.setColor(0.3f, 0.7f, 0.9f, 1f); // Metallic Bright Cyan
            shapeRenderer.rect(abangX, abangY, 32, 32);
        }
        
        // Draw Dialogue Box Background if active
        if (isDialogueActive) {
            shapeRenderer.setColor(0f, 0f, 0f, 0.8f);
            shapeRenderer.rect(50, 50, 700, 100);
        }
        
        shapeRenderer.end();

        sb.begin();
        font.draw(sb, mapName, 20, 580);
        
        if (mapId == 0) {
            font.draw(sb, "<- Arah Kantin", 700, 300);
            font.draw(sb, "Arah Perpus ->", 400, 580);
            font.draw(sb, "Arah ITC Depok V", 350, 40);
        } else if (mapId == 3) {
            font.draw(sb, "^ Kembali ke Kampus Utama", 300, 580);
        }
        
        // Draw Keyboard Control Tips at the bottom
        font.draw(sb, "[WASD/PANAH] Jalan   [SHIFT] Lari   [TAB/I] Status   [E] Interaksi/Toko   [ESC] Pause", 20, 30);
        
        // Draw NPC Names
        if (mapId == 0) {
            font.draw(sb, "Kating", katingX, katingY + 50);
            font.draw(sb, "Dosen", dosenX, dosenY + 50);
            font.draw(sb, "Loker", storageX, storageY + 50);
        } else if (mapId == 1) {
            font.draw(sb, "Ibu Kantin (Beli Item - [E])", ibuKantinX - 50, ibuKantinY + 50);
        } else if (mapId == 3) {
            font.draw(sb, "Abang ITC (Beli Senjata - [E])", abangX - 60, abangY + 50);
        }
        
        if (isDialogueActive) {
            font.draw(sb, currentDialogue, 70, 120);
            font.draw(sb, "[ENTER/E] Lanjut", 600, 70);
        }
        
        sb.end();
    }

    @Override
    public void dispose() {
        shapeRenderer.dispose();
        font.dispose();
    }
}
