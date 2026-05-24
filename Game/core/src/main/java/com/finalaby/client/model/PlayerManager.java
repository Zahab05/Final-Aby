package com.finalaby.client.model;

import java.util.ArrayList;
import java.util.List;
import com.finalaby.client.pattern.observer.PlayerSubject;
import com.finalaby.client.pattern.observer.PlayerObserver;

public class PlayerManager implements PlayerSubject {
    private static PlayerManager instance;

    private int mentalHealth = 100;
    private int maxMentalHealth = 100;
    private int kafein = 50;
    private int maxKafein = 50;
    private int uangJajan = 50000;
    
    private int strength = 10;
    private int intelligence = 10;
    private int agility = 10;
    private int luck = 10;
    
    private int skillPoints = 0;
    private int levelPoints = 0;
    
    // Level & EXP System
    private int level = 1;
    private int exp = 0;

    // GPA system
    private double gpa = 4.0;

    // Party system
    private List<String> partyMembers;
    
    // Equipment system
    private String equippedWeapon = "Laptop Kentang";
    private String equippedArmor = "Kaos Oblong";
    private String equippedAccessory = "None";

    // Inventory system
    private List<String> weaponsInventory;
    private List<String> armorInventory;
    private List<String> accessoryInventory;
    private List<String> itemsInventory;
    private List<String> questItemsInventory;
    
    // Skill Set System
    private List<String> equippedSkills;

    // Proper Skill Tree for Yusri (Teknik Komputer Mage)
    private int bugExploitLevel = 1;       // Tier 1 (Active, Default)
    private int promptEngLevel = 0;        // Tier 1 (Active Healer, starts locked)
    private int databaseQueryLevel = 0;    // Tier 2 (Active AoE, starts locked)
    private int overclockingLevel = 0;     // Tier 2 (Passive, starts locked)
    private int stackOverflowLevel = 0;    // Tier 3 (Ultimate, starts locked)

    private List<PlayerObserver> observers;

    private PlayerManager() {
        observers = new ArrayList<>();
        partyMembers = new ArrayList<>();
        // Mulai petualangan hanya dengan 1 karakter: Yusri
        partyMembers.add("Yusri");

        weaponsInventory = new ArrayList<>(); // Kosong di awal
        armorInventory = new ArrayList<>();
        accessoryInventory = new ArrayList<>();

        itemsInventory = new ArrayList<>();
        itemsInventory.add("Kopi Kapal Api");
        itemsInventory.add("Mie Instan");

        questItemsInventory = new ArrayList<>(); // Kosong di awal
        
        equippedSkills = new ArrayList<>();
        equippedSkills.add("Bug Exploit");
    }

    public static PlayerManager getInstance() {
        if (instance == null) {
            instance = new PlayerManager();
        }
        return instance;
    }

