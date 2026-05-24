package com.finalaby.client.pattern.strategy;

import com.finalaby.client.model.PlayerManager;
import com.finalaby.client.pattern.factory.Enemy;

import java.util.List;

public class DatabaseQueryStrategy implements CombatActionStrategy {
    @Override
    public String execute(PlayerManager player, Enemy target, List<Enemy> allEnemies) {
        if (!isPlayable(player)) {
            return "Kafein tidak cukup untuk 'Database Query' (Butuh 25 Kafein)!";
        }
        player.setKafein(player.getKafein() - 25);

        // Menggunakan getTotalIntelligence() agar weapon bonus ikut diperhitungkan
        int damage = 45 + (player.getTotalIntelligence() - 10) * 3
                     + (player.getDatabaseQueryLevel() - 1) * 8;
        for (Enemy e : allEnemies) {
            if (!e.isDead()) {
                e.takeDamage(damage);
            }
        }

        return String.format("Yusri 'Database Query' (Lv.%d)! Dealt %d DMG [INT: %d].",
            player.getDatabaseQueryLevel(), damage, player.getTotalIntelligence());
    }

    @Override
    public boolean isPlayable(PlayerManager player) {
        return player.getKafein() >= 25 && player.getDatabaseQueryLevel() > 0;
    }
}
