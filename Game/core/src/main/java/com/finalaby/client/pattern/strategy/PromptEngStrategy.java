package com.finalaby.client.pattern.strategy;

import com.finalaby.client.model.PlayerManager;
import com.finalaby.client.pattern.factory.Enemy;

import java.util.List;

public class PromptEngStrategy implements CombatActionStrategy {
    @Override
    public String execute(PlayerManager player, Enemy target, List<Enemy> allEnemies) {
        if (!isPlayable(player)) {
            return "Kafein tidak cukup untuk 'Prompt Engineering' (Butuh 10 Kafein)!";
        }
        player.setKafein(player.getKafein() - 10);

        // LUK memberikan bonus heal: setiap 2 LUK = +1 HP ekstra
        int baseHeal = 25 + player.getPromptEngLevel() * 6;
        int lukBonus = (player.getTotalLuck() - 10) / 2;
        int healAmount = baseHeal + Math.max(0, lukBonus);

        player.heal(healAmount);
        return String.format("Yusri 'Prompt Engineering' (Lv.%d)! Pulihkan +%d MH (LUK Bonus: +%d).",
            player.getPromptEngLevel(), healAmount, Math.max(0, lukBonus));
    }

    @Override
    public boolean isPlayable(PlayerManager player) {
        return player.getKafein() >= 10 && player.getPromptEngLevel() > 0;
    }
}
