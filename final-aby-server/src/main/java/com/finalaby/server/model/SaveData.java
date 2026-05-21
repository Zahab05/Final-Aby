package com.finalaby.server.model;

import jakarta.persistence.*;

@Entity
public class SaveData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int currentEnergy;
    private int maxEnergy;
    private float currentGPA;
    
    // Store map coordinates
    private float playerX;
    private float playerY;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public int getCurrentEnergy() { return currentEnergy; }
    public void setCurrentEnergy(int currentEnergy) { this.currentEnergy = currentEnergy; }
    public int getMaxEnergy() { return maxEnergy; }
    public void setMaxEnergy(int maxEnergy) { this.maxEnergy = maxEnergy; }
    public float getCurrentGPA() { return currentGPA; }
    public void setCurrentGPA(float currentGPA) { this.currentGPA = currentGPA; }
    public float getPlayerX() { return playerX; }
    public void setPlayerX(float playerX) { this.playerX = playerX; }
    public float getPlayerY() { return playerY; }
    public void setPlayerY(float playerY) { this.playerY = playerY; }
}