    @Override
    public void attach(PlayerObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void detach(PlayerObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {
        for (PlayerObserver observer : observers) {
            observer.onPlayerStatusChanged();
        }
    }

    public void addPartyMember(String role) {
        if (partyMembers.size() < 3 && !partyMembers.contains(role)) {
            partyMembers.add(role);
        }
    }

    public List<String> getPartyMembers() {
        return partyMembers;
    }

    public void takeDamage(int amount) {
        mentalHealth -= amount;
        if (mentalHealth < 0) mentalHealth = 0;
        notifyObservers();
    }
    
    public void heal(int amount) {
        mentalHealth += amount;
        if (mentalHealth > maxMentalHealth) mentalHealth = maxMentalHealth;
        notifyObservers();
    }

    public boolean useConsumableItem(String itemName) {
        if (!itemsInventory.contains(itemName)) return false;
        
        boolean success = false;
        if (itemName.equals("Kopi Kapal Api")) {
            if (kafein < maxKafein) {
                kafein += 20;
                if (kafein > maxKafein) kafein = maxKafein;
                success = true;
            }
        } else if (itemName.equals("Obat Puyeng")) {
            if (mentalHealth < maxMentalHealth) {
                mentalHealth += 30;
                if (mentalHealth > maxMentalHealth) mentalHealth = maxMentalHealth;
                success = true;
            }
        } else if (itemName.equals("Mie Instan")) {
            if (mentalHealth < maxMentalHealth || kafein < maxKafein) {
                mentalHealth += 15;
                if (mentalHealth > maxMentalHealth) mentalHealth = maxMentalHealth;
                kafein += 5;
                if (kafein > maxKafein) kafein = maxKafein;
                success = true;
            }
        }
        
        if (success) {
            itemsInventory.remove(itemName);
            notifyObservers();
            return true;
        }
        return false;
    }

    public boolean allocateLevelPoint(String stat) {
        if (levelPoints <= 0) return false;
        if (stat.equalsIgnoreCase("STR")) {
            strength++;
            levelPoints--;
            return true;
        } else if (stat.equalsIgnoreCase("INT")) {
            intelligence++;
            levelPoints--;
            return true;
        } else if (stat.equalsIgnoreCase("AGI")) {
            agility++;
            levelPoints--;
            return true;
        } else if (stat.equalsIgnoreCase("LUK")) {
            luck++;
            levelPoints--;
            return true;
        }
        return false;
    }

    // Alokasi Skill Point SP khusus untuk Skill Tree Akademik Yusri
    public String upgradeSkillTree(String skillName) {
        if (skillPoints <= 0) return "SP tidak cukup!";
        
        if (skillName.equalsIgnoreCase("bug_exploit")) {
            bugExploitLevel++;
            skillPoints--;
            return "Bug Exploit berhasil ditingkatkan ke Lv. " + bugExploitLevel;
        } 
        
        if (skillName.equalsIgnoreCase("prompt_eng")) {
            promptEngLevel++;
            skillPoints--;
            return "Prompt Engineering berhasil ditingkatkan ke Lv. " + promptEngLevel;
        }
        
        if (skillName.equalsIgnoreCase("database_query")) {
            if (bugExploitLevel >= 2) {
                databaseQueryLevel++;
                skillPoints--;
                return "Database Query berhasil ditingkatkan ke Lv. " + databaseQueryLevel;
            } else {
                return "Butuh Bug Exploit minimal Lv. 2!";
            }
        }
        
        if (skillName.equalsIgnoreCase("overclocking")) {
            if (promptEngLevel >= 2) {
                overclockingLevel++;
                agility += 3; // Passive AGI buff from overclocking!
                skillPoints--;
                return "Overclocking berhasil ditingkatkan ke Lv. " + overclockingLevel + " (AGI+3)!";
            } else {
                return "Butuh Prompt Eng minimal Lv. 2!";
            }
        }
        
        if (skillName.equalsIgnoreCase("stack_overflow")) {
            if (databaseQueryLevel >= 1 && overclockingLevel >= 1) {
                stackOverflowLevel++;
                skillPoints--;
                return "Stack Overflow Copy-Paste berhasil ditingkatkan ke Lv. " + stackOverflowLevel + "!";
            } else {
                return "Butuh Database Query Lv.1 dan Overclocking Lv.1!";
            }
        }
        
        return "Skill tidak dikenal!";
    }

    // Transaksi belanja kantin
    public boolean buyItem(String itemName, int cost) {
        if (uangJajan >= cost) {
            uangJajan -= cost;
            itemsInventory.add(itemName);
            notifyObservers();
            return true;
        }
        return false;
    }

    // Transaksi belanja senjata ITC Depok
    public boolean buyWeapon(String weaponName, int cost) {
        if (uangJajan >= cost) {
            uangJajan -= cost;
            if (!weaponsInventory.contains(weaponName)) {
                weaponsInventory.add(weaponName);
            }
            notifyObservers();
            return true;
        }
        return false;
    }

    // Equip senjata dari inventory
    public void equipWeapon(String weaponName) {
        if (weaponsInventory.contains(weaponName)) {
            equippedWeapon = weaponName;
            notifyObservers();
        }
    }
    public void unequipWeapon() {
        equippedWeapon = "None";
        notifyObservers();
    }

    public boolean buyArmor(String armorName, int cost) {
        if (uangJajan >= cost) {
            uangJajan -= cost;
            if (!armorInventory.contains(armorName)) armorInventory.add(armorName);
            notifyObservers();
            return true;
        }
        return false;
    }
    public void equipArmor(String armorName) {
        if (armorInventory.contains(armorName)) {
            equippedArmor = armorName;
            notifyObservers();
        }
    }
    public void unequipArmor() {
        equippedArmor = "None";
        notifyObservers();
    }

    public boolean buyAccessory(String accName, int cost) {
        if (uangJajan >= cost) {
            uangJajan -= cost;
            if (!accessoryInventory.contains(accName)) accessoryInventory.add(accName);
            notifyObservers();
            return true;
        }
        return false;
    }
    public void equipAccessory(String accName) {
        if (accessoryInventory.contains(accName)) {
            equippedAccessory = accName;
            notifyObservers();
        }
    }
    public void unequipAccessory() {
        equippedAccessory = "None";
        notifyObservers();
    }

    // --- WEAPON BONUS CALCULATORS ---
    public int getWeaponStrBonus(String weapon) {
        if ("Laptop Gaming ROG".equals(weapon)) return 10;
        return 0;
    }
    public int getWeaponIntBonus(String weapon) {
        if ("Laptop Gaming ROG".equals(weapon)) return 10;
        return 0;
    }
    public int getArmorStrBonus(String armor) {
        if ("Jaket Himpunan".equals(armor)) return 5;
        return 0;
    }
    public int getArmorIntBonus(String armor) {
        if ("Tas Ransel Eiger".equals(armor)) return 3;
        return 0;
    }
    public int getAccessoryAgiBonus(String acc) {
        if ("Mouse Gaming RGB".equals(acc)) return 3;
        return 0;
    }
    public int getAccessoryLukBonus(String acc) {
        if ("Keyboard Mechanical".equals(acc)) return 5;
        return 0;
    }
    public int getAccessoryIntBonus(String acc) {
        if ("Kacamata Anti-Radiasi".equals(acc)) return 5;
        return 0;
    }

    // Total stats for combat / UI
    public int getTotalStrength() { return strength + getWeaponStrBonus(equippedWeapon) + getArmorStrBonus(equippedArmor); }
    public int getTotalIntelligence() { return intelligence + getWeaponIntBonus(equippedWeapon) + getArmorIntBonus(equippedArmor) + getAccessoryIntBonus(equippedAccessory); }
    public int getTotalAgility() { return agility + getAccessoryAgiBonus(equippedAccessory); }
    public int getTotalLuck() { return luck + getAccessoryLukBonus(equippedAccessory); }

    public int getMentalHealth() { return mentalHealth; }
    public void setMentalHealth(int mentalHealth) { this.mentalHealth = mentalHealth; notifyObservers(); }
    public int getMaxMentalHealth() { return maxMentalHealth; }
    public void setMaxMentalHealth(int maxMentalHealth) { this.maxMentalHealth = maxMentalHealth; notifyObservers(); }
    public int getKafein() { return kafein; }
    public void setKafein(int kafein) { this.kafein = kafein; notifyObservers(); }
    public int getMaxKafein() { return maxKafein; }
    public void setMaxKafein(int maxKafein) { this.maxKafein = maxKafein; notifyObservers(); }
    public int getUangJajan() { return uangJajan; }
    public void setUangJajan(int uangJajan) { this.uangJajan = uangJajan; notifyObservers(); }
    
    public int getStrength() { return strength; }
    public void setStrength(int strength) { this.strength = strength; }
    public int getIntelligence() { return intelligence; }
    public void setIntelligence(int intelligence) { this.intelligence = intelligence; }
    public int getAgility() { return agility; }
    public void setAgility(int agility) { this.agility = agility; }
    public int getLuck() { return luck; }
    public void setLuck(int luck) { this.luck = luck; }
    
    public int getSkillPoints() { return skillPoints; }
    public void setSkillPoints(int skillPoints) { this.skillPoints = skillPoints; notifyObservers(); }

    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; notifyObservers(); }

    public int getExp() { return exp; }
    public void setExp(int exp) { this.exp = exp; notifyObservers(); }
    
    public int getExpForNextLevel() {
        return 50 * (level * level + level);
    }

    public boolean gainExp(int amount) {
        boolean leveledUp = false;
        exp += amount;
        while (exp >= getExpForNextLevel()) {
            exp -= getExpForNextLevel();
            level++;
            levelPoints++;
            skillPoints++;
            maxMentalHealth += 10;
            maxKafein += 10;
            mentalHealth = maxMentalHealth;
            kafein = maxKafein;
            leveledUp = true;
        }
        notifyObservers();
        return leveledUp;
    }

    // --- SKILL LEVEL SETTERS (for load system) ---
    public int getLevelPoints() { return levelPoints; }
    public void setLevelPoints(int levelPoints) { this.levelPoints = levelPoints; }

    public double getGpa() { return gpa; }
    public void setGpa(double gpa) {
        this.gpa = gpa;
        if (this.gpa > 4.0) this.gpa = 4.0;
        if (this.gpa < 1.0) this.gpa = 1.0;
        notifyObservers();
    }
    
    public String getEquippedWeapon() { return equippedWeapon; }
    public void setEquippedWeapon(String equippedWeapon) { this.equippedWeapon = equippedWeapon; }
    public String getEquippedArmor() { return equippedArmor; }
    public void setEquippedArmor(String equippedArmor) { this.equippedArmor = equippedArmor; }
    public String getEquippedAccessory() { return equippedAccessory; }
    public void setEquippedAccessory(String equippedAccessory) { this.equippedAccessory = equippedAccessory; }

    public List<String> getWeaponsInventory() { return weaponsInventory; }
    public List<String> getArmorInventory() { return armorInventory; }
    public List<String> getAccessoryInventory() { return accessoryInventory; }
    public List<String> getItemsInventory() { return itemsInventory; }
    public List<String> getQuestItemsInventory() { return questItemsInventory; }
    
    public List<String> getEquippedSkills() { return equippedSkills; }
    public void setEquippedSkills(List<String> equippedSkills) { this.equippedSkills = equippedSkills; }
    
    public void refreshEquippedSkills() {
        if (equippedSkills == null) equippedSkills = new ArrayList<>();
        if (equippedSkills.isEmpty()) {
            equippedSkills.add("Bug Exploit"); // Default
            if (promptEngLevel > 0 && equippedSkills.size() < 3) equippedSkills.add("Prompt Eng");
            if (databaseQueryLevel > 0 && equippedSkills.size() < 3) equippedSkills.add("Database Query");
            if (stackOverflowLevel > 0 && equippedSkills.size() < 3) equippedSkills.add("Stack Overflow");
        }
    }

    public int getBugExploitLevel() { return bugExploitLevel; }
    public void setBugExploitLevel(int level) { this.bugExploitLevel = level; }
    public int getPromptEngLevel() { return promptEngLevel; }
    public void setPromptEngLevel(int level) { this.promptEngLevel = level; }
    public int getDatabaseQueryLevel() { return databaseQueryLevel; }
    public void setDatabaseQueryLevel(int level) { this.databaseQueryLevel = level; }
    public int getOverclockingLevel() { return overclockingLevel; }
    public void setOverclockingLevel(int level) { this.overclockingLevel = level; }
    public int getStackOverflowLevel() { return stackOverflowLevel; }
    public void setStackOverflowLevel(int level) { this.stackOverflowLevel = level; }

    // ===== NEW GAME / LOAD SUPPORT =====

    /** Reset semua field ke nilai default untuk fitur "New Game" */
    public void resetToDefault() {
        mentalHealth = 100;
        maxMentalHealth = 100;
        kafein = 50;
        maxKafein = 50;
        uangJajan = 50000;
        strength = 10;
        intelligence = 10;
        agility = 10;
        luck = 10;
        levelPoints = 0;
        skillPoints = 0;
        level = 1;
        exp = 0;
        gpa = 4.0;
        equippedWeapon = "Laptop Kentang";
        equippedArmor = "Kaos Oblong";
        equippedAccessory = "None";

        equippedSkills.clear();
        equippedSkills.add("Bug Exploit");

        bugExploitLevel = 1;
        promptEngLevel = 0;
        databaseQueryLevel = 0;
        overclockingLevel = 0;
        stackOverflowLevel = 0;
        partyMembers.clear();
        partyMembers.add("Yusri");
        weaponsInventory.clear();
        weaponsInventory.add("Laptop Kentang");
        armorInventory.clear();
        armorInventory.add("Kaos Oblong");
        accessoryInventory.clear();
        itemsInventory.clear();
        itemsInventory.add("Kopi Kapal Api");
        itemsInventory.add("Mie Instan");
        questItemsInventory.clear();
        notifyObservers();
    }

    public void setItemsInventory(List<String> items) {
        this.itemsInventory.clear();
        this.itemsInventory.addAll(items);
    }

    public void setWeaponsInventory(List<String> weapons) {
        this.weaponsInventory.clear();
        this.weaponsInventory.addAll(weapons);
    }
    public void setArmorInventory(List<String> armor) {
        this.armorInventory.clear();
        this.armorInventory.addAll(armor);
    }
    public void setAccessoryInventory(List<String> acc) {
        this.accessoryInventory.clear();
        this.accessoryInventory.addAll(acc);
    }

    public void setQuestItemsInventory(List<String> questItems) {
        this.questItemsInventory.clear();
        this.questItemsInventory.addAll(questItems);
    }

    public void setPartyMembers(List<String> members) {
        this.partyMembers.clear();
        this.partyMembers.addAll(members);
    }
}
