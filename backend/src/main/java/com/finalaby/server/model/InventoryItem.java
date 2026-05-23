package com.finalaby.server.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
public class InventoryItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String itemName;
    private int quantity;
    private String itemType; // "WEAPON", "CONSUMABLE", "QUEST"

    @ManyToOne
    @JoinColumn(name = "save_data_id")
    @JsonIgnore
    private SaveData saveData;

    public InventoryItem() {}

    public InventoryItem(String itemName, int quantity, String itemType) {
        this.itemName = itemName;
        this.quantity = quantity;
        this.itemType = itemType;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public String getItemType() { return itemType; }
    public void setItemType(String itemType) { this.itemType = itemType; }
    public SaveData getSaveData() { return saveData; }
    public void setSaveData(SaveData saveData) { this.saveData = saveData; }
}
