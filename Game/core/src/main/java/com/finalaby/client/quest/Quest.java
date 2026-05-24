package com.finalaby.client.quest;

public class Quest {
    public enum ObjectiveType {
        KILL_ENEMY,     // Kalahkan sejumlah musuh tertentu
        COLLECT_ITEM,   // Kumpulkan item tertentu di inventory
        TALK_TO_NPC,    // Bicara ke NPC tertentu
        REACH_LOCATION  // Capai lokasi/map tertentu
    }

    public final String questId;
    public final String title;
    public final String description;
    public final String rewardDescription;

    // Objective
    public final ObjectiveType objectiveType;
    public final String objectiveTarget; // e.g. "KUIS_DADAKAN", "Flashdisk Skripsi"
    public final int objectiveCount;     // Berapa kali harus memenuhi syarat
    private int objectiveProgress;      // Progres saat ini

    // Reward
    public final int rewardMoney;
    public final int rewardLevelPoints;
    public final int rewardSkillPoints;
    public final String rewardItem;     // Nama item reward (bisa null)

    // State
    private boolean isActive = false;
    private boolean isCompleted = false;

    public Quest(String questId, String title, String description, String rewardDescription,
                 ObjectiveType objectiveType, String objectiveTarget, int objectiveCount,
                 int rewardMoney, int rewardLevelPoints, int rewardSkillPoints, String rewardItem) {
        this.questId = questId;
        this.title = title;
        this.description = description;
        this.rewardDescription = rewardDescription;
        this.objectiveType = objectiveType;
        this.objectiveTarget = objectiveTarget;
        this.objectiveCount = objectiveCount;
        this.objectiveProgress = 0;
        this.rewardMoney = rewardMoney;
        this.rewardLevelPoints = rewardLevelPoints;
        this.rewardSkillPoints = rewardSkillPoints;
        this.rewardItem = rewardItem;
    }

    /** Dipanggil saat pemain melakukan sesuatu yang cocok dengan objective */
    public boolean addProgress(String target) {
        if (isCompleted || !isActive) return false;
        if (!objectiveTarget.equalsIgnoreCase(target)) return false;

        objectiveProgress++;
        if (objectiveProgress >= objectiveCount) {
            isCompleted = true;
        }
        return true;
    }

    public void activate() { this.isActive = true; }
    public boolean isActive() { return isActive; }
    public boolean isCompleted() { return isCompleted; }
    public int getProgress() { return objectiveProgress; }
    public String getProgressText() {
        return objectiveProgress + "/" + objectiveCount;
    }
}
