package com.finalaby.client.pattern.strategy;

import com.finalaby.client.model.PlayerManager;
import com.finalaby.client.pattern.factory.Enemy;

public class PromptEngStrategy implements CombatActionStrategy {
    @Override
    public String execute(PlayerManager player, Enemy enemy) {
        if (!isPlayable(player)) {
            return "Kafein tidak cukup untuk 'Prompt Engineering' (Butuh 10 Kafein)!";
        }
        player.setKafein(player.getKafein() - 10);
        int healAmount = 25 + player.getPromptEngLevel() * 6;
        player.heal(healAmount);
        return String.format("Yusri menggunakan 'Prompt Engineering' (Lv. %d)!\nMemulihkan +%d Sanity (Mental Health).", 
            player.getPromptEngLevel(), healAmount);
    }

    @Override
    public boolean isPlayable(PlayerManager player) {
        return player.getKafein() >= 10 && player.getPromptEngLevel() > 0;
    }
}
