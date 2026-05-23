package com.finalaby.client.pattern.factory;

public class EnemyFactory {
    public enum EnemyType {
        TUGAS_AKHIR,
        REVISI_DOSEN,
        DEADLINE_PRAKTIKUM,
        KUIS_DADAKAN
    }

    public static Enemy createEnemy(EnemyType type) {
        switch (type) {
            case TUGAS_AKHIR:
                return new Enemy("Tugas Akhir", 150, 40, 3, 140f);
            case REVISI_DOSEN:
                return new Enemy("Revisi Dosen", 80, 25, 2, 120f);
            case DEADLINE_PRAKTIKUM:
                return new Enemy("Deadline Praktikum", 50, 15, 1, 100f);
            case KUIS_DADAKAN:
                return new Enemy("Kuis Dadakan", 30, 20, 1, 150f);
            default:
                return new Enemy("Tugas Misterius", 60, 15, 2, 120f);
        }
    }
}
