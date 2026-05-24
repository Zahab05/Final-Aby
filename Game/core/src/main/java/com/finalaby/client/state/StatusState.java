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

import java.util.ArrayList;
import java.util.List;

public class StatusState extends State implements PlayerObserver {
    private BitmapFont titleFont;
    private BitmapFont font;
    private BitmapFont smallFont;
    private BitmapFont sectionFont;
    private ShapeRenderer shapeRenderer;
    private PlayerManager pm;

    private int activeTab = 0; // 0: Status & Gear, 1: Skill Tree, 2: Inventory, 3: Skill Set
    private String actionFeedback = "Gunakan [A/D] atau [PANAH] untuk pindah tab. [ESC] untuk keluar.";

    // Inventory selection
    private int invSelectionCategory = 0; // 0 = Items, 1 = Weapons
    private int selectedItemIndex = 0;
    private int invSelectedIndex = 0;

    // Skill Tree Selection
    private int selectedSkillNode = 0; // 0: BugExp, 1: PromptEng, 2: DBQuery, 3: Overclock, 4: StackOverflow
    private String[] skillNames = {"bug_exploit", "prompt_eng", "database_query", "overclocking", "stack_overflow"};
    private float[] nodeX = {500, 640, 500, 640, 570};
    private float[] nodeY = {320, 320, 220, 220, 130};

    public StatusState(GameStateManager gsm) {
        super(gsm);
        this.pm = PlayerManager.getInstance();

        titleFont = new BitmapFont();
        titleFont.getData().setScale(1.8f);
        titleFont.setColor(Color.valueOf("4FC3F7")); 

        sectionFont = new BitmapFont();
        sectionFont.getData().setScale(1.3f);
        sectionFont.setColor(Color.valueOf("FFB74D")); 

        font = new BitmapFont();
        font.getData().setScale(1.1f);
        font.setColor(Color.WHITE);

        smallFont = new BitmapFont();
        smallFont.getData().setScale(0.9f);
        smallFont.setColor(Color.LIGHT_GRAY);

        shapeRenderer = new ShapeRenderer();
        this.pm.attach(this);
    }

    @Override
    public void onPlayerStatusChanged() {}

