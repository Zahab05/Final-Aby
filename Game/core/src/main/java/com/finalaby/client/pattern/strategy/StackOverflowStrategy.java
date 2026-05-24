package com.finalaby.client.pattern.strategy;

import com.finalaby.client.model.PlayerManager;
import com.finalaby.client.pattern.factory.Enemy;

import java.util.List;

public class StackOverflowStrategy implements CombatActionStrategy {
    @Override
    public String execute(PlayerManager player, Enemy target, List<Enemy> allEnemies) {
        if (!isPlayable(player)) {
            return "Kafein tidak cukup untuk Ultimate 'Stack Overflow' (Butuh 35 Kafein)!";
        }
        player.setKafein(player.getKafein() - 35);

        // Menggunakan getTotalIntelligence() + LUK crit chance untuk ultimate
        int damage = 75 + (player.getTotalIntelligence() - 10) * 5
                     + (player.getStackOverflowLevel() - 1) * 12;

        // LUK critical untuk ultimate: peluang lebih tinggi (LUK persen)
        boolean isCrit = (Math.random() * 100) < player.getTotalLuck();
        if (isCrit) damage = (int)(damage * 2.0f);

        target.takeDamage(damage);
        String critText = isCrit ? " [ULTIMATE CRITICAL! x2]" : "";
        return String.format("Yusri: 'STACK OVERFLOW COPY-PASTE!' (Lv.%d) Dealt %d DMG%s!",
            player.getStackOverflowLevel(), damage, critText);
    }

    @Override
    public boolean isPlayable(PlayerManager player) {
        return player.getKafein() >= 35 && player.getStackOverflowLevel() > 0;
    }
}
