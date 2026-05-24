package com.finalaby.client.pattern.strategy;

import com.finalaby.client.model.PlayerManager;
import com.finalaby.client.pattern.factory.Enemy;
import java.util.List;

public interface CombatActionStrategy {
    // Returns the feedback string to display in combat status
    String execute(PlayerManager player, Enemy target, List<Enemy> allEnemies);
    boolean isPlayable(PlayerManager player);
}
