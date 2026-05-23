package com.finalaby.client.pattern.strategy;

import com.finalaby.client.model.PlayerManager;
import com.finalaby.client.pattern.factory.Enemy;

public class BasicAttackStrategy implements CombatActionStrategy {
    @Override
    public String execute(PlayerManager player, Enemy enemy) {
        int damage = 12 + player.getIntelligence() / 2;
        enemy.takeDamage(damage);
        return String.format("Yusri menggunakan 'Use Your Brain' (Basic Attack)! Dealt %d DMG.", damage);
    }

    @Override
    public boolean isPlayable(PlayerManager player) {
        return true; // Basic attack is always available
    }
}
