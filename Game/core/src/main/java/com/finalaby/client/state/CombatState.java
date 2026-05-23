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

import java.util.HashMap;
import java.util.Map;

public class CombatState extends State {
    private BitmapFont font;
    private ShapeRenderer shapeRenderer;
    private ParrySystem parrySystem;
    private PlayerManager playerManager;

    private Enemy enemy;
    private Map<Integer, CombatActionStrategy> strategies;
    
    private String combatStatus;
    
    private enum TurnState {
        PLAYER_CHOOSE,
        ENEMY_ATTACKING,
        POST_ATTACK
    }
    
    private TurnState currentTurn = TurnState.PLAYER_CHOOSE;

    public CombatState(GameStateManager gsm) {
        super(gsm);
        font = new BitmapFont();
        font.getData().setScale(1.2f);
        shapeRenderer = new ShapeRenderer();
        parrySystem = new ParrySystem();
        playerManager = PlayerManager.getInstance();

        strategies = new HashMap<>();
        strategies.put(Input.Keys.NUM_1, new BugExploitStrategy());
        strategies.put(Input.Keys.NUM_2, new PromptEngStrategy());
        strategies.put(Input.Keys.NUM_3, new BasicAttackStrategy());
        strategies.put(Input.Keys.NUM_4, new DatabaseQueryStrategy());
        strategies.put(Input.Keys.NUM_5, new StackOverflowStrategy());

        enemy = EnemyFactory.createEnemy(EnemyFactory.EnemyType.TUGAS_AKHIR);
        combatStatus = enemy.getName() + " menantang Yusri!";
    }

    private void tryExecuteStrategy(int keycode) {
        CombatActionStrategy strategy = strategies.get(keycode);
        if (strategy != null) {
            combatStatus = strategy.execute(playerManager, enemy);
            if (!combatStatus.contains("Kafein tidak cukup") && !combatStatus.contains("Butuh")) {
                checkPostAction();
            }
        }
    }

    @Override
    public void handleInput() {
        if (currentTurn == TurnState.PLAYER_CHOOSE) {
            // Escape/Bolos
            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                playerManager.setGpa(playerManager.getGpa() - 0.1);
                combatStatus = String.format("Yusri memilih bolos kuliah! IPK jatuh ke %.2f. Tekan [SPACE] untuk keluar.", playerManager.getGpa());
                currentTurn = TurnState.POST_ATTACK;
                return;
            }

            if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) {
                tryExecuteStrategy(Input.Keys.NUM_1);
            }

