package com.finalaby.client.state;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.finalaby.client.combat.ParrySystem;
import com.finalaby.client.model.PlayerManager;
import com.finalaby.client.pattern.factory.Enemy;
import com.finalaby.client.pattern.factory.EnemyFactory;
import com.finalaby.client.pattern.strategy.*;
import com.finalaby.client.quest.QuestManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CombatState extends State {
    private BitmapFont font;
    private BitmapFont smallFont;
    private ShapeRenderer shapeRenderer;
    private ParrySystem parrySystem;
    private PlayerManager playerManager;

    private List<Enemy> enemies;
    private EnemyFactory.EnemyType enemyType;
    private Map<String, CombatActionStrategy> strategies;
    
    private String combatStatus;
    private boolean playerWon = false;
    private boolean playerLost = false;

    private enum TurnState {
        PLAYER_CHOOSE,
        SELECT_TARGET,
        INVENTORY,
        DELAY,
        ENEMY_ATTACKING,
        POST_ATTACK
    }
    
    private TurnState currentTurn = TurnState.PLAYER_CHOOSE;
    private TurnState nextTurnState = TurnState.PLAYER_CHOOSE;
    private float delayTimer = 0f;
    private int selectedTargetIndex = 0;
    private int selectedSkillKey = -1;
    private int currentEnemyTurnIndex = 0;
    private int inventorySelectedIndex = 0;

    /** Default constructor: selalu digunakan dari tombol F untuk debug */
    public CombatState(GameStateManager gsm) {
        this(gsm, EnemyFactory.EnemyType.KUIS_DADAKAN);
    }

    /** Constructor utama: digunakan oleh MapEnemy collision */
    public CombatState(GameStateManager gsm, EnemyFactory.EnemyType enemyType) {
        super(gsm);
        this.enemyType = enemyType;

        font = new BitmapFont();
        font.getData().setScale(1.2f);
        smallFont = new BitmapFont();
        smallFont.getData().setScale(0.95f);
        shapeRenderer = new ShapeRenderer();
        parrySystem = new ParrySystem();
        playerManager = PlayerManager.getInstance();

        strategies = new HashMap<>();
        strategies.put("Bug Exploit", new BugExploitStrategy());
        strategies.put("Prompt Eng", new PromptEngStrategy());
        strategies.put("Basic Attack", new BasicAttackStrategy());
        strategies.put("Database Query", new DatabaseQueryStrategy());
        strategies.put("Stack Overflow", new StackOverflowStrategy());

        enemies = new ArrayList<>();
        int count = 1 + (int)(Math.random() * 3); // 1 to 3 enemies
        for(int i = 0; i < count; i++) {
            enemies.add(EnemyFactory.createEnemy(enemyType));
        }

        combatStatus = enemies.size() + "x \"" + enemies.get(0).getName() + "\" menantang Yusri! Pilih aksimu!";
    }

    public boolean isPlayerWon() { return playerWon; }
    public boolean isPlayerLost() { return playerLost; }
    
    private boolean areAllEnemiesDead() {
        for (Enemy e : enemies) {
            if (!e.isDead()) return false;
        }
        return true;
    }
    
    private int getAliveEnemyCount() {
        int c = 0;
        for (Enemy e : enemies) {
            if (!e.isDead()) c++;
        }
        return c;
    }

    private void prepareTargetSelection(String skillName) {
        CombatActionStrategy strategy = strategies.get(skillName);
        if (strategy == null || !strategy.isPlayable(playerManager)) {
            // just to show the not playable msg
            if (strategy != null) {
                combatStatus = strategy.execute(playerManager, enemies.get(0), enemies);
            }
            return;
        }
        
        selectedSkillName = skillName;
        
        // If it's DatabaseQuery (AoE) or PromptEng (Heal), we don't need to select a target
        if (skillName.equals("Database Query") || skillName.equals("Prompt Eng")) {
            executeSelectedSkill(enemies.get(0)); // target doesn't matter for AoE/Heal
        } else {
            // Need target
            selectedTargetIndex = 0;
            // Find first alive
            while(selectedTargetIndex < enemies.size() && enemies.get(selectedTargetIndex).isDead()) {
                selectedTargetIndex++;
            }
            currentTurn = TurnState.SELECT_TARGET;
            combatStatus = "Pilih target musuh (W/S/UP/DOWN) lalu tekan [ENTER]!";
        }
    }

    private String selectedSkillName = "";

    private void executeSelectedSkill(Enemy target) {
        CombatActionStrategy strategy = strategies.get(selectedSkillName);
        if (strategy != null) {
            combatStatus = strategy.execute(playerManager, target, enemies);
            
            // Set delay before enemy attacks
            currentTurn = TurnState.DELAY;
            delayTimer = 1.2f;
            
            if (areAllEnemiesDead()) {
                nextTurnState = TurnState.POST_ATTACK;
            } else {
                nextTurnState = TurnState.ENEMY_ATTACKING;
                currentEnemyTurnIndex = 0;
            }
        }
    }

    @Override
    public void handleInput() {
        if (currentTurn == TurnState.PLAYER_CHOOSE) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                playerManager.setGpa(playerManager.getGpa() - 0.1);
                combatStatus = String.format(
                    "Yusri memilih kabur! IPK jatuh ke %.2f.\nTekan [SPACE] untuk keluar.", 
                    playerManager.getGpa());
                currentTurn = TurnState.POST_ATTACK;
                return;
            }

            if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) prepareTargetSelection("Basic Attack");
            
            List<String> eq = playerManager.getEquippedSkills();
            if (eq.size() > 0 && Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)) prepareTargetSelection(eq.get(0));
            if (eq.size() > 1 && Gdx.input.isKeyJustPressed(Input.Keys.NUM_3)) prepareTargetSelection(eq.get(1));
            if (eq.size() > 2 && Gdx.input.isKeyJustPressed(Input.Keys.NUM_4)) prepareTargetSelection(eq.get(2));
            
            if (Gdx.input.isKeyJustPressed(Input.Keys.I)) {
                currentTurn = TurnState.INVENTORY;
                inventorySelectedIndex = 0;
                combatStatus = "Pilih item untuk digunakan (W/S) lalu tekan [ENTER]. [ESC] untuk batal.";
            }
        } 
        else if (currentTurn == TurnState.SELECT_TARGET) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                currentTurn = TurnState.PLAYER_CHOOSE;
                combatStatus = "Pilih aksimu!";
                return;
            }
            if (Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.W)) {
                do {
                    selectedTargetIndex = (selectedTargetIndex - 1 + enemies.size()) % enemies.size();
                } while (enemies.get(selectedTargetIndex).isDead());
            }
            if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN) || Gdx.input.isKeyJustPressed(Input.Keys.S)) {
                do {
                    selectedTargetIndex = (selectedTargetIndex + 1) % enemies.size();
                } while (enemies.get(selectedTargetIndex).isDead());
            }
            if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
                executeSelectedSkill(enemies.get(selectedTargetIndex));
            }
        }
        else if (currentTurn == TurnState.INVENTORY) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                currentTurn = TurnState.PLAYER_CHOOSE;
                combatStatus = "Pilih aksimu!";
                return;
            }
            List<String> items = playerManager.getItemsInventory();
            if (!items.isEmpty()) {
                if (Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.W)) {
                    inventorySelectedIndex = (inventorySelectedIndex - 1 + items.size()) % items.size();
                }
                if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN) || Gdx.input.isKeyJustPressed(Input.Keys.S)) {
                    inventorySelectedIndex = (inventorySelectedIndex + 1) % items.size();
                }
                if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
                    String item = items.get(inventorySelectedIndex);
                    if (playerManager.useConsumableItem(item)) {
                        combatStatus = "Yusri menggunakan " + item + "!";
                        currentTurn = TurnState.DELAY;
                        delayTimer = 1.2f;
                        nextTurnState = TurnState.ENEMY_ATTACKING;
                        currentEnemyTurnIndex = 0;
                    } else {
                        combatStatus = "Gagal menggunakan " + item + " (Status Penuh).";
                    }
                }
            }
        }
        else if (currentTurn == TurnState.ENEMY_ATTACKING) {
            parrySystem.handleInput();
        }
        else if (currentTurn == TurnState.POST_ATTACK) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
                if (playerManager.getMentalHealth() <= 0) {
                    gsm.set(new GameOverState(gsm));
                } else {
                    gsm.pop();
                }
            }
        }
    }

    private void prepareNextEnemyTurn() {
        while (currentEnemyTurnIndex < enemies.size() && enemies.get(currentEnemyTurnIndex).isDead()) {
            currentEnemyTurnIndex++;
        }
        
        if (currentEnemyTurnIndex >= enemies.size()) {
            // All enemies have attacked
            currentTurn = TurnState.PLAYER_CHOOSE;
            combatStatus = "Giliranmu! Pilih aksimu!";
        } else {
            Enemy currentEnemy = enemies.get(currentEnemyTurnIndex);
            // AGI bonus
            int agi = playerManager.getTotalAgility();
            float agiParryBonus = Math.max(0, (agi - 10) / 2f) * 5f;

            float healthPct = (float) playerManager.getMentalHealth() / playerManager.getMaxMentalHealth();
            float stressFactor = 1.0f - healthPct;
            float dynamicSpeed = currentEnemy.getBaseParrySpeed() + (stressFactor * 60f);

            combatStatus = String.format(
                "\"%s\" (#%d) menyerang! (%d Hits)\n" +
                "Tekan [SPACE] untuk PARRY! Speed: %.0f%% | AGI Bonus: +%.0fms",
                currentEnemy.getName(), currentEnemyTurnIndex + 1, currentEnemy.getRequiredParryHits(),
                (dynamicSpeed / 120f) * 100, agiParryBonus);
                                         
            parrySystem.startSequence(currentEnemy.getRequiredParryHits(), dynamicSpeed, 400f, 350f);
        }
    }

    private void triggerVictory() {
        currentTurn = TurnState.POST_ATTACK;
        playerWon = true;

        for (int i=0; i<enemies.size(); i++) {
            QuestManager.getInstance().notifyKill(enemyType.name());
        }

        playerManager.setGpa(playerManager.getGpa() + 0.05);
        int baseReward = getBaseReward();
        int cashReward = (int) (baseReward * (playerManager.getGpa() / 4.0)) * enemies.size();
        playerManager.setUangJajan(playerManager.getUangJajan() + cashReward);
        
        int expReward = 50 * enemies.size();
        boolean levelUp = playerManager.gainExp(expReward);

        StringBuilder lootMessage = new StringBuilder();
        int chance = com.badlogic.gdx.math.MathUtils.random(1, 100);
        if (chance <= 30) {
            playerManager.getItemsInventory().add("Kopi Kapal Api");
            lootMessage.append("\nItem Drop: Kopi Kapal Api!");
        } else if (chance <= 45) {
            playerManager.getItemsInventory().add("Mie Instan");
            lootMessage.append("\nItem Drop: Mie Instan!");
        } else if (chance <= 50) {
            playerManager.getItemsInventory().add("Obat Puyeng");
            lootMessage.append("\nItem Drop: Obat Puyeng!");
        }

        String questMsg = QuestManager.getInstance().pollCompletionMessage();
        String questNote = questMsg != null ? "\n" + questMsg : "";

        combatStatus = String.format(
            "Musuh Dikalahkan!\n" +
            "Hadiah: +%d EXP, +Rp%,d (IPK: %.2f)%s%s%s\n" +
            "[SPACE] Kembali ke eksplorasi.",
            expReward, cashReward, playerManager.getGpa(), 
            (levelUp ? "\n*** LEVEL UP! LP+1, SP+1, Stats Full! ***" : ""),
            lootMessage.toString(), questNote);
    }

    private int getBaseReward() {
        switch (enemyType) {
            case KUIS_DADAKAN: return 10000;
            case DEADLINE_PRAKTIKUM: return 15000;
            case REVISI_DOSEN: return 20000;
            case TUGAS_AKHIR: return 30000;
            default: return 10000;
        }
    }

    @Override
    public void update(float dt) {
        if (currentTurn == TurnState.DELAY) {
            delayTimer -= dt;
            if (delayTimer <= 0) {
                if (nextTurnState == TurnState.ENEMY_ATTACKING) {
                    currentTurn = TurnState.ENEMY_ATTACKING;
                    prepareNextEnemyTurn();
                } else if (nextTurnState == TurnState.POST_ATTACK) {
                    triggerVictory();
                } else if (nextTurnState == TurnState.PLAYER_CHOOSE) {
                    currentTurn = TurnState.PLAYER_CHOOSE;
                    combatStatus = "Giliranmu! Pilih aksimu!";
                }
            }
        }
        else if (currentTurn == TurnState.ENEMY_ATTACKING) {
            parrySystem.update(dt);
            if (parrySystem.isFinished()) {
                parrySystem.resetFinish();
                
                Enemy currentEnemy = enemies.get(currentEnemyTurnIndex);
                int totalDamage = currentEnemy.getBaseDamage();
                int parried = parrySystem.getSuccessfulParries();
                int actualDamage = Math.max(0, totalDamage - (parried * 10));
                
                if (parrySystem.canCounterAttack()) {
                    actualDamage = 0;
                }
                
                playerManager.takeDamage(actualDamage);
                
                if (parrySystem.canCounterAttack()) {
                    int counterDmg = 15 + (playerManager.getTotalStrength() - 10);
                    currentEnemy.takeDamage(counterDmg);
                    combatStatus = String.format("PERFECT PARRY! Counter-Attack ke #%d: %d DMG!", currentEnemyTurnIndex+1, counterDmg);
                } else {
                    combatStatus = String.format("Yusri terkena serangan dari #%d! -%d MH.", currentEnemyTurnIndex+1, actualDamage);
                }
                
                if (playerManager.getMentalHealth() <= 0) {
                    playerLost = true;
                    combatStatus = "MENTAL HEALTH HABIS! BURNOUT! Tekan [SPACE].";
                    currentTurn = TurnState.POST_ATTACK;
                } else {
                    currentEnemyTurnIndex++;
                    currentTurn = TurnState.DELAY;
                    delayTimer = 1.2f;
                    
                    if (areAllEnemiesDead()) {
                        nextTurnState = TurnState.POST_ATTACK;
                    } else if (currentEnemyTurnIndex < enemies.size()) {
                        nextTurnState = TurnState.ENEMY_ATTACKING;
                    } else {
                        nextTurnState = TurnState.PLAYER_CHOOSE;
                    }
                }
            }
        }
    }

    @Override
    public void render(SpriteBatch sb) {
        Gdx.gl.glClearColor(0.05f, 0.05f, 0.1f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        
        // Player HP bar
        shapeRenderer.setColor(0.2f, 0.1f, 0.1f, 1f);
        shapeRenderer.rect(40, 495, 320, 18);
        float hpRatio = (float) playerManager.getMentalHealth() / playerManager.getMaxMentalHealth();
        shapeRenderer.setColor(Color.valueOf("E57373"));
        shapeRenderer.rect(40, 495, 320 * hpRatio, 18);
        // Player Kafein bar
        shapeRenderer.setColor(0.1f, 0.1f, 0.25f, 1f);
        shapeRenderer.rect(40, 470, 320, 18);
        float mpRatio = (float) playerManager.getKafein() / playerManager.getMaxKafein();
        shapeRenderer.setColor(Color.valueOf("64B5F6"));
        shapeRenderer.rect(40, 470, 320 * mpRatio, 18);
        
        // Enemy HP bars
        int i = 0;
        for (Enemy e : enemies) {
            if (e.isDead()) { i++; continue; }
            float ey = 495 - (i * 35);
            shapeRenderer.setColor(0.2f, 0.1f, 0.1f, 1f);
            shapeRenderer.rect(440, ey, 320, 18);
            float eHpRatio = (float) e.getCurrentHealth() / e.getMaxHealth();
            shapeRenderer.setColor(Color.valueOf("EF5350"));
            shapeRenderer.rect(440, ey, 320 * eHpRatio, 18);
            
            if (currentTurn == TurnState.SELECT_TARGET && selectedTargetIndex == i) {
                // Highlight target
                shapeRenderer.setColor(1f, 1f, 0f, 0.3f);
                shapeRenderer.rect(435, ey - 5, 330, 28);
            }
            i++;
        }
        shapeRenderer.end();

        if (currentTurn == TurnState.ENEMY_ATTACKING) {
            parrySystem.render(shapeRenderer);
        }

        sb.begin();
        font.setColor(Color.valueOf("4FC3F7"));
        font.draw(sb, "--- ARENA COMBAT MAHASISWA ---", 230, 575);

        // Player stats
        font.setColor(Color.valueOf("E57373"));
        font.draw(sb, "Yusri MH: " + playerManager.getMentalHealth() + "/" + playerManager.getMaxMentalHealth(), 40, 520);
        font.setColor(Color.valueOf("64B5F6"));
        font.draw(sb, "Kafein: " + playerManager.getKafein() + "/" + playerManager.getMaxKafein(), 40, 492);

        // Stat line
        smallFont.setColor(Color.GRAY);
        smallFont.draw(sb, String.format("STR:%d INT:%d AGI:%d LUK:%d | Senjata: %s",
            playerManager.getTotalStrength(), playerManager.getTotalIntelligence(),
            playerManager.getTotalAgility(), playerManager.getTotalLuck(),
            playerManager.getEquippedWeapon()), 40, 460);

        // Enemy stats
        i = 0;
        for (Enemy e : enemies) {
            if (e.isDead()) { i++; continue; }
            float ey = 495 - (i * 35);
            font.setColor(Color.valueOf("EF5350"));
            font.draw(sb, e.getName() + " #" + (i+1) + " HP: " + e.getCurrentHealth() + "/" + e.getMaxHealth(), 440, ey + 25);
            
            if (currentTurn == TurnState.SELECT_TARGET && selectedTargetIndex == i) {
                font.setColor(Color.YELLOW);
                font.draw(sb, "<-- TARGET", 765, ey + 25);
            }
            i++;
        }

        // Combat status
        font.setColor(Color.YELLOW);
        font.draw(sb, combatStatus, 60, 380);

        if (currentTurn == TurnState.PLAYER_CHOOSE && !areAllEnemiesDead()) {
            font.setColor(Color.GREEN);
            font.draw(sb, ">> Giliran YUSRI — Pilih Aksi <<", 200, 290);
            font.setColor(Color.WHITE);

            int optY = 255;
            font.draw(sb, "[1] Basic Attack (Free)", 60, optY); optY -= 28;

            List<String> eq = playerManager.getEquippedSkills();
            for (int k = 0; k < eq.size(); k++) {
                String sk = eq.get(k);
                String cost = "";
                if (sk.equals("Bug Exploit")) cost = Math.max(5, 15 - (playerManager.getTotalAgility()-10)/3) + " Kafein";
                else if (sk.equals("Prompt Eng")) cost = "10 Kafein";
                else if (sk.equals("Database Query")) cost = "25 Kafein";
                else if (sk.equals("Stack Overflow")) cost = "40 Kafein";
                font.draw(sb, "[" + (k+2) + "] " + sk + " — Cost: " + cost, 60, optY); optY -= 28;
            }
            
            font.setColor(Color.ORANGE);
            font.draw(sb, "[I] Buka Tas (Gunakan Item)", 60, optY); optY -= 28;
            font.setColor(Color.WHITE);
            
            font.draw(sb, "[ESC] Kabur (IPK -0.1)", 60, optY);
        } else if (currentTurn == TurnState.INVENTORY) {
            font.setColor(Color.ORANGE);
            font.draw(sb, ">> INVENTORY KONSUMSI <<", 200, 290);
            font.setColor(Color.WHITE);
            
            int optY = 255;
            List<String> items = playerManager.getItemsInventory();
            if (items.isEmpty()) {
                font.draw(sb, "(Tas Kosong)", 60, optY);
            } else {
                for (int k = 0; k < items.size(); k++) {
                    if (k == inventorySelectedIndex) {
                        font.setColor(Color.YELLOW);
                        font.draw(sb, ">> " + items.get(k) + " <<", 60, optY);
                    } else {
                        font.setColor(Color.LIGHT_GRAY);
                        font.draw(sb, "   " + items.get(k), 60, optY);
                    }
                    optY -= 28;
                }
            }
        } else if (currentTurn == TurnState.POST_ATTACK) {
            font.setColor(Color.CYAN);
            if (playerLost) {
                font.draw(sb, ">> MENTAL HEALTH HABIS! Tekan [SPACE] <<", 160, 110);
            } else {
                font.draw(sb, ">> Tekan [SPACE] untuk kembali ke penjelajahan <<", 160, 110);
            }
        }
        sb.end();
    }

    @Override
    public void dispose() {
        font.dispose();
        smallFont.dispose();
        shapeRenderer.dispose();
    }
}
