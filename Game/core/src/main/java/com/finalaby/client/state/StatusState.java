package com.finalaby.client.state;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.finalaby.client.model.PlayerManager;

import com.finalaby.client.pattern.observer.PlayerObserver;
import java.util.List;

public class StatusState extends State implements PlayerObserver {
    private BitmapFont titleFont;
    private BitmapFont font;
    private BitmapFont sectionFont;
    private ShapeRenderer shapeRenderer;
    private PlayerManager pm;

    private int activeTab = 0; // 0: STATUS & PROGRESS, 1: INVENTORY & EQUIPMENT
    private int selectedItemIndex = 0;
    private String actionFeedback = "Tekan [TAB/ESC] untuk kembali ke game.";

    public StatusState(GameStateManager gsm) {
        super(gsm);
        this.pm = PlayerManager.getInstance();

        titleFont = new BitmapFont();
        titleFont.getData().setScale(1.6f);
        titleFont.setColor(Color.CYAN);

        font = new BitmapFont();
        font.getData().setScale(1.1f);

        sectionFont = new BitmapFont();
        sectionFont.getData().setScale(1.3f);
        sectionFont.setColor(Color.ORANGE);

        shapeRenderer = new ShapeRenderer();
        
        this.pm.attach(this);
    }

    @Override
    public void onPlayerStatusChanged() {
        // UI can flash or show an indicator when stats change.
        // For now, it will simply re-render correctly because the render method fetches data from pm.
        // We can add a subtle feedback message if we want, but typically it just means we are updated.
        System.out.println("StatusState notified of PlayerManager status change.");
    }