    @Override
    public void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT) || Gdx.input.isKeyJustPressed(Input.Keys.A)) {
            activeTab = (activeTab - 1 + 4) % 4; 
            resetSelections();
            actionFeedback = "Pindah tab.";
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT) || Gdx.input.isKeyJustPressed(Input.Keys.D)) {
            activeTab = (activeTab + 1) % 4; 
            resetSelections();
            updateTabFeedback();
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) || Gdx.input.isKeyJustPressed(Input.Keys.TAB) || Gdx.input.isKeyJustPressed(Input.Keys.I)) {
            gsm.pop();
            return;
        }

        if (activeTab == 1) { // SKILL & ATRIBUT
            // Atribut Point Allocation
            if (pm.getLevelPoints() > 0) {
                if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) if (pm.allocateLevelPoint("STR")) actionFeedback = "STR meningkat!";
                if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)) if (pm.allocateLevelPoint("INT")) actionFeedback = "INT meningkat!";
                if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3)) if (pm.allocateLevelPoint("AGI")) actionFeedback = "AGI meningkat!";
                if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_4)) if (pm.allocateLevelPoint("LUK")) actionFeedback = "LUK meningkat!";
            }

            // Mouse Click Detection for Nodes
            if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
                float scaleX = Gdx.graphics.getWidth() / 800f;
                float scaleY = Gdx.graphics.getHeight() / 600f;
                float mx = Gdx.input.getX() / scaleX;
                float my = (Gdx.graphics.getHeight() - Gdx.input.getY()) / scaleY;

                for (int i = 0; i < 5; i++) {
                    if (Math.hypot(mx - nodeX[i], my - nodeY[i]) <= 30) {
                        selectedSkillNode = i;
                        actionFeedback = "Skill dipilih. Tekan [E] untuk Upgrade!";
                    }
                }
            }

            // Keyboard Navigation
            if (Gdx.input.isKeyJustPressed(Input.Keys.W)) { // UP
                if (selectedSkillNode == 2) selectedSkillNode = 0;
                else if (selectedSkillNode == 3) selectedSkillNode = 1;
                else if (selectedSkillNode == 4) selectedSkillNode = 2; // Default back to left branch
            }
            if (Gdx.input.isKeyJustPressed(Input.Keys.S)) { // DOWN
                if (selectedSkillNode == 0) selectedSkillNode = 2;
                else if (selectedSkillNode == 1) selectedSkillNode = 3;
                else if (selectedSkillNode == 2 || selectedSkillNode == 3) selectedSkillNode = 4;
            }
            if (Gdx.input.isKeyJustPressed(Input.Keys.Q)) { // Swap left/right
                if (selectedSkillNode == 0) selectedSkillNode = 1;
                else if (selectedSkillNode == 1) selectedSkillNode = 0;
                else if (selectedSkillNode == 2) selectedSkillNode = 3;
                else if (selectedSkillNode == 3) selectedSkillNode = 2;
            }

            // Upgrade Skill
            if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
                actionFeedback = pm.upgradeSkillTree(skillNames[selectedSkillNode]);
            }
        } else if (activeTab == 2) { // INVENTORY
            if (Gdx.input.isKeyJustPressed(Input.Keys.Q)) { // Swap category
                invSelectionCategory = (invSelectionCategory + 1) % 4;
                selectedItemIndex = 0;
                String[] cats = {"Barang Konsumsi", "Senjata", "Pakaian", "Aksesori"};
                actionFeedback = "Kategori beralih. " + cats[invSelectionCategory];
            }

            List<String> currentList;
            if (invSelectionCategory == 0) currentList = pm.getItemsInventory();
            else if (invSelectionCategory == 1) currentList = pm.getWeaponsInventory();
            else if (invSelectionCategory == 2) currentList = pm.getArmorInventory();
            else currentList = pm.getAccessoryInventory();

            if (!currentList.isEmpty()) {
                if (Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.W)) {
                    selectedItemIndex = (selectedItemIndex - 1 + currentList.size()) % currentList.size();
                }
                if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN) || Gdx.input.isKeyJustPressed(Input.Keys.S)) {
                    selectedItemIndex = (selectedItemIndex + 1) % currentList.size();
                }
                if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
                    equipSelectedItem();
                }
            }
        } else if (activeTab == 3) { // SKILL SET
            // Need a list of unlocked skills
            List<String> unlockedSkills = new ArrayList<>();
            unlockedSkills.add("Bug Exploit");
            if (pm.getPromptEngLevel() > 0) unlockedSkills.add("Prompt Eng");
            if (pm.getDatabaseQueryLevel() > 0) unlockedSkills.add("Database Query");
            if (pm.getStackOverflowLevel() > 0) unlockedSkills.add("Stack Overflow");
            
            if (!unlockedSkills.isEmpty()) {
                if (Gdx.input.isKeyJustPressed(Input.Keys.S) || Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
                    invSelectedIndex = (invSelectedIndex + 1) % unlockedSkills.size();
                }
                if (Gdx.input.isKeyJustPressed(Input.Keys.W) || Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
                    invSelectedIndex = (invSelectedIndex - 1 + unlockedSkills.size()) % unlockedSkills.size();
                }
                if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
                    String selected = unlockedSkills.get(invSelectedIndex);
                    List<String> eq = pm.getEquippedSkills();
                    if (eq.contains(selected)) {
                        if (eq.size() > 1) { // must have at least 1 skill
                            eq.remove(selected);
                            actionFeedback = "Skill dilepas: " + selected;
                        } else {
                            actionFeedback = "Minimal 1 skill harus aktif!";
                        }
                    } else {
                        if (eq.size() < 3) {
                            eq.add(selected);
                            actionFeedback = "Skill dipasang: " + selected;
                        } else {
                            actionFeedback = "Maksimal 3 skill aktif!";
                        }
                    }
                }
            }
        }
    }

    private void equipSelectedItem() {
        List<String> currentList;
        if (invSelectionCategory == 0) currentList = pm.getItemsInventory();
        else if (invSelectionCategory == 1) currentList = pm.getWeaponsInventory();
        else if (invSelectionCategory == 2) currentList = pm.getArmorInventory();
        else currentList = pm.getAccessoryInventory();
        
        if (currentList.isEmpty()) return;
        String itemName = currentList.get(selectedItemIndex);
        if (invSelectionCategory == 0) { // Consumable
            if (pm.useConsumableItem(itemName)) {
                actionFeedback = "Menggunakan " + itemName + "!";
                if (selectedItemIndex >= pm.getItemsInventory().size()) selectedItemIndex = Math.max(0, pm.getItemsInventory().size() - 1);
            } else {
                actionFeedback = "Gagal menggunakan " + itemName + " (Atribut penuh).";
            }
        } else if (invSelectionCategory == 1) { // Weapon
            if (itemName.equals(pm.getEquippedWeapon())) {
                pm.unequipWeapon();
                actionFeedback = "Senjata dilepas.";
            } else {
                pm.equipWeapon(itemName);
                actionFeedback = "Senjata terpasang: " + itemName + "!";
            }
        } else if (invSelectionCategory == 2) { // Armor
            if (itemName.equals(pm.getEquippedArmor())) {
                pm.unequipArmor();
                actionFeedback = "Pakaian dilepas.";
            } else {
                pm.equipArmor(itemName);
                actionFeedback = "Pakaian terpasang: " + itemName + "!";
            }
        } else if (invSelectionCategory == 3) { // Accessory
            if (itemName.equals(pm.getEquippedAccessory())) {
                pm.unequipAccessory();
                actionFeedback = "Aksesori dilepas.";
            } else {
                pm.equipAccessory(itemName);
                actionFeedback = "Aksesori terpasang: " + itemName + "!";
            }
        }
    }

    private void resetSelections() {
        selectedItemIndex = 0;
        invSelectedIndex = 0;
        invSelectionCategory = 0;
    }

    private void updateTabFeedback() {
        if (activeTab == 0) actionFeedback = "Tab: STATUS & GEAR. Menampilkan biodata dan perlengkapan.";
        else if (activeTab == 1) actionFeedback = "Tab: SKILL TREE. Klik Node atau W/S/Q navigasi, lalu [E] Upgrade.";
        else if (activeTab == 2) actionFeedback = "Tab: INVENTORY. [Q] pindah kategori, [W/S] pilih, [ENTER] pakai.";
        else if (activeTab == 3) actionFeedback = "Tab: SKILL SET. Pilih 3 Skill aktif untuk bertarung. [ENTER] Equip.";
    }

    private String getGpaStatus(double gpa) {
        if (gpa >= 3.5) return "Cum Laude (Aman)";
        if (gpa >= 3.0) return "Sangat Memuaskan";
        if (gpa >= 2.0) return "Memuaskan (Waspada)";
        return "Terancam Drop Out!";
    }

    @Override
    public void update(float dt) {}

    @Override
    public void render(SpriteBatch sb) {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        
        // Background Overlays
        shapeRenderer.setColor(0, 0, 0, 0.85f);
        shapeRenderer.rect(0, 0, 800, 600);
        shapeRenderer.setColor(0.1f, 0.1f, 0.15f, 0.95f);
        shapeRenderer.rect(40, 40, 720, 520);
        shapeRenderer.setColor(Color.valueOf("4FC3F7")); 
        shapeRenderer.rect(40, 555, 720, 5); 
        shapeRenderer.rect(40, 40, 720, 3); 
        shapeRenderer.setColor(0.15f, 0.15f, 0.22f, 0.9f);
        shapeRenderer.rect(40, 490, 720, 65); 
        shapeRenderer.setColor(0.08f, 0.08f, 0.12f, 0.9f);
        shapeRenderer.rect(40, 40, 720, 45); 

        // Tabs Background
        shapeRenderer.setColor(0.08f, 0.08f, 0.12f, 1f);
        shapeRenderer.rect(40, 445, 240, 35);
        shapeRenderer.rect(280, 445, 240, 35);
        shapeRenderer.rect(520, 445, 240, 35);
        shapeRenderer.setColor(Color.valueOf("4FC3F7"));
        int tabX = 40 + (activeTab * 210);
        shapeRenderer.rect(tabX, 455, 200, 35);
        shapeRenderer.setColor(Color.valueOf("FFB74D")); 
        shapeRenderer.rect(tabX, 443, 240, 2);

        // Inner Panels
        shapeRenderer.setColor(0.06f, 0.06f, 0.09f, 0.9f);
        shapeRenderer.rect(60, 100, 335, 330);
        shapeRenderer.rect(405, 100, 335, 330);

        if (activeTab == 0) {
            // HP/MP Bars
            float hpRatio = (float) pm.getMentalHealth() / pm.getMaxMentalHealth();
            shapeRenderer.setColor(0.3f, 0.1f, 0.1f, 1f); 
            shapeRenderer.rect(75, 185, 305, 15);
            shapeRenderer.setColor(Color.valueOf("E57373")); 
            shapeRenderer.rect(75, 185, 305 * hpRatio, 15);

            float mpRatio = (float) pm.getKafein() / pm.getMaxKafein();
            shapeRenderer.setColor(0.1f, 0.1f, 0.3f, 1f); 
            shapeRenderer.rect(75, 125, 305, 15);
            shapeRenderer.setColor(Color.valueOf("64B5F6")); 
            shapeRenderer.rect(75, 125, 305 * mpRatio, 15);
        } else if (activeTab == 1) {
            // VISUAL SKILL TREE LINES
            shapeRenderer.end();
            Gdx.gl.glLineWidth(4);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            shapeRenderer.setColor(Color.valueOf("444444")); // Dark gray line
            // Left Branch
            shapeRenderer.line(nodeX[0], nodeY[0], nodeX[2], nodeY[2]);
            // Right Branch
            shapeRenderer.line(nodeX[1], nodeY[1], nodeX[3], nodeY[3]);
            // Merge to Ultimate
            shapeRenderer.line(nodeX[2], nodeY[2], nodeX[4], nodeY[4]);
            shapeRenderer.line(nodeX[3], nodeY[3], nodeX[4], nodeY[4]);
            shapeRenderer.end();

            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            // DRAW NODES AS HEXAGONS
            int[] skillLevels = {pm.getBugExploitLevel(), pm.getPromptEngLevel(), pm.getDatabaseQueryLevel(), pm.getOverclockingLevel(), pm.getStackOverflowLevel()};
            boolean[] canUpgrade = {
                true, true, 
                pm.getBugExploitLevel() >= 2, 
                pm.getPromptEngLevel() >= 2, 
                (pm.getDatabaseQueryLevel() >= 1 && pm.getOverclockingLevel() >= 1)
            };

            for (int i = 0; i < 5; i++) {
                // Outer Hexagon (Border)
                if (i == selectedSkillNode) {
                    shapeRenderer.setColor(Color.WHITE);
                } else {
                    shapeRenderer.setColor(Color.valueOf("1A1A1A"));
                }
                shapeRenderer.circle(nodeX[i], nodeY[i], 30, 6);

                // Inner Hexagon (Color)
                if (skillLevels[i] > 0) {
                    shapeRenderer.setColor(Color.valueOf("4CAF50")); // Green (Unlocked/Max)
                } else if (canUpgrade[i]) {
                    shapeRenderer.setColor(Color.valueOf("FFC107")); // Yellow (Available)
                } else {
                    shapeRenderer.setColor(Color.valueOf("424242")); // Gray (Locked)
                }
                shapeRenderer.circle(nodeX[i], nodeY[i], 26, 6);

                // Center Dot for unlocked
                if (skillLevels[i] > 0) {
                    shapeRenderer.setColor(Color.valueOf("81C784")); // Light Green Center
                    shapeRenderer.circle(nodeX[i], nodeY[i], 12, 6);
                }
            }
        }

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        // ======================= SPRITE BATCH (TEXT) ======================= //
        sb.begin();
        
        titleFont.draw(sb, "ABYSS PORTAL - MAHASISWA", 190, 535);

        // Tab Labels
        font.setColor(activeTab == 0 ? Color.BLACK : Color.GRAY);
        font.draw(sb, "[<] STATUS", 75, 480);
        font.setColor(activeTab == 1 ? Color.BLACK : Color.GRAY);
        font.draw(sb, "SKILL TREE", 285, 480);
        font.setColor(activeTab == 2 ? Color.BLACK : Color.GRAY);
        font.draw(sb, "INVENTORY", 495, 480);
        font.setColor(activeTab == 3 ? Color.BLACK : Color.GRAY);
        font.draw(sb, "SKILL SET [>]", 705, 480);

        // Footer Feedback
        font.setColor(Color.YELLOW);
        font.draw(sb, actionFeedback, 60, 70);

        if (activeTab == 0) {
            // TAB 0: BIODATA UTAMA & GEAR ========================================
            font.setColor(Color.WHITE);
            font.draw(sb, "Nama  : " + pm.getPartyMembers().get(0), 75, 410);
            font.draw(sb, "Kelas : Mahasiswa Teknik Komputer", 75, 380);
            
            font.setColor(Color.valueOf("FFD700")); // Gold color for level
            font.draw(sb, "Level : " + pm.getLevel() + "  (EXP: " + pm.getExp() + " / " + pm.getExpForNextLevel() + ")", 75, 350);
            
            font.setColor(Color.WHITE);
            font.draw(sb, "IPK   : " + String.format("%.2f", pm.getGpa()), 75, 320);

            font.setColor(Color.valueOf("E57373"));
            font.draw(sb, "Mental Health (HP): " + pm.getMentalHealth() + " / " + pm.getMaxMentalHealth(), 75, 280);
            font.setColor(Color.valueOf("64B5F6"));
            font.draw(sb, "Kafein (MP)       : " + pm.getKafein() + " / " + pm.getMaxKafein(), 75, 250);
            
            font.setColor(Color.WHITE);
            font.draw(sb, "Uang Jajan        : Rp " + pm.getUangJajan(), 75, 220);
            
            font.setColor(Color.LIGHT_GRAY);
            smallFont.draw(sb, "Party: " + String.join(", ", pm.getPartyMembers()), 75, 115);

            // Gear Panel
            sectionFont.draw(sb, "GEAR TERPASANG", 420, 410);

            font.setColor(Color.LIGHT_GRAY); font.draw(sb, "Senjata (Weapon):", 420, 360);
            font.setColor(Color.GOLD); font.draw(sb, ">> " + pm.getEquippedWeapon(), 440, 335);
            int wpStr = pm.getWeaponStrBonus(pm.getEquippedWeapon());
            int wpInt = pm.getWeaponIntBonus(pm.getEquippedWeapon());
            String wStats = String.format("(STR+%d INT+%d)", wpStr, wpInt);
            smallFont.setColor(Color.CYAN); smallFont.draw(sb, wStats, 440, 315);

            font.setColor(Color.LIGHT_GRAY); font.draw(sb, "Pakaian (Armor):", 420, 280);
            font.setColor(Color.GOLD); font.draw(sb, ">> " + pm.getEquippedArmor(), 440, 255);
            int arStr = pm.getArmorStrBonus(pm.getEquippedArmor());
            int arInt = pm.getArmorIntBonus(pm.getEquippedArmor());
            String aStats = String.format("(STR+%d INT+%d)", arStr, arInt);
            smallFont.setColor(Color.CYAN); smallFont.draw(sb, aStats, 440, 235);

            font.setColor(Color.LIGHT_GRAY); font.draw(sb, "Aksesori (Accessory):", 420, 200);
            font.setColor(Color.GOLD); font.draw(sb, ">> " + pm.getEquippedAccessory(), 440, 175);
            int acAgi = pm.getAccessoryAgiBonus(pm.getEquippedAccessory());
            int acLuk = pm.getAccessoryLukBonus(pm.getEquippedAccessory());
            int acInt = pm.getAccessoryIntBonus(pm.getEquippedAccessory());
            String acStats = String.format("(INT+%d AGI+%d LUK+%d)", acInt, acAgi, acLuk);
            smallFont.setColor(Color.CYAN); smallFont.draw(sb, acStats, 440, 155);
            
        } else if (activeTab == 1) {
            // TAB 1: ATRIBUT & SKILL ========================================
            sectionFont.draw(sb, "ATRIBUT DASAR", 75, 410);
            
            font.setColor(pm.getLevelPoints() > 0 ? Color.GREEN : Color.GRAY);
            font.draw(sb, "Level Points (LP): " + pm.getLevelPoints(), 75, 370);
            
            font.setColor(Color.WHITE);
            int bonusStr = pm.getWeaponStrBonus(pm.getEquippedWeapon()) + pm.getArmorStrBonus(pm.getEquippedArmor());
            int bonusInt = pm.getWeaponIntBonus(pm.getEquippedWeapon()) + pm.getArmorIntBonus(pm.getEquippedArmor()) + pm.getAccessoryIntBonus(pm.getEquippedAccessory());
            int bonusAgi = pm.getAccessoryAgiBonus(pm.getEquippedAccessory());
            int bonusLuk = pm.getAccessoryLukBonus(pm.getEquippedAccessory());

            font.draw(sb, "STR : " + pm.getStrength() + " (+" + bonusStr + ")", 75, 330);
            font.draw(sb, "INT : " + pm.getIntelligence() + " (+" + bonusInt + ")", 75, 300);
            font.draw(sb, "AGI : " + pm.getAgility() + " (+" + bonusAgi + ")", 75, 270);
            font.draw(sb, "LUK : " + pm.getLuck() + " (+" + bonusLuk + ")", 75, 240);
            
            if (pm.getLevelPoints() > 0) {
                smallFont.setColor(Color.GREEN);
                smallFont.draw(sb, "Tekan 1(STR), 2(INT), 3(AGI), 4(LUK)", 75, 200);
            }

            sectionFont.draw(sb, "SKILL TREE", 420, 410);
            font.setColor(pm.getSkillPoints() > 0 ? Color.GREEN : Color.GRAY);
            font.draw(sb, "Skill Points (SP): " + pm.getSkillPoints(), 570, 410);

            // Node Labels - Adjust positions for hexagons
            font.setColor(Color.WHITE);
            font.draw(sb, "B.Exploit(Lv."+pm.getBugExploitLevel()+")", nodeX[0]-50, nodeY[0]+45);
            font.draw(sb, "P.Eng(Lv."+pm.getPromptEngLevel()+")", nodeX[1]-40, nodeY[1]+45);
            font.draw(sb, "DB Query(Lv."+pm.getDatabaseQueryLevel()+")", nodeX[2]-55, nodeY[2]+45);
            font.draw(sb, "Overclock(Lv."+pm.getOverclockingLevel()+")", nodeX[3]-50, nodeY[3]+45);
            font.setColor(Color.ORANGE);
            font.draw(sb, "Ultimate: Stack Overflow", nodeX[4]-85, nodeY[4]+45);
            font.draw(sb, "(Lv."+pm.getStackOverflowLevel()+")", nodeX[4]-25, nodeY[4]-35);

            // Skill Description Panel (Dipindah ke kiri bawah yang kosong!)
            String[] skillDesc = {
                "Memberikan efek\nserangan bug dasar.\n(Active)",
                "Ilmu manipulasi AI\nuntuk menyembuhkan.\n(Healing)",
                "Serangan area mematikan\nke database musuh.\n(Butuh B.Exploit Lv.2)",
                "Menambah +3 AGI tiap\ndinaikkan levelnya.\n(Butuh P.Eng Lv.2)",
                "Mencuri kodingan forum,\njurus paling mematikan.\n(Butuh Tier 2)"
            };
            font.setColor(Color.CYAN);
            font.draw(sb, "INFO SKILL:", 75, 170);
            smallFont.setColor(Color.LIGHT_GRAY);
            smallFont.draw(sb, skillDesc[selectedSkillNode], 75, 145);

        } else if (activeTab == 2) {
            // TAB 2: INVENTORY ========================================
            font.setColor(invSelectionCategory == 0 ? Color.ORANGE : Color.WHITE);
            sectionFont.draw(sb, "KONSUMSI" + (invSelectionCategory == 0 ? " [AKTIF]" : ""), 75, 410);
            
            List<String> items = pm.getItemsInventory();
            int y = 370;
            if (items.isEmpty()) {
                font.setColor(Color.GRAY);
                font.draw(sb, "(Tas Kosong)", 75, y);
            } else {
                for (int i = 0; i < items.size(); i++) {
                    if (invSelectionCategory == 0 && i == selectedItemIndex) {
                        font.setColor(Color.YELLOW);
                        font.draw(sb, ">> " + items.get(i) + " <<", 75, y);
                    } else {
                        font.setColor(Color.LIGHT_GRAY);
                        font.draw(sb, "   " + items.get(i), 75, y);
                    }
                    y -= 25;
                }
            }

            y -= 20;
            font.setColor(Color.WHITE);
            sectionFont.draw(sb, "BARANG QUEST", 75, y);
            y -= 40;
            if (pm.getQuestItemsInventory().isEmpty()) {
                font.setColor(Color.GRAY);
                font.draw(sb, "(Tidak ada)", 75, y);
            } else {
                font.setColor(Color.valueOf("4FC3F7"));
                for (String qItem : pm.getQuestItemsInventory()) {
                    font.draw(sb, "* " + qItem, 75, y);
                    y -= 25;
                }
            }

            // --- RIGHT PANEL (EQUIPMENT) ---
            y = 410;
            font.setColor(invSelectionCategory == 1 ? Color.ORANGE : Color.WHITE);
            sectionFont.draw(sb, "SENJATA" + (invSelectionCategory == 1 ? " [AKTIF]" : ""), 420, y);
            List<String> weapons = pm.getWeaponsInventory();
            y -= 40;
            if (weapons.isEmpty()) {
                font.setColor(Color.GRAY);
                font.draw(sb, "(Tidak ada)", 420, y);
                y -= 25;
            } else {
                for (int i = 0; i < weapons.size(); i++) {
                    String eqLabel = pm.getEquippedWeapon().equals(weapons.get(i)) ? " [TERPASANG]" : "";
                    if (invSelectionCategory == 1 && i == selectedItemIndex) {
                        font.setColor(Color.YELLOW);
                        font.draw(sb, ">> " + weapons.get(i) + eqLabel, 420, y);
                    } else {
                        font.setColor(pm.getEquippedWeapon().equals(weapons.get(i)) ? Color.GREEN : Color.LIGHT_GRAY);
                        font.draw(sb, "   " + weapons.get(i) + eqLabel, 420, y);
                    }
                    y -= 25;
                }
            }

            y -= 15;
            font.setColor(invSelectionCategory == 2 ? Color.ORANGE : Color.WHITE);
            sectionFont.draw(sb, "PAKAIAN" + (invSelectionCategory == 2 ? " [AKTIF]" : ""), 420, y);
            List<String> armors = pm.getArmorInventory();
            y -= 40;
            if (armors.isEmpty()) {
                font.setColor(Color.GRAY);
                font.draw(sb, "(Tidak ada)", 420, y);
                y -= 25;
            } else {
                for (int i = 0; i < armors.size(); i++) {
                    String eqLabel = pm.getEquippedArmor().equals(armors.get(i)) ? " [TERPASANG]" : "";
                    if (invSelectionCategory == 2 && i == selectedItemIndex) {
                        font.setColor(Color.YELLOW);
                        font.draw(sb, ">> " + armors.get(i) + eqLabel, 420, y);
                    } else {
                        font.setColor(pm.getEquippedArmor().equals(armors.get(i)) ? Color.GREEN : Color.LIGHT_GRAY);
                        font.draw(sb, "   " + armors.get(i) + eqLabel, 420, y);
                    }
                    y -= 25;
                }
            }

            y -= 15;
            font.setColor(invSelectionCategory == 3 ? Color.ORANGE : Color.WHITE);
            sectionFont.draw(sb, "AKSESORI" + (invSelectionCategory == 3 ? " [AKTIF]" : ""), 420, y);
            List<String> accs = pm.getAccessoryInventory();
            y -= 40;
            if (accs.isEmpty()) {
                font.setColor(Color.GRAY);
                font.draw(sb, "(Tidak ada)", 420, y);
            } else {
                for (int i = 0; i < accs.size(); i++) {
                    String eqLabel = pm.getEquippedAccessory().equals(accs.get(i)) ? " [TERPASANG]" : "";
                    if (invSelectionCategory == 3 && i == selectedItemIndex) {
                        font.setColor(Color.YELLOW);
                        font.draw(sb, ">> " + accs.get(i) + eqLabel, 420, y);
                    } else {
                        font.setColor(pm.getEquippedAccessory().equals(accs.get(i)) ? Color.GREEN : Color.LIGHT_GRAY);
                        font.draw(sb, "   " + accs.get(i) + eqLabel, 420, y);
                    }
                    y -= 25;
                }
            }
        } else if (activeTab == 3) {
            // TAB 3: SKILL SET ========================================
            sectionFont.draw(sb, "SKILL TERSEDIA", 75, 410);
            
            List<String> unlockedSkills = new ArrayList<>();
            unlockedSkills.add("Bug Exploit");
            if (pm.getPromptEngLevel() > 0) unlockedSkills.add("Prompt Eng");
            if (pm.getDatabaseQueryLevel() > 0) unlockedSkills.add("Database Query");
            if (pm.getStackOverflowLevel() > 0) unlockedSkills.add("Stack Overflow");
            
            int y = 370;
            if (unlockedSkills.isEmpty()) {
                font.setColor(Color.GRAY);
                font.draw(sb, "(Tidak ada skill tersedia)", 75, y);
            } else {
                for (int i = 0; i < unlockedSkills.size(); i++) {
                    String skill = unlockedSkills.get(i);
                    boolean isEquipped = pm.getEquippedSkills().contains(skill);
                    String eqLabel = isEquipped ? " [TERPASANG]" : "";
                    
                    if (i == invSelectedIndex) {
                        font.setColor(Color.YELLOW);
                        font.draw(sb, ">> " + skill + eqLabel, 75, y);
                    } else {
                        font.setColor(isEquipped ? Color.GREEN : Color.LIGHT_GRAY);
                        font.draw(sb, "   " + skill + eqLabel, 75, y);
                    }
                    y -= 30;
                }
            }
            
            sectionFont.draw(sb, "SLOT SKILL (Maks 3)", 420, 410);
            y = 370;
            List<String> eq = pm.getEquippedSkills();
            for (int i = 0; i < 3; i++) {
                if (i < eq.size()) {
                    font.setColor(Color.CYAN);
                    font.draw(sb, (i+1) + ". " + eq.get(i), 420, y);
                } else {
                    font.setColor(Color.DARK_GRAY);
                    font.draw(sb, (i+1) + ". (Kosong)", 420, y);
                }
                y -= 30;
            }
            
            font.setColor(Color.LIGHT_GRAY);
            smallFont.draw(sb, "Catatan: Basic Attack (Use Your Brain) selalu terpasang otomatis.", 75, 200);
        }

        sb.end();
    }

    @Override
    public void dispose() {
        this.pm.detach(this);
        titleFont.dispose();
        font.dispose();
        smallFont.dispose();
        sectionFont.dispose();
        shapeRenderer.dispose();
    }
}
