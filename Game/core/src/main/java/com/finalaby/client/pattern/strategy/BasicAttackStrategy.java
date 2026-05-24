package com.finalaby.client.pattern.strategy;

import com.finalaby.client.model.PlayerManager;
import com.finalaby.client.pattern.factory.Enemy;

import java.util.List;

public class BasicAttackStrategy implements CombatActionStrategy {
    @Override
    public String execute(PlayerManager player, Enemy target, List<Enemy> allEnemies) {
        // STR scaling: setiap 1 poin STR di atas 10 = +1.5 damage
        int baseDmg = 12 + (int)((player.getTotalStrength() - 10) * 1.5f);

        // LUK Critical Hit: peluang crit = LUK/2 persen (max 50%)
        int luck = player.getTotalLuck();
        boolean isCrit = (Math.random() * 100) < (luck / 2.0);
        int damage = isCrit ? (int)(baseDmg * 1.75f) : baseDmg;

        target.takeDamage(damage);
        String critText = isCrit ? " [CRITICAL HIT! x1.75]" : "";
        return String.format("Yusri menggunakan 'Use Your Brain'! Dealt %d DMG (STR: %d, LUK: %d)%s",
            damage, player.getTotalStrength(), player.getTotalLuck(), critText);
    }

    @Override
    public boolean isPlayable(PlayerManager player) {
        return true; // Basic attack selalu bisa digunakan
    }
}
