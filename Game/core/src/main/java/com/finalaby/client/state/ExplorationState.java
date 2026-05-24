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
import com.finalaby.client.pattern.command.Command;
import com.finalaby.client.pattern.command.InputHandler;
import com.finalaby.client.pattern.factory.EnemyFactory;
import com.finalaby.client.quest.Quest;
import com.finalaby.client.quest.QuestManager;
import com.finalaby.client.world.MapEnemy;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ExplorationState extends State {
    private float playerX, playerY;
    private float playerSpeed = 200f;
    private ShapeRenderer shapeRenderer;
    private BitmapFont font;
    private BitmapFont smallFont;
    
    // Multi-map System
    private int mapId; // 0: Kampus, 1: Kantin, 2: Perpus, 3: ITC
    private String mapName;
    private float bgColorR, bgColorG, bgColorB;
    
    // =========== DIALOGUE & QUEST SYSTEM ===========
    private String[] dialogueLines;    // Baris-baris dialog
    private int dialoguePage = 0;      // Halaman dialog saat ini
    private boolean isDialogueActive = false;
    private String pendingQuestId = null;       // Quest yang sedang ditawarkan
    private boolean waitingQuestChoice = false; // Apakah menunggu pilihan Accept/Decline

    // =========== NPC LOCATIONS ===========
    private float katingX = -100f, katingY = -100f;
    private float dosenX = -100f, dosenY = -100f;
    private float storageX = -100f, storageY = -100f;
    private float ibuKantinX = -100f, ibuKantinY = -100f;
    private float abangX = -100f, abangY = -100f;
    private float kantinStorageX = -100f, kantinStorageY = -100f; // Loker di Kantin

    // =========== MAP ENEMIES ===========
    private List<MapEnemy> mapEnemies;
    private int pendingVictoryEnemyId = -1; // ID musuh yang baru saja dikalahkan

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
        smallFont = new BitmapFont();
        smallFont.getData().setScale(0.9f);
        inputHandler = new InputHandler();
        mapEnemies = new ArrayList<>();
        
        loadMapData();
    }

    /** Constructor yang menerima daftar musuh yang masih hidup dari instance sebelumnya (antar-map) */
    public ExplorationState(GameStateManager gsm, int mapId, float startX, float startY,
                             List<MapEnemy> survivingEnemies) {
        this(gsm, mapId, startX, startY);
        // Enemies baru sudah dibuat di loadMapData; surviving adalah sisa dari map lama — tidak perlu merge
    }
    
    private void loadMapData() {
        katingX = -100f; katingY = -100f;
        dosenX = -100f; dosenY = -100f;
        storageX = -100f; storageY = -100f;
        ibuKantinX = -100f; ibuKantinY = -100f;
        abangX = -100f; abangY = -100f;
        kantinStorageX = -100f; kantinStorageY = -100f;
        mapEnemies.clear();

        if (mapId == 0) { // KAMPUS UTAMA
            mapName = "KAMPUS UTAMA";
            bgColorR = 0.08f; bgColorG = 0.12f; bgColorB = 0.08f;
            katingX = 500f; katingY = 400f;
            dosenX = 200f; dosenY = 200f;
            storageX = 630f; storageY = 100f;
            // 2 Musuh: Kuis Dadakan bergerak perlahan
            mapEnemies.add(new MapEnemy(150f, 450f, EnemyFactory.EnemyType.KUIS_DADAKAN, 50f));
            mapEnemies.add(new MapEnemy(600f, 250f, EnemyFactory.EnemyType.KUIS_DADAKAN, 45f));
        } else if (mapId == 1) { // KANTIN TEKNIK
            mapName = "KANTIN TEKNIK";
            bgColorR = 0.15f; bgColorG = 0.10f; bgColorB = 0.05f;
            ibuKantinX = 400f; ibuKantinY = 300f;
            kantinStorageX = 100f; kantinStorageY = 100f; // Loker titipan Kating
            // 1 Musuh: Deadline Praktikum
            mapEnemies.add(new MapEnemy(650f, 450f, EnemyFactory.EnemyType.DEADLINE_PRAKTIKUM, 60f));
        } else if (mapId == 2) { // PERPUSTAKAAN
            mapName = "PERPUSTAKAAN PUSAT";
            bgColorR = 0.07f; bgColorG = 0.07f; bgColorB = 0.18f;
            // Perpus tenang — tidak ada musuh
        } else if (mapId == 3) { // ITC DEPOK
            mapName = "ITC DEPOK (PUSAT ELEKTRONIK)";
            bgColorR = 0.12f; bgColorG = 0.12f; bgColorB = 0.14f;
            abangX = 400f; abangY = 300f;
            // 1 Musuh: Revisi Dosen (lebih kuat, di luar ITC)
            mapEnemies.add(new MapEnemy(100f, 150f, EnemyFactory.EnemyType.REVISI_DOSEN, 55f));
        }
    }

    @Override
    public void handleInput() {
        // --- DIALOG & QUEST CHOICE HANDLER ---
        if (isDialogueActive) {
            if (waitingQuestChoice) {
                // Y = Terima Quest, N/ESC = Tolak
                if (Gdx.input.isKeyJustPressed(Input.Keys.Y)) {
                    if (pendingQuestId != null) {
                        boolean accepted = QuestManager.getInstance().acceptQuest(pendingQuestId);
                        if (accepted) {
                            Quest q = QuestManager.getInstance().getQuest(pendingQuestId);
                            dialogueLines = new String[]{
                                "Quest Diterima!",
                                "\"" + q.title + "\"",
                                q.rewardDescription,
                                "Selamat menyelesaikan misi!"
                            };
                        } else {
                            dialogueLines = new String[]{"Quest sudah aktif atau tidak tersedia."};
                        }
                    }
                    pendingQuestId = null;
                    waitingQuestChoice = false;
                    dialoguePage = 0;
                } else if (Gdx.input.isKeyJustPressed(Input.Keys.N) || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                    pendingQuestId = null;
                    waitingQuestChoice = false;
                    isDialogueActive = false;
                }
                return;
            }
            if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.E)) {
                dialoguePage++;
                if (dialoguePage >= dialogueLines.length) {
                    isDialogueActive = false;
                    dialoguePage = 0;
                }
            }
            return; // Blok semua input lain saat dialog aktif
        }

        // --- MOVEMENT ---
        float currentSpeed = playerSpeed;
        if (Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT)) {
            currentSpeed = playerSpeed * 1.8f;
        }
        List<Command> commands = inputHandler.handleInput();
        for (Command command : commands) {
            command.execute(this, Gdx.graphics.getDeltaTime());
        }

        // --- GLOBAL ACTIONS ---
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) gsm.push(new PauseState(gsm));
        if (Gdx.input.isKeyJustPressed(Input.Keys.TAB) || Gdx.input.isKeyJustPressed(Input.Keys.I)) gsm.push(new StatusState(gsm));
        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) checkInteractions();
    }

    public void movePlayer(float dx, float dy, float delta) {
        float currentSpeed = playerSpeed;
        if (Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT)) {
            currentSpeed = playerSpeed * 1.8f;
        }
        playerX += dx * currentSpeed * delta;
        playerY += dy * currentSpeed * delta;
    }

    private void checkInteractions() {
        float interactRange = 60f;
        PlayerManager pm = PlayerManager.getInstance();
        QuestManager qm = QuestManager.getInstance();

        // --- KATING NPC ---
        if (dist(playerX, playerY, katingX, katingY) < interactRange) {
            // Cek apakah ada quest yang bisa dilaporkan
            if (qm.isQuestCompleted("q01_kuis_hunter") && !qm.isQuestClaimed("q01_kuis_hunter")) {
                String reward = qm.claimReward("q01_kuis_hunter");
                showDialogue(new String[]{
                    "Kating: 'Wah hebat sekali! Kamu berhasil mengatasi semua kuis itu!'",
                    reward != null ? reward : "Reward diberikan!"
                });
            } else if (qm.isQuestCompleted("q02_flashdisk") && !qm.isQuestClaimed("q02_flashdisk")) {
                String reward = qm.claimReward("q02_flashdisk");
                showDialogue(new String[]{
                    "Kating: 'Oh flashdisk-ku! Makasih banyak dek!'",
                    reward != null ? reward : "Reward diberikan!"
                });
            } else if (!qm.isQuestActive("q01_kuis_hunter") && !qm.isQuestCompleted("q01_kuis_hunter")) {
                // Tawarkan Quest 1
                showQuestOffer("q01_kuis_hunter",
                    "Kating: 'Dek, ada banyak Kuis Dadakan berkeliaran di kampus!",
                    "Kalahkan 2 Kuis Dadakan untuk bantu adik-adik mahasiswa baru.",
                    "Reward: Rp15.000 + 1 Skill Point. Mau nerima quest? [Y/N]");
            } else if (!qm.isQuestActive("q02_flashdisk") && !qm.isQuestCompleted("q02_flashdisk")) {
                // Tawarkan Quest 2
                showQuestOffer("q02_flashdisk",
                    "Kating: 'Aduh! Flashdisk Skripsiku ketinggalan di Kantin Teknik!",
                    "Tolong ambilkan di loker sudut kantin (kiri bawah).",
                    "Reward: Rp25.000 + 1 Level Point. Mau bantu? [Y/N]");
            } else if (qm.isQuestActive("q01_kuis_hunter")) {
                Quest q = qm.getQuest("q01_kuis_hunter");
                showDialogue(new String[]{
                    "Kating: 'Semangat dek! Progress kamu: " + q.getProgressText() + " Kuis Dadakan dikalahkan.'"
                });
            } else if (qm.isQuestActive("q02_flashdisk")) {
                showDialogue(new String[]{
                    "Kating: 'Tolong ambilkan flashdisk-ku di Kantin Teknik ya dek!'"
                });
            } else {
                showDialogue(new String[]{
                    "Kating: 'Tugas besar udah kelar belum, dek? Jangan sampai telat kumpul!'",
                    "Kating: 'Kalau IPK-mu di bawah 2.0, siap-siap hadapi remedi dari Dosen!'"
                });
            }
            return;
        }

        // --- DOSEN NPC ---
        if (dist(playerX, playerY, dosenX, dosenY) < interactRange) {
            if (qm.isQuestCompleted("q03_remedial") && !qm.isQuestClaimed("q03_remedial")) {
                String reward = qm.claimReward("q03_remedial");
                pm.setGpa(pm.getGpa() + 0.1);
                showDialogue(new String[]{
                    "Dosen: 'Impressive. Kamu berhasil melewati remedial. IPK-mu bertambah!'",
                    reward != null ? reward : "Reward diberikan!"
                });
            } else if (pm.getGpa() < 3.0 && !qm.isQuestActive("q03_remedial") && !qm.isQuestCompleted("q03_remedial")) {
                // IPK rendah → Dosen kasih remedial (Boss Battle)
                showQuestOffer("q03_remedial",
                    "Dosen: 'IPK kamu di bawah 3.0! Tidak acceptable!'",
                    "Kamu harus menghadapi Tugas Akhir dan Revisi Dosen sekarang!",
                    "Reward: IPK+0.1, Rp30.000, +1 LP. Hadapi Ujian Remedial? [Y/N]");
            } else if (qm.isQuestActive("q03_remedial")) {
                showDialogue(new String[]{
                    "Dosen: 'Kamu belum menyelesaikan remedial-mu. Pergi hadapi Tugas Akhir!'"
                });
            } else {
                showDialogue(new String[]{
                    "Dosen: 'Proposal skripsi kamu harus direvisi lagi. Terlalu klise.'",
                    "Dosen: 'Pertahankan IPK-mu di atas 3.0 agar tidak kena remedial!'"
                });
            }
            return;
        }

        // --- LOKER KAMPUS ---
        if (dist(playerX, playerY, storageX, storageY) < interactRange) {
            int amount = (int) (50000 * (pm.getGpa() / 4.0));
            pm.setUangJajan(pm.getUangJajan() + amount);
            showDialogue(new String[]{
                String.format("Loker: Kamu menemukan uang kiriman Rp%,d! (Bonus IPK: %.2f)", amount, pm.getGpa())
            });
            storageX = -100f; // Loker bisa hanya sekali per sesi
            return;
        }

        // --- IBU KANTIN ---
        if (mapId == 1 && dist(playerX, playerY, ibuKantinX, ibuKantinY) < interactRange) {
            gsm.push(new ShopState(gsm, 0));
            return;
        }

        // --- LOKER FLASHDISK (KANTIN) ---
        if (mapId == 1 && dist(playerX, playerY, kantinStorageX, kantinStorageY) < interactRange) {
            if (qm.isQuestActive("q02_flashdisk") && !qm.isQuestCompleted("q02_flashdisk")) {
                pm.getQuestItemsInventory().add("Flashdisk Skripsi");
                qm.notifyItemCollected("Flashdisk Skripsi");
                showDialogue(new String[]{
                    "Kamu menemukan Flashdisk Skripsi milik Kating!",
                    "Item ditambahkan ke Quest Items. Kembalikan ke Kating di Kampus!"
                });
            } else {
                showDialogue(new String[]{"Hanya sebuah loker kosong."});
            }
            return;
        }

        // --- ABANG ITC ---
        if (mapId == 3 && dist(playerX, playerY, abangX, abangY) < interactRange) {
            gsm.push(new ShopState(gsm, 1));
            return;
        }
    }

    private void showDialogue(String[] lines) {
        this.dialogueLines = lines;
        this.dialoguePage = 0;
        this.isDialogueActive = true;
        this.waitingQuestChoice = false;
    }

    private void showQuestOffer(String questId, String... lines) {
        this.dialogueLines = lines;
        this.dialoguePage = 0;
        this.isDialogueActive = true;
        this.pendingQuestId = questId;
        this.waitingQuestChoice = false;
        // Halaman terakhir akan menampilkan pilihan Y/N
    }

    private float dist(float x1, float y1, float x2, float y2) {
        float dx = x2 - x1, dy = y2 - y1;
        return (float) Math.sqrt(dx * dx + dy * dy);
    }

    @Override
    public void update(float dt) {
        SessionManager.updateMapInfo(mapId, mapName);
        SessionManager.updatePlayerPosition(playerX, playerY);

        // Update Map Enemies AI
        Iterator<MapEnemy> it = mapEnemies.iterator();
        while (it.hasNext()) {
            MapEnemy me = it.next();
            if (me.defeated) { it.remove(); continue; }
            me.update(playerX, playerY, dt);

            // Collision check: jika musuh menyentuh pemain, trigger combat
            if (me.distanceTo(playerX, playerY) < 28f && !isDialogueActive) {
                pendingVictoryEnemyId = me.id;
                me.defeated = true; // Tandai dulu (akan dihapus siklus berikutnya)
                gsm.push(new CombatState(gsm, me.type));
                return;
            }
        }

        // Cek pesan quest completion dari QuestManager
        String questMsg = QuestManager.getInstance().pollCompletionMessage();
        if (questMsg != null) {
            showDialogue(new String[]{questMsg});
        }

        // Map boundaries & transitions
        if (playerX < 0) {
            if (mapId == 1) gsm.set(new ExplorationState(gsm, 0, 750f, playerY));
            else playerX = 0;
        }
        if (playerX > 800 - 32) {
            if (mapId == 0) gsm.set(new ExplorationState(gsm, 1, 10f, playerY));
            else playerX = 800 - 32;
        }
        if (playerY < 0) {
            if (mapId == 2) gsm.set(new ExplorationState(gsm, 0, playerX, 550f));
            else if (mapId == 0) gsm.set(new ExplorationState(gsm, 3, playerX, 550f));
            else playerY = 0;
        }
        if (playerY > 600 - 32) {
            if (mapId == 0) gsm.set(new ExplorationState(gsm, 2, playerX, 10f));
            else if (mapId == 3) gsm.set(new ExplorationState(gsm, 0, playerX, 10f));
            else playerY = 600 - 32;
        }
    }

    @Override
    public void render(SpriteBatch sb) {
        Gdx.gl.glClearColor(bgColorR, bgColorG, bgColorB, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Draw Map Enemies
        for (MapEnemy me : mapEnemies) {
            if (me.defeated) continue;
            shapeRenderer.setColor(me.colorR, me.colorG, me.colorB, 1f);
            shapeRenderer.rect(me.x, me.y, 28, 28);
            // Danger indicator (pulse tidak bisa tanpa delta di render, tapi bisa pakai warna tetap)
        }

        // Draw Player
        shapeRenderer.setColor(0.2f, 0.5f, 1f, 1f);
        shapeRenderer.rect(playerX, playerY, 32, 32);
        
        // Draw Map-specific objects
        if (mapId == 0) {
            shapeRenderer.setColor(1f, 0.6f, 0.2f, 1f); shapeRenderer.rect(katingX, katingY, 32, 32); // Kating
            shapeRenderer.setColor(0.8f, 0.2f, 0.2f, 1f); shapeRenderer.rect(dosenX, dosenY, 32, 32); // Dosen
            if (storageX > 0) { shapeRenderer.setColor(0.8f, 0.8f, 0.2f, 1f); shapeRenderer.rect(storageX, storageY, 32, 32); } // Loker
        } else if (mapId == 1) {
            shapeRenderer.setColor(0.9f, 0.4f, 0.4f, 1f); shapeRenderer.rect(ibuKantinX, ibuKantinY, 32, 32);
            shapeRenderer.setColor(0.6f, 0.5f, 0.2f, 1f); shapeRenderer.rect(kantinStorageX, kantinStorageY, 28, 28); // Loker Flashdisk
        } else if (mapId == 2) {
            shapeRenderer.setColor(0.4f, 0.3f, 0.1f, 1f); shapeRenderer.rect(200f, 400f, 128, 32);
        } else if (mapId == 3) {
            shapeRenderer.setColor(0.3f, 0.7f, 0.9f, 1f); shapeRenderer.rect(abangX, abangY, 32, 32);
        }

        // Dialogue box background
        if (isDialogueActive) {
            shapeRenderer.setColor(0f, 0f, 0f, 0.88f);
            shapeRenderer.rect(30, 30, 740, 120);
        }

        shapeRenderer.end();

        sb.begin();
        // Map Name & Directions
        font.setColor(Color.WHITE);
        font.draw(sb, mapName, 20, 585);

        if (mapId == 0) {
            smallFont.setColor(Color.GRAY);
            smallFont.draw(sb, "-> Kantin", 740, 300);
            smallFont.draw(sb, "^ Perpus", 360, 590);
            smallFont.draw(sb, "v ITC Depok", 340, 18);
        } else if (mapId == 3) {
            smallFont.setColor(Color.GRAY);
            smallFont.draw(sb, "^ Kampus Utama", 290, 590);
        } else if (mapId == 1) {
            smallFont.setColor(Color.GRAY);
            smallFont.draw(sb, "<- Kampus", 10, 300);
        }

        // Draw NPC Names
        font.setColor(Color.ORANGE);
        if (mapId == 0) {
            font.draw(sb, "Kating [E]", katingX - 10, katingY + 50);
            font.draw(sb, "Dosen [E]", dosenX - 5, dosenY + 50);
            if (storageX > 0) font.draw(sb, "Loker [E]", storageX - 5, storageY + 50);
        } else if (mapId == 1) {
            font.draw(sb, "Ibu Kantin [E]", ibuKantinX - 25, ibuKantinY + 50);
            font.draw(sb, "Loker Kating [E]", kantinStorageX - 20, kantinStorageY + 45);
        } else if (mapId == 3) {
            font.draw(sb, "Abang ITC [E]", abangX - 25, abangY + 50);
        }

        // Draw Map Enemy names (above sprite)
        for (MapEnemy me : mapEnemies) {
            if (me.defeated) continue;
            font.setColor(me.colorR, me.colorG, me.colorB, 1f);
            font.draw(sb, "!" + me.displayName, me.x - 20, me.y + 45);
        }

        // Active Quests HUD
        List<Quest> activeQuests = QuestManager.getInstance().getActiveQuests();
        if (!activeQuests.isEmpty()) {
            smallFont.setColor(Color.CYAN);
            smallFont.draw(sb, "QUEST AKTIF:", 600, 575);
            int qY = 555;
            for (Quest q : activeQuests) {
                smallFont.setColor(q.isCompleted() ? Color.GREEN : Color.YELLOW);
                smallFont.draw(sb, "• " + q.title + " [" + q.getProgressText() + "]", 600, qY);
                qY -= 18;
            }
        }

        // Dialogue rendering
        if (isDialogueActive && dialogueLines != null && dialoguePage < dialogueLines.length) {
            font.setColor(Color.WHITE);
            font.draw(sb, dialogueLines[dialoguePage], 50, 125);

            boolean isLastPage = (dialoguePage == dialogueLines.length - 1);
            if (waitingQuestChoice || (isLastPage && pendingQuestId != null)) {
                waitingQuestChoice = true;
                font.setColor(Color.GREEN);
                font.draw(sb, "[Y] Terima    [N] Tolak", 560, 50);
            } else {
                font.setColor(Color.GRAY);
                font.draw(sb, "[ENTER/E] Lanjut", 600, 50);
            }
        }

        // Controls hint
        smallFont.setColor(Color.DARK_GRAY);
        if (!isDialogueActive) {
            smallFont.draw(sb, "[WASD/PANAH] Jalan  [SHIFT] Lari  [I/TAB] Status  [E] Interaksi  [ESC] Pause", 15, 18);
        }

        sb.end();
    }

    @Override
    public void dispose() {
        shapeRenderer.dispose();
        font.dispose();
        smallFont.dispose();
    }
}
