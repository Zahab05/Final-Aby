package com.finalaby.client.quest;

import com.finalaby.client.model.PlayerManager;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * QuestManager — Singleton yang mengelola semua quest aktif dan selesai.
 * Pattern: Singleton
 */
public class QuestManager {
    private static QuestManager instance;

    private final Map<String, Quest> allQuests = new LinkedHashMap<>();
    private final List<String> completedQuestIds = new ArrayList<>();

    // Callback untuk memberi tahu siapa pun bahwa ada quest yang baru selesai
    private String lastCompletionMessage = null;

    private QuestManager() {
        initQuests();
    }

    public static QuestManager getInstance() {
        if (instance == null) {
            instance = new QuestManager();
        }
        return instance;
    }

    /** Inisialisasi seluruh daftar quest yang tersedia di game */
    private void initQuests() {
        // Quest dari Kating (quest pemburu musuh)
        allQuests.put("q01_kuis_hunter",
            new Quest("q01_kuis_hunter",
                "Pemburu Kuis Dadakan",
                "Kating: 'Dek, ada banyak 'Kuis Dadakan' berkeliaran di kampus ini.\n" +
                "Kalahkan 2 Kuis Dadakan buat latihan mental mahasiswa baru yuk!'",
                "Reward: Rp15.000 + 1 Skill Point",
                Quest.ObjectiveType.KILL_ENEMY, "KUIS_DADAKAN", 2,
                15000, 0, 1, null
            )
        );

        // Quest dari Kating (collect item)
        allQuests.put("q02_flashdisk",
            new Quest("q02_flashdisk",
                "Cari Flashdisk Skripsi!",
                "Kating: 'Aduh, Flashdisk Skripsi aku ketinggalan di Kantin Teknik!\n" +
                "Tolong ambilkan dong, ada di loker sana. Nanti aku kasih upah!'",
                "Reward: Rp25.000 + 1 Level Point",
                Quest.ObjectiveType.COLLECT_ITEM, "Flashdisk Skripsi", 1,
                25000, 1, 0, null
            )
        );

        // Quest dari Dosen (boss battle remedial)
        allQuests.put("q03_remedial",
            new Quest("q03_remedial",
                "Ujian Remedial Dosen",
                "Dosen: 'IPK kamu di bawah standar. Kamu harus menghadapi Tugas Akhir\n" +
                "dan Revisi Dosen sekarang juga sebagai remedial! Hadapi mereka!'",
                "Reward: IPK +0.1 + Rp30.000 + 1 Level Point",
                Quest.ObjectiveType.KILL_ENEMY, "TUGAS_AKHIR", 1,
                30000, 1, 0, null
            )
        );
    }

    /** Pemain menerima quest dari NPC */
    public boolean acceptQuest(String questId) {
        Quest q = allQuests.get(questId);
        if (q == null || q.isActive() || q.isCompleted()) return false;
        q.activate();
        return true;
    }

    /** Dipanggil oleh CombatState setelah membunuh musuh */
    public void notifyKill(String enemyTypeName) {
        for (Quest q : allQuests.values()) {
            if (!q.isActive() || q.isCompleted()) continue;
            if (q.objectiveType == Quest.ObjectiveType.KILL_ENEMY) {
                if (q.addProgress(enemyTypeName)) {
                    if (q.isCompleted()) {
                        lastCompletionMessage = "✔ Quest Selesai: \"" + q.title + "\"! Lapor ke NPC untuk reward.";
                    }
                }
            }
        }
    }

    /** Dipanggil saat pemain mengambil/memiliki item */
    public void notifyItemCollected(String itemName) {
        for (Quest q : allQuests.values()) {
            if (!q.isActive() || q.isCompleted()) continue;
            if (q.objectiveType == Quest.ObjectiveType.COLLECT_ITEM) {
                if (q.addProgress(itemName)) {
                    if (q.isCompleted()) {
                        lastCompletionMessage = "✔ Quest Selesai: \"" + q.title + "\"! Lapor ke NPC untuk reward.";
                    }
                }
            }
        }
    }

    /**
     * Dipanggil saat pemain melaporkan quest ke NPC.
     * Jika quest sudah selesai, berikan reward dan kembalikan pesan sukses.
     */
    public String claimReward(String questId) {
        Quest q = allQuests.get(questId);
        if (q == null || !q.isCompleted()) return null;
        if (completedQuestIds.contains(questId)) return null; // Sudah diklaim

        completedQuestIds.add(questId);
        PlayerManager pm = PlayerManager.getInstance();
        pm.setUangJajan(pm.getUangJajan() + q.rewardMoney);
        pm.setLevelPoints(pm.getLevelPoints() + q.rewardLevelPoints);
        pm.setSkillPoints(pm.getSkillPoints() + q.rewardSkillPoints);
        if (q.rewardItem != null) {
            pm.buyItem(q.rewardItem, 0);
        }

        return String.format("Quest '%s' selesai! Menerima: %s", q.title, q.rewardDescription);
    }

    public Quest getQuest(String questId) { return allQuests.get(questId); }
    public boolean isQuestActive(String questId) {
        Quest q = allQuests.get(questId);
        return q != null && q.isActive();
    }
    public boolean isQuestCompleted(String questId) {
        Quest q = allQuests.get(questId);
        return q != null && q.isCompleted();
    }
    public boolean isQuestClaimed(String questId) { return completedQuestIds.contains(questId); }

    public String pollCompletionMessage() {
        String msg = lastCompletionMessage;
        lastCompletionMessage = null;
        return msg;
    }

    public List<Quest> getActiveQuests() {
        List<Quest> active = new ArrayList<>();
        for (Quest q : allQuests.values()) {
            if (q.isActive() && !isQuestClaimed(q.questId)) active.add(q);
        }
        return active;
    }

    /** Reset saat New Game */
    public void reset() {
        instance = null; // Force re-init on next getInstance()
    }
}
