package com.finalaby.server.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class SaveData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Slot system
    private int slotNumber; // 1, 2, or 3
    private String characterName; // e.g. "Yusri"

    // Metadata
    private LocalDateTime lastSavedAt;
    private String locationName; // e.g. "Kampus", "Kantin"
    private int mapId; // 0=Kampus, 1=Kantin, 2=Perpus, 3=ITC Depok
    private long totalPlaytimeSeconds;

    // Core RPG Stats
    private int currentMentalHealth;
    private int maxMentalHealth;
    private int currentKafein;
    private int maxKafein;
    private int uangJajan;
    
    // Base Attributes
    private int strength;
    private int intelligence;
    private int agility;
    private int luck;
    
    // GPA
    private double gpa;

    // Equipped Items
    private String equippedWeapon;
    private String equippedArmor;
    private String equippedAccessory;

    // Skill Tree
    private int bugExploitLevel;
    private int promptEngLevel;
    private int databaseQueryLevel;
    private int overclockingLevel;
    private int stackOverflowLevel;

    // Inventory
    @OneToMany(mappedBy = "saveData", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InventoryItem> inventory = new ArrayList<>();
    
    // Progression
    @Column(columnDefinition = "integer default 1")
    private int playerLevel;
    @Column(columnDefinition = "integer default 0")
    private int currentExp;
    private int levelPoints;
    private int skillPoints;
    
    // Map Coordinates
    private float playerX;
    private float playerY;

    // Relationship to Player
    @ManyToOne
    @JoinColumn(name = "player_id")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Player player;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public int getSlotNumber() { return slotNumber; }
    public void setSlotNumber(int slotNumber) { this.slotNumber = slotNumber; }
    public String getCharacterName() { return characterName; }
    public void setCharacterName(String characterName) { this.characterName = characterName; }

    public LocalDateTime getLastSavedAt() { return lastSavedAt; }
    public void setLastSavedAt(LocalDateTime lastSavedAt) { this.lastSavedAt = lastSavedAt; }
    public String getLocationName() { return locationName; }
    public void setLocationName(String locationName) { this.locationName = locationName; }
    public int getMapId() { return mapId; }
    public void setMapId(int mapId) { this.mapId = mapId; }
    public long getTotalPlaytimeSeconds() { return totalPlaytimeSeconds; }
    public void setTotalPlaytimeSeconds(long totalPlaytimeSeconds) { this.totalPlaytimeSeconds = totalPlaytimeSeconds; }

    public int getCurrentMentalHealth() { return currentMentalHealth; }
    public void setCurrentMentalHealth(int currentMentalHealth) { this.currentMentalHealth = currentMentalHealth; }
    public int getMaxMentalHealth() { return maxMentalHealth; }
    public void setMaxMentalHealth(int maxMentalHealth) { this.maxMentalHealth = maxMentalHealth; }
    public int getCurrentKafein() { return currentKafein; }
    public void setCurrentKafein(int currentKafein) { this.currentKafein = currentKafein; }
    public int getMaxKafein() { return maxKafein; }
    public void setMaxKafein(int maxKafein) { this.maxKafein = maxKafein; }
    public int getUangJajan() { return uangJajan; }
    public void setUangJajan(int uangJajan) { this.uangJajan = uangJajan; }
    
    public int getStrength() { return strength; }
    public void setStrength(int strength) { this.strength = strength; }
    public int getIntelligence() { return intelligence; }
    public void setIntelligence(int intelligence) { this.intelligence = intelligence; }
    public int getAgility() { return agility; }
    public void setAgility(int agility) { this.agility = agility; }
    public int getLuck() { return luck; }
    public void setLuck(int luck) { this.luck = luck; }
    
    public int getLevelPoints() { return levelPoints; }
    public void setLevelPoints(int levelPoints) { this.levelPoints = levelPoints; }
    public int getSkillPoints() { return skillPoints; }
    public void setSkillPoints(int skillPoints) { this.skillPoints = skillPoints; }
    public int getPlayerLevel() { return playerLevel; }
    public void setPlayerLevel(int playerLevel) { this.playerLevel = playerLevel; }
    public int getCurrentExp() { return currentExp; }
    public void setCurrentExp(int currentExp) { this.currentExp = currentExp; }
    
    public float getPlayerX() { return playerX; }
    public void setPlayerX(float playerX) { this.playerX = playerX; }
    public float getPlayerY() { return playerY; }
    public void setPlayerY(float playerY) { this.playerY = playerY; }

    public double getGpa() { return gpa; }
    public void setGpa(double gpa) { this.gpa = gpa; }
    public String getEquippedWeapon() { return equippedWeapon; }
    public void setEquippedWeapon(String equippedWeapon) { this.equippedWeapon = equippedWeapon; }
    public String getEquippedArmor() { return equippedArmor; }
    public void setEquippedArmor(String equippedArmor) { this.equippedArmor = equippedArmor; }
    public String getEquippedAccessory() { return equippedAccessory; }
    public void setEquippedAccessory(String equippedAccessory) { this.equippedAccessory = equippedAccessory; }
    public int getBugExploitLevel() { return bugExploitLevel; }
    public void setBugExploitLevel(int bugExploitLevel) { this.bugExploitLevel = bugExploitLevel; }
    public int getPromptEngLevel() { return promptEngLevel; }
    public void setPromptEngLevel(int promptEngLevel) { this.promptEngLevel = promptEngLevel; }
    public int getDatabaseQueryLevel() { return databaseQueryLevel; }
    public void setDatabaseQueryLevel(int databaseQueryLevel) { this.databaseQueryLevel = databaseQueryLevel; }
    public int getOverclockingLevel() { return overclockingLevel; }
    public void setOverclockingLevel(int overclockingLevel) { this.overclockingLevel = overclockingLevel; }
    public int getStackOverflowLevel() { return stackOverflowLevel; }
    public void setStackOverflowLevel(int stackOverflowLevel) { this.stackOverflowLevel = stackOverflowLevel; }
    public List<InventoryItem> getInventory() { return inventory; }
    public void setInventory(List<InventoryItem> inventory) { this.inventory = inventory; }

    public Player getPlayer() { return player; }
    public void setPlayer(Player player) { this.player = player; }
}