            if (playerManager.getPromptEngLevel() > 0 && Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)) {
                tryExecuteStrategy(Input.Keys.NUM_2);
            }

            if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3)) {
                tryExecuteStrategy(Input.Keys.NUM_3);
            }

            if (playerManager.getDatabaseQueryLevel() > 0 && Gdx.input.isKeyJustPressed(Input.Keys.NUM_4)) {
                tryExecuteStrategy(Input.Keys.NUM_4);
            }

            if (playerManager.getStackOverflowLevel() > 0 && Gdx.input.isKeyJustPressed(Input.Keys.NUM_5)) {
                tryExecuteStrategy(Input.Keys.NUM_5);
            }
        } 
        else if (currentTurn == TurnState.ENEMY_ATTACKING) {
            parrySystem.handleInput();
        }
        else if (currentTurn == TurnState.POST_ATTACK) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
                gsm.pop(); // Kembali ke map eksplorasi
            }
        }
    }

    private void checkPostAction() {
        if (enemy.isDead()) {
            triggerVictory();
        } else {
            // Karena hanya ada Yusri di party, setelah bertindak giliran musuh langsung membalas
            triggerEnemyTurn();
        }
    }

    private void triggerEnemyTurn() {
        currentTurn = TurnState.ENEMY_ATTACKING;
        
        // --- SISTEM STRES PARRY DINAMIS ---
        float healthPct = (float) playerManager.getMentalHealth() / playerManager.getMaxMentalHealth();
        float stressFactor = 1.0f - healthPct;
        float dynamicSpeed = enemy.getBaseParrySpeed() + (stressFactor * 60f);

        combatStatus = String.format("%s menyerang! (%d Hits)!\n" +
                                     "Siap PARRY [SPACE]! Kecepatan Parry: %.0f%% (Stress Factor)", 
                                     enemy.getName(), enemy.getRequiredParryHits(),
                                     (dynamicSpeed / 120f) * 100);
                                     
        parrySystem.startSequence(enemy.getRequiredParryHits(), dynamicSpeed, 400f, 350f);
    }

    private void triggerVictory() {
        currentTurn = TurnState.POST_ATTACK;
        
        // Kenaikan IPK (GPA)
        playerManager.setGpa(playerManager.getGpa() + 0.05);

        // Hadiah Uang Jajan, dikalikan pengali GPA!
        int baseReward = 20000;
        int cashReward = (int) (baseReward * (playerManager.getGpa() / 4.0));
        playerManager.setUangJajan(playerManager.getUangJajan() + cashReward);

        // Hadiah Poin Progres
        playerManager.setLevelPoints(playerManager.getLevelPoints() + 1);
        playerManager.setSkillPoints(playerManager.getSkillPoints() + 1);

        combatStatus = String.format("%s Selesai!\n" +
                                     "Hadiah: +1 LP, +1 SP, +Rp%,d Jajan (Berdasarkan IPK Yusri: %.2f).\n" +
                                     "Tekan [SPACE] untuk kembali penjelajahan.", 
                                     enemy.getName(), cashReward, playerManager.getGpa());
    }

    @Override
    public void update(float dt) {
        if (currentTurn == TurnState.ENEMY_ATTACKING) {
            parrySystem.update(dt);
            if (parrySystem.isFinished()) {
                parrySystem.resetFinish();
                
                // Kalkulasi Damage
                int totalDamage = enemy.getBaseDamage(); 
                int parried = parrySystem.getSuccessfulParries();
                int actualDamage = totalDamage - (parried * 10);
                
                playerManager.takeDamage(actualDamage);
                
                if (parrySystem.canCounterAttack()) {
                    // Counter Attack berhasil karena perfect parry!
                    enemy.takeDamage(15);
                    if (enemy.isDead()) {
                        triggerVictory();
                    } else {
                        combatStatus = "PERFECT PARRY! Yusri menghindari Stres dan meluncurkan Counter-Attack!\n" +
                                       "Dealt 15 DMG. Tekan [SPACE] untuk lanjut.";
                        currentTurn = TurnState.POST_ATTACK;
                    }
                } else {
                    combatStatus = "Yusri terkena serangan! Take " + actualDamage + " MH Damage.\n" +
                                   "(Berhasil Parry " + parried + "/" + enemy.getRequiredParryHits() + "). Tekan [SPACE] untuk lanjut.";
                    currentTurn = TurnState.POST_ATTACK;
                }
                
                if (playerManager.getMentalHealth() <= 0) {
                    combatStatus = "MENTAL HEALTH HABIS (Burnout)! Game Over.\nTekan [SPACE] untuk keluar.";
                    currentTurn = TurnState.POST_ATTACK;
                }
            }
        }
    }

    @Override
    public void render(SpriteBatch sb) {
        Gdx.gl.glClearColor(0.12f, 0.12f, 0.16f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (currentTurn == TurnState.ENEMY_ATTACKING) {
            parrySystem.render(shapeRenderer);
        }

        sb.begin();
        font.draw(sb, "--- ARENA COMBAT MAHASISWA ---", 260, 570);
        font.draw(sb, "Yusri Mental Health (Sanity) : " + playerManager.getMentalHealth() + " / " + playerManager.getMaxMentalHealth(), 50, 500);
        font.draw(sb, "Yusri Persediaan Kafein (MP) : " + playerManager.getKafein() + " / " + playerManager.getMaxKafein(), 50, 470);
        font.draw(sb, enemy.getName() + " MH               : " + enemy.getCurrentHealth() + " / " + enemy.getMaxHealth(), 450, 500);

        font.draw(sb, combatStatus, 100, 290);

        if (currentTurn == TurnState.PLAYER_CHOOSE && !enemy.isDead()) {
            font.setColor(Color.YELLOW);
            font.draw(sb, ">> GILIRAN: Yusri (Teknik Komputer Mage) <<", 200, 215);
            font.setColor(Color.WHITE);

            int optionY = 175;
            font.draw(sb, "[1] Bug Exploit (Tier 1 Skill)   [Cost: 15 Kafein] - DMG: Magic 5-hits", 80, optionY);
            optionY -= 30;

            if (playerManager.getPromptEngLevel() > 0) {
                font.draw(sb, "[2] Prompt Engineering (Tier 1) [Cost: 10 Kafein] - Heals +Sanitas/MH", 80, optionY);
                optionY -= 30;
            }

            font.draw(sb, "[3] Use Your Brain (Basic Attack) [Cost:  0 Kafein] - DMG: Magic Sedang", 80, optionY);
            optionY -= 30;

            if (playerManager.getDatabaseQueryLevel() > 0) {
                font.draw(sb, "[4] Database Query (Tier 2 Skill) [Cost: 25 Kafein] - DMG: High AoE", 80, optionY);
                optionY -= 30;
            }

            if (playerManager.getStackOverflowLevel() > 0) {
                font.draw(sb, "[5] Stack Overflow (Tier 3 Ulti)  [Cost: 35 Kafein] - DMG: Massive Ultimate", 80, optionY);
                optionY -= 30;
            }

            font.draw(sb, "[ESC] Kabur Bolos (Penalti IPK!)", 80, optionY);
        } else if (currentTurn == TurnState.POST_ATTACK) {
            font.draw(sb, ">> Tekan [SPACE] untuk kembali ke penjelajahan <<", 200, 110);
        }
        sb.end();
    }

    @Override
    public void dispose() {
        font.dispose();
        shapeRenderer.dispose();
    }
}
