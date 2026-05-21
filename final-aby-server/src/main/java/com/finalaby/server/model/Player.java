package com.finalaby.server.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
public class Player {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String password; // In a real app, use hashing

    @OneToOne(cascade = CascadeType.ALL)
    private SaveData saveData;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public SaveData getSaveData() { return saveData; }
    public void setSaveData(SaveData saveData) { this.saveData = saveData; }
}
