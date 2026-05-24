package com.finalaby.client.world;

import com.finalaby.client.pattern.factory.EnemyFactory;

/**
 * MapEnemy — Representasi musuh yang bergerak di peta eksplorasi.
 * Musuh ini BUKAN enemy di battle, hanya representasi posisinya di map.
 * Saat menyentuh pemain, memicu CombatState dengan tipe yang ditentukan.
 */
public class MapEnemy {
    public float x, y;
    public float speed;
    public EnemyFactory.EnemyType type;
    public String displayName;
    public boolean defeated = false;

    // Warna untuk rendering (R,G,B)
    public float colorR, colorG, colorB;

    // ID unik untuk identifikasi setelah combat
    public final int id;
    private static int idCounter = 0;

    public MapEnemy(float x, float y, EnemyFactory.EnemyType type, float speed) {
        this.x = x;
        this.y = y;
        this.type = type;
        this.speed = speed;
        this.id = idCounter++;

        switch (type) {
            case KUIS_DADAKAN:
                this.displayName = "Kuis Dadakan!";
                this.colorR = 0.9f; this.colorG = 0.3f; this.colorB = 0.3f; // Red
                break;
            case DEADLINE_PRAKTIKUM:
                this.displayName = "Deadline!";
                this.colorR = 0.9f; this.colorG = 0.6f; this.colorB = 0.1f; // Orange
                break;
            case REVISI_DOSEN:
                this.displayName = "Revisi Dosen";
                this.colorR = 0.7f; this.colorG = 0.2f; this.colorB = 0.8f; // Purple
                break;
            case TUGAS_AKHIR:
                this.displayName = "TUGAS AKHIR!";
                this.colorR = 1f; this.colorG = 0.1f; this.colorB = 0.1f;   // Bright Red
                break;
            default:
                this.displayName = "???";
                this.colorR = 0.5f; this.colorG = 0.5f; this.colorB = 0.5f;
                break;
        }
    }

    /**
     * Update posisi musuh: bergerak mendekati pemain jika dekat (mode chase).
     * Jika pemain jauh, musuh melakukan patrol kecil-kecilan.
     */
    public void update(float playerX, float playerY, float dt) {
        float dx = playerX - x;
        float dy = playerY - y;
        float dist = (float) Math.sqrt(dx * dx + dy * dy);

        if (dist < 200f && dist > 1f) {
            // Chase mode: mendekat ke pemain
            x += (dx / dist) * speed * dt;
            y += (dy / dist) * speed * dt;
        }
        // Clamp in bounds
        x = Math.max(10f, Math.min(x, 758f));
        y = Math.max(10f, Math.min(y, 558f));
    }

    public float distanceTo(float px, float py) {
        float dx = px - x;
        float dy = py - y;
        return (float) Math.sqrt(dx * dx + dy * dy);
    }
}
