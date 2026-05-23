package com.finalaby.client.pattern.strategy;

import com.finalaby.client.model.PlayerManager;
import com.finalaby.client.pattern.factory.Enemy;

public class StackOverflowStrategy implements CombatActionStrategy {
    @Override
    public String execute(PlayerManager player, Enemy enemy) {
        if (!isPlayable(player)) {
            return "Kafein tidak cukup untuk Ultimate 'Stack Overflow' (Butuh 35 Kafein)!";
        }
        player.setKafein(player.getKafein() - 35);
        int damage = 75 + (player.getIntelligence() - 10) * 5 
                     + (player.getStackOverflowLevel() - 1) * 12;
        enemy.takeDamage(damage);
        return String.format("Yusri melancarkan Ultimate: 'Stack Overflow Copy-Paste' (Lv. %d)! Dealt %d DMG.", 
            player.getStackOverflowLevel(), damage);
    }

    @Override
    public boolean isPlayable(PlayerManager player) {
        return player.getKafein() >= 35 && player.getStackOverflowLevel() > 0;
    }
}
