package com.finalaby.client.pattern.factory;

public class Enemy {
    private String name;
    private int maxHealth;
    private int currentHealth;
    private int baseDamage;
    private int requiredParryHits;
    private float baseParrySpeed;

    public Enemy(String name, int maxHealth, int baseDamage, int requiredParryHits, float baseParrySpeed) {
        this.name = name;
        this.maxHealth = maxHealth;
        this.currentHealth = maxHealth;
        this.baseDamage = baseDamage;
        this.requiredParryHits = requiredParryHits;
        this.baseParrySpeed = baseParrySpeed;
    }

    public void takeDamage(int damage) {
        currentHealth -= damage;
        if (currentHealth < 0) currentHealth = 0;
    }

    public boolean isDead() {
        return currentHealth <= 0;
    }

    public String getName() { return name; }
    public int getMaxHealth() { return maxHealth; }
    public int getCurrentHealth() { return currentHealth; }
    public int getBaseDamage() { return baseDamage; }
    public int getRequiredParryHits() { return requiredParryHits; }
    public float getBaseParrySpeed() { return baseParrySpeed; }
}
