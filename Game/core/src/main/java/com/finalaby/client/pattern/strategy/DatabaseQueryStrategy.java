package com.finalaby.client.pattern.strategy;

import com.finalaby.client.model.PlayerManager;
import com.finalaby.client.pattern.factory.Enemy;

public class DatabaseQueryStrategy implements CombatActionStrategy {
    @Override
    public String execute(PlayerManager player, Enemy enemy) {
        if (!isPlayable(player)) {
            return "Kafein tidak cukup untuk 'Database Query' (Butuh 25 Kafein)!";
        }
        player.setKafein(player.getKafein() - 25);
        int damage = 45 + (player.getIntelligence() - 10) * 3 
                     + (player.getDatabaseQueryLevel() - 1) * 8;
        enemy.takeDamage(damage);
        return String.format("Yusri menggunakan 'Database Query' (Lv. %d)! Dealt %d DMG.", 
            player.getDatabaseQueryLevel(), damage);
    }

    @Override
    public boolean isPlayable(PlayerManager player) {
        return player.getKafein() >= 25 && player.getDatabaseQueryLevel() > 0;
    }
}