    @Override
    public void handleInput() {
        // Tab switching
        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT) || Gdx.input.isKeyJustPressed(Input.Keys.A)) {
            activeTab = 0;
            selectedItemIndex = 0;
            actionFeedback = "Beralih ke tab: DATA MAHASISWA & PROGRESI.";
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT) || Gdx.input.isKeyJustPressed(Input.Keys.D)) {
            activeTab = 1;
            selectedItemIndex = 0;
            actionFeedback = "Beralih ke tab: INVENTARIS BARANG & PERALATAN.";
        }

        // Close menu
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) || Gdx.input.isKeyJustPressed(Input.Keys.TAB) || Gdx.input.isKeyJustPressed(Input.Keys.I)) {
            gsm.pop();
            return;
        }

        if (activeTab == 0) {
            // Atribut Point Allocations (LP)
            if (pm.getLevelPoints() > 0) {
                if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) {
                    if (pm.allocateLevelPoint("STR")) {
                        actionFeedback = "Strength (STR) meningkat! Sisa LP: " + pm.getLevelPoints();
                    }
                }
                if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)) {
                    if (pm.allocateLevelPoint("INT")) {
                        actionFeedback = "Intelligence (INT) meningkat! Sisa LP: " + pm.getLevelPoints();
                    }
                }
                if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3)) {
                    if (pm.allocateLevelPoint("AGI")) {
                        actionFeedback = "Agility (AGI) meningkat! Sisa LP: " + pm.getLevelPoints();
                    }
                }
                if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_4)) {
                    if (pm.allocateLevelPoint("LUK")) {
                        actionFeedback = "Luck (LUK) meningkat! Sisa LP: " + pm.getLevelPoints();
                    }
                }
            }

            // Skill Tree Upgrades (SP)
            if (pm.getSkillPoints() > 0) {
                if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_5)) {
                    actionFeedback = pm.upgradeSkillTree("bug_exploit");
                }
                if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_6)) {
                    actionFeedback = pm.upgradeSkillTree("prompt_eng");
                }
                if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_7)) {
                    actionFeedback = pm.upgradeSkillTree("database_query");
                }
                if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_8)) {
                    actionFeedback = pm.upgradeSkillTree("overclocking");
                }
                if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_9)) {
                    actionFeedback = pm.upgradeSkillTree("stack_overflow");
                }
            }
        } else {
            // Inventory navigation & consumption
            List<String> items = pm.getItemsInventory();
            if (!items.isEmpty()) {
                if (Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.W)) {
                    selectedItemIndex--;
                    if (selectedItemIndex < 0) {
                        selectedItemIndex = items.size() - 1;
                    }
                }
                if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN) || Gdx.input.isKeyJustPressed(Input.Keys.S)) {
                    selectedItemIndex++;
                    if (selectedItemIndex >= items.size()) {
                        selectedItemIndex = 0;
                    }
                }
                if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
                    String itemName = items.get(selectedItemIndex);
                    boolean used = pm.useConsumableItem(itemName);
                    if (used) {
                        actionFeedback = "Menggunakan " + itemName + "! Efek pemulihan diterapkan.";
                        if (selectedItemIndex >= items.size() && !items.isEmpty()) {
                            selectedItemIndex = items.size() - 1;
                        }
                    } else {
                        actionFeedback = itemName + " gagal digunakan. Atribut sudah penuh!";
                    }
                }
            }
        }
    }

    private String getGpaStatus(double gpa) {
        if (gpa >= 3.5) return "Dengan Pujian (Cum Laude) - Beasiswa Maksimal";
        if (gpa >= 3.0) return "Sangat Memuaskan - Uang Jajan Normal";
        if (gpa >= 2.0) return "Memuaskan - Rawan Peringatan Akademik";
        return "Terancam Drop Out (DO) - Rawan Dikirim Pulang!";
    }

    @Override
    public void update(float dt) {
        // Paused state, no physics to update
    }

    @Override
    public void render(SpriteBatch sb) {
        // Dark glassmorphism blend
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        
        // Main panel
        shapeRenderer.setColor(0.04f, 0.06f, 0.12f, 0.9f);
        shapeRenderer.rect(50, 40, 700, 520);

        // Header panel
        shapeRenderer.setColor(0.08f, 0.15f, 0.25f, 0.6f);
        shapeRenderer.rect(70, 485, 660, 55);

        // Unselected Tab Backgrounds
        shapeRenderer.setColor(0.06f, 0.1f, 0.18f, 0.7f);
        shapeRenderer.rect(70, 435, 325, 40);
        shapeRenderer.rect(405, 435, 325, 40);

        // Selected Tab Highlight
        shapeRenderer.setColor(0.1f, 0.35f, 0.7f, 0.85f);
        if (activeTab == 0) {
            shapeRenderer.rect(70, 435, 325, 40);
        } else {
            shapeRenderer.rect(405, 435, 325, 40);
        }

        // Content panels (Left & Right)
        shapeRenderer.setColor(0.05f, 0.08f, 0.15f, 0.6f);
        shapeRenderer.rect(70, 110, 325, 310);
        shapeRenderer.rect(405, 110, 325, 310);

        // Footer feedback panel
        shapeRenderer.setColor(0.07f, 0.12f, 0.22f, 0.7f);
        shapeRenderer.rect(70, 55, 660, 45);

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        // Render Text
        sb.begin();

        // Header Text
        titleFont.draw(sb, "PORTAL AKADEMIK MAHASISWA - UNIVERSITAS ABY", 100, 520);

        // Tabs labels
        font.setColor(activeTab == 0 ? Color.WHITE : Color.LIGHT_GRAY);
        font.draw(sb, "[A] DATA MAHASISWA & PROGRESI", 120, 460);
        font.setColor(activeTab == 1 ? Color.WHITE : Color.LIGHT_GRAY);
        font.draw(sb, "[D] INVENTARIS BARANG & PERALATAN", 450, 460);

        // Footer Feedback Text
        font.setColor(Color.YELLOW);
        font.draw(sb, actionFeedback, 90, 83);

        if (activeTab == 0) {
            // TAB 0: STATUS & PROGRESS
            
            // Left Panel (Player Info & Primary Stats)
            sectionFont.draw(sb, "BIODATA & RPG STATS", 90, 400);
            
            font.setColor(Color.WHITE);
            font.draw(sb, "Nama  : Yusri", 90, 370);
            font.draw(sb, "Kelas : Teknik Komputer (IT Mage)", 90, 345);
            
            // GPA & Academic Status Rank
            font.setColor(Color.YELLOW);
            font.draw(sb, String.format("IPK Aktif (GPA) : %.2f", pm.getGpa()), 90, 315);
            font.setColor(pm.getGpa() >= 2.0 ? Color.GREEN : Color.RED);
            font.draw(sb, getGpaStatus(pm.getGpa()), 90, 295);
            
            font.setColor(Color.SALMON);
            font.draw(sb, "Mental Health (HP): " + pm.getMentalHealth() + " / " + pm.getMaxMentalHealth(), 90, 260);
            font.setColor(Color.CYAN);
            font.draw(sb, "Kafein (MP)       : " + pm.getKafein() + " / " + pm.getMaxKafein(), 90, 230);
            font.setColor(Color.GOLD);
            font.draw(sb, "Uang Jajan        : Rp" + pm.getUangJajan(), 90, 200);
            
            font.setColor(Color.LIGHT_GRAY);
            font.draw(sb, "Daftar Karakter (Party):", 90, 165);
            int partyY = 140;
            for (String member : pm.getPartyMembers()) {
                font.draw(sb, "- " + member + " (Mage IT)", 110, partyY);
                partyY -= 25;
            }

            // Right Panel (Progression, LP and Branching SP Skill Trees)
            sectionFont.draw(sb, "ATRIBUT & SKILL TREE AKADEMIK", 425, 400);

            font.setColor(Color.YELLOW);
            font.draw(sb, "Level Points (LP): " + pm.getLevelPoints(), 425, 375);
            
            font.setColor(Color.WHITE);
            font.draw(sb, "STR: " + pm.getStrength() + "   INT: " + pm.getIntelligence() + "   AGI: " + pm.getAgility() + "   LUK: " + pm.getLuck(), 425, 350);
            if (pm.getLevelPoints() > 0) {
                font.setColor(Color.GREEN);
                font.draw(sb, "* Tekan [1]STR [2]INT [3]AGI [4]LUK", 425, 330);
            }

            font.setColor(Color.YELLOW);
            font.draw(sb, "Skill Points (SP): " + pm.getSkillPoints(), 425, 295);
            
            // Yusri's proper academic skill tree
            font.setColor(Color.WHITE);
            font.draw(sb, "--- TIER 1 (Dasar) ---", 425, 270);
            font.draw(sb, "[5] Bug Exploit (Lv. " + pm.getBugExploitLevel() + ") [Active DMG]", 425, 250);
            font.draw(sb, "[6] Prompt Eng  (Lv. " + pm.getPromptEngLevel() + ") [Heal MP/Sanity]", 425, 232);

            font.setColor(Color.LIGHT_GRAY);
            font.draw(sb, "--- TIER 2 (Menengah) ---", 425, 205);
            font.setColor(pm.getBugExploitLevel() >= 2 ? Color.WHITE : Color.GRAY);
            font.draw(sb, "[7] Database Query (Lv. " + pm.getDatabaseQueryLevel() + ") *Butuh BugExp Lv2", 425, 185);
            font.setColor(pm.getPromptEngLevel() >= 2 ? Color.WHITE : Color.GRAY);
            font.draw(sb, "[8] Overclocking   (Lv. " + pm.getOverclockingLevel() + ") *Butuh Prompt Lv2", 425, 167);

            font.setColor(Color.LIGHT_GRAY);
            font.draw(sb, "--- TIER 3 (Ultimate) ---", 425, 140);
            font.setColor((pm.getDatabaseQueryLevel() >= 1 && pm.getOverclockingLevel() >= 1) ? Color.WHITE : Color.GRAY);
            font.draw(sb, "[9] Stack Overflow (Lv. " + pm.getStackOverflowLevel() + ") *Query&Overclock", 425, 120);

            if (pm.getSkillPoints() > 0) {
                font.setColor(Color.GREEN);
                font.draw(sb, "* Tekan [5] s/d [9] untuk membuka/upgrade", 425, 80);
            }
        } else {
            // TAB 1: INVENTORY & EQUIPMENT

            // Left Panel (Equipped Items)
            sectionFont.draw(sb, "GEAR TERPASANG (EQUIPPED)", 90, 400);

            font.setColor(Color.WHITE);
            font.draw(sb, "Senjata (Weapon):", 90, 360);
            font.setColor(Color.GOLD);
            font.draw(sb, ">> " + pm.getEquippedWeapon(), 110, 335);

            font.setColor(Color.WHITE);
            font.draw(sb, "Pakaian (Armor):", 90, 290);
            font.setColor(Color.GOLD);
            font.draw(sb, ">> " + pm.getEquippedArmor(), 110, 265);

            font.setColor(Color.WHITE);
            font.draw(sb, "Aksesori (Accessory):", 90, 220);
            font.setColor(Color.GOLD);
            font.draw(sb, ">> " + pm.getEquippedAccessory(), 110, 195);

            // Right Panel (Inventory list)
            sectionFont.draw(sb, "INVENTARIS YUSRI", 425, 400);

            font.setColor(Color.ORANGE);
            font.draw(sb, "--- Senjata Cadangan ---", 425, 370);
            font.setColor(Color.WHITE);
            int weaponsY = 350;
            for (String wep : pm.getWeaponsInventory()) {
                font.draw(sb, "- " + wep, 435, weaponsY);
                weaponsY -= 20;
            }

            font.setColor(Color.GREEN);
            font.draw(sb, "--- Barang Konsumsi (Tekan ENTER) ---", 425, weaponsY - 10);
            font.setColor(Color.WHITE);
            int itemsY = weaponsY - 30;
            List<String> items = pm.getItemsInventory();
            if (items.isEmpty()) {
                font.setColor(Color.GRAY);
                font.draw(sb, "(Inventory kosong)", 435, itemsY);
                itemsY -= 20;
            } else {
                for (int i = 0; i < items.size(); i++) {
                    if (i == selectedItemIndex) {
                        font.setColor(Color.YELLOW);
                        font.draw(sb, ">> " + items.get(i) + " <<", 425, itemsY);
                    } else {
                        font.setColor(Color.WHITE);
                        font.draw(sb, "   " + items.get(i), 425, itemsY);
                    }
                    itemsY -= 20;
                }
            }

            font.setColor(Color.CYAN);
            font.draw(sb, "--- Barang Penting (Quest) ---", 425, itemsY - 10);
            font.setColor(Color.WHITE);
            int questY = itemsY - 30;
            for (String qItem : pm.getQuestItemsInventory()) {
                font.draw(sb, "- " + qItem, 435, questY);
                questY -= 20;
            }
        }

        sb.end();
    }

    @Override
    public void dispose() {
        this.pm.detach(this);
        titleFont.dispose();
        font.dispose();
        sectionFont.dispose();
        shapeRenderer.dispose();
    }
}
