package com.finalaby.server.controller;

import com.finalaby.server.model.Player;
import com.finalaby.server.model.SaveData;
import com.finalaby.server.repository.PlayerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/game")
public class GameController {

    @Autowired
    private PlayerRepository playerRepository;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestParam String username, @RequestParam String password) {
        if (playerRepository.findByUsername(username).isPresent()) {
            return ResponseEntity.badRequest().body("Username already exists");
        }
        Player player = new Player();
        player.setUsername(username);
        player.setPassword(password); // In production, encrypt!
        
        SaveData initialSave = new SaveData();
        initialSave.setMaxEnergy(100);
        initialSave.setCurrentEnergy(100);
        initialSave.setCurrentGPA(4.0f);
        initialSave.setPlayerX(0f);
        initialSave.setPlayerY(0f);
        
        player.setSaveData(initialSave);
        playerRepository.save(player);
        
        return ResponseEntity.ok("Player registered successfully");
    }

    @GetMapping("/load/{username}")
    public ResponseEntity<SaveData> loadGame(@PathVariable String username) {
        Optional<Player> playerOpt = playerRepository.findByUsername(username);
        return playerOpt.map(player -> ResponseEntity.ok(player.getSaveData()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/save/{username}")
    public ResponseEntity<String> saveGame(@PathVariable String username, @RequestBody SaveData newSaveData) {
        Optional<Player> playerOpt = playerRepository.findByUsername(username);
        if (playerOpt.isPresent()) {
            Player player = playerOpt.get();
            SaveData existingSave = player.getSaveData();
            
            // Update fields
            existingSave.setCurrentEnergy(newSaveData.getCurrentEnergy());
            existingSave.setCurrentGPA(newSaveData.getCurrentGPA());
            existingSave.setPlayerX(newSaveData.getPlayerX());
            existingSave.setPlayerY(newSaveData.getPlayerY());
            
            playerRepository.save(player);
            return ResponseEntity.ok("Game saved successfully");
        }
        return ResponseEntity.notFound().build();
    }
}
