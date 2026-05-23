package com.finalaby.server.controller;

import com.finalaby.server.model.InventoryItem;
import com.finalaby.server.model.Player;
import com.finalaby.server.model.SaveData;
import com.finalaby.server.repository.PlayerRepository;
import com.finalaby.server.repository.SaveDataRepository;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/game")
public class GameController {

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private SaveDataRepository saveDataRepository;

    // ========== REGISTER ==========
    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestParam String username, @RequestParam String password) {
        if (playerRepository.findByUsername(username).isPresent()) {
            return ResponseEntity.badRequest().body("Username already exists");
        }
        Player player = new Player();
        player.setUsername(username);
        player.setPassword(BCrypt.hashpw(password, BCrypt.gensalt()));
        playerRepository.save(player);
        return ResponseEntity.ok("Player registered successfully");
    }

    // ========== LOGIN ==========
    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestParam String username, @RequestParam String password) {
        Optional<Player> playerOpt = playerRepository.findByUsername(username);
        if (playerOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("User not found");
        }
        Player player = playerOpt.get();
        if (BCrypt.checkpw(password, player.getPassword())) {
            return ResponseEntity.ok("Login successful");
        }
        return ResponseEntity.badRequest().body("Wrong password");
    }

    // ========== GET ALL SLOT SUMMARIES ==========
    @GetMapping("/slots/{username}")
    public ResponseEntity<List<Map<String, Object>>> getSlots(@PathVariable String username) {
        Optional<Player> playerOpt = playerRepository.findByUsername(username);
        if (playerOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Player player = playerOpt.get();
        List<SaveData> slots = saveDataRepository.findByPlayerIdOrderBySlotNumber(player.getId());

        List<Map<String, Object>> summaries = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            Map<String, Object> slotInfo = new LinkedHashMap<>();
            slotInfo.put("slotNumber", i);
            final int slotNum = i;
            Optional<SaveData> slotData = slots.stream()
                .filter(s -> s.getSlotNumber() == slotNum)
                .findFirst();
            if (slotData.isPresent()) {
                SaveData sd = slotData.get();
                slotInfo.put("isEmpty", false);
                slotInfo.put("characterName", sd.getCharacterName());
                slotInfo.put("gpa", sd.getGpa());
                slotInfo.put("currentMentalHealth", sd.getCurrentMentalHealth());
                slotInfo.put("maxMentalHealth", sd.getMaxMentalHealth());
                slotInfo.put("locationName", sd.getLocationName());
                slotInfo.put("mapId", sd.getMapId());
                slotInfo.put("lastSavedAt", sd.getLastSavedAt() != null ? sd.getLastSavedAt().toString() : null);
                slotInfo.put("totalPlaytimeSeconds", sd.getTotalPlaytimeSeconds());
                slotInfo.put("uangJajan", sd.getUangJajan());
            } else {
                slotInfo.put("isEmpty", true);
            }
            summaries.add(slotInfo);
        }
        return ResponseEntity.ok(summaries);
    }

    // ========== SAVE TO SPECIFIC SLOT ==========
    @PostMapping("/save/{username}/{slot}")
    public ResponseEntity<String> saveGame(
            @PathVariable String username,
            @PathVariable int slot,
            @RequestBody SaveData newSaveData) {

        if (slot < 1 || slot > 3) {
            return ResponseEntity.badRequest().body("Slot must be 1, 2, or 3");
        }

        Optional<Player> playerOpt = playerRepository.findByUsername(username);
        if (playerOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Player player = playerOpt.get();

        Optional<SaveData> existingOpt = saveDataRepository.findByPlayerIdAndSlotNumber(player.getId(), slot);
        SaveData saveData;

        if (existingOpt.isPresent()) {
            saveData = existingOpt.get();
        } else {
            saveData = new SaveData();
            saveData.setPlayer(player);
            saveData.setSlotNumber(slot);
        }

        // Update all fields
        saveData.setCharacterName(newSaveData.getCharacterName() != null ? newSaveData.getCharacterName() : "Yusri");
        saveData.setLastSavedAt(LocalDateTime.now());
        saveData.setLocationName(newSaveData.getLocationName());
        saveData.setMapId(newSaveData.getMapId());
        saveData.setTotalPlaytimeSeconds(newSaveData.getTotalPlaytimeSeconds());

        saveData.setCurrentMentalHealth(newSaveData.getCurrentMentalHealth());
        saveData.setMaxMentalHealth(newSaveData.getMaxMentalHealth());
        saveData.setCurrentKafein(newSaveData.getCurrentKafein());
        saveData.setMaxKafein(newSaveData.getMaxKafein());
        saveData.setUangJajan(newSaveData.getUangJajan());

        saveData.setStrength(newSaveData.getStrength());
        saveData.setIntelligence(newSaveData.getIntelligence());
        saveData.setAgility(newSaveData.getAgility());
        saveData.setLuck(newSaveData.getLuck());
        saveData.setLevelPoints(newSaveData.getLevelPoints());
        saveData.setSkillPoints(newSaveData.getSkillPoints());

        saveData.setPlayerX(newSaveData.getPlayerX());
        saveData.setPlayerY(newSaveData.getPlayerY());

        saveData.setGpa(newSaveData.getGpa());
        saveData.setEquippedWeapon(newSaveData.getEquippedWeapon());
        saveData.setEquippedArmor(newSaveData.getEquippedArmor());
        saveData.setEquippedAccessory(newSaveData.getEquippedAccessory());

        saveData.setBugExploitLevel(newSaveData.getBugExploitLevel());
        saveData.setPromptEngLevel(newSaveData.getPromptEngLevel());
        saveData.setDatabaseQueryLevel(newSaveData.getDatabaseQueryLevel());
        saveData.setOverclockingLevel(newSaveData.getOverclockingLevel());
        saveData.setStackOverflowLevel(newSaveData.getStackOverflowLevel());

        // Update inventory
        saveData.getInventory().clear();
        if (newSaveData.getInventory() != null) {
            for (InventoryItem item : newSaveData.getInventory()) {
                item.setSaveData(saveData);
                item.setId(null); // Ensure new entries are created
                saveData.getInventory().add(item);
            }
        }

        saveDataRepository.save(saveData);
        return ResponseEntity.ok("Game saved to slot " + slot + " successfully");
    }

    // ========== LOAD FROM SPECIFIC SLOT ==========
    @GetMapping("/load/{username}/{slot}")
    public ResponseEntity<SaveData> loadGame(@PathVariable String username, @PathVariable int slot) {
        if (slot < 1 || slot > 3) {
            return ResponseEntity.badRequest().build();
        }
        Optional<Player> playerOpt = playerRepository.findByUsername(username);
        if (playerOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Optional<SaveData> saveOpt = saveDataRepository.findByPlayerIdAndSlotNumber(playerOpt.get().getId(), slot);
        return saveOpt.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // ========== DELETE SLOT ==========
    @DeleteMapping("/delete/{username}/{slot}")
    public ResponseEntity<String> deleteSlot(@PathVariable String username, @PathVariable int slot) {
        if (slot < 1 || slot > 3) {
            return ResponseEntity.badRequest().body("Slot must be 1, 2, or 3");
        }
        Optional<Player> playerOpt = playerRepository.findByUsername(username);
        if (playerOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Optional<SaveData> saveOpt = saveDataRepository.findByPlayerIdAndSlotNumber(playerOpt.get().getId(), slot);
        if (saveOpt.isPresent()) {
            saveDataRepository.delete(saveOpt.get());
            return ResponseEntity.ok("Slot " + slot + " deleted");
        }
        return ResponseEntity.notFound().build();
    }
}
