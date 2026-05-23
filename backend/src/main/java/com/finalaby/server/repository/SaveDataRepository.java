package com.finalaby.server.repository;

import com.finalaby.server.model.SaveData;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SaveDataRepository extends JpaRepository<SaveData, Long> {
    List<SaveData> findByPlayerIdOrderBySlotNumber(Long playerId);
    Optional<SaveData> findByPlayerIdAndSlotNumber(Long playerId, int slotNumber);
}
