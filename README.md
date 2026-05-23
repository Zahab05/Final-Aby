# Final Project ABY - RPG Mahasiswa (Oprec NETLAB 2026)

Proyek ini adalah implementasi *game* RPG bertema kehidupan mahasiswa dengan backend server untuk men-save progress. Dibangun untuk memenuhi syarat Open Recruitment Asisten Laboratorium NETLAB 2026.

## Persyaratan yang Terpenuhi
1. **Frontend Game (LibGDX)**: Tersedia di dalam folder `Game/`.
2. **Backend Server (Spring Boot)**: Tersedia di dalam folder `Backend/`.
3. **Database (PostgreSQL)**: Backend dikonfigurasi untuk terhubung ke PostgreSQL lokal (`jdbc:postgresql://localhost:5432/finalaby`).
4. **Design Patterns (Frontend)**: Telah mengimplementasikan 6 *Design Patterns*:
    - **State Pattern**: `GameStateManager` untuk mengatur transisi antar menu (Exploration, Combat, Status, Pause).
    - **Singleton Pattern**: `PlayerManager` memastikan hanya ada satu instance state pemain secara global.
    - **Observer Pattern**: `StatusState` otomatis memperbarui UI ketika `PlayerManager` (Subject) mengalami perubahan (contoh: Kafein berkurang).
    - **Factory Pattern**: `EnemyFactory` digunakan untuk instansiasi musuh secara rapi (Kuis Dadakan, Tugas Akhir, dll).
    - **Strategy Pattern**: Logika serangan dipecah ke dalam interface `CombatActionStrategy` (`BugExploitStrategy`, `PromptEngStrategy`, dll).
    - **Command Pattern**: Input pergerakan di `ExplorationState` diekstraksi menggunakan `InputHandler` dan dieksekusi melalui `MoveCommand`.

## Cara Menjalankan

### Backend
1. Pastikan server PostgreSQL menyala di port `5432` dengan database `finalaby` (user/pass: `postgres`/`postgres`).
2. Masuk ke folder `Backend/` dan jalankan:
   ```bash
   ./gradlew bootRun
   ```

### Game (Frontend)
1. Buka terminal baru, masuk ke folder `Game/`.
2. Jalankan *desktop launcher*:
   ```bash
   ./gradlew desktop:run
   ```
3. Tekan tombol A/S/D/W untuk bergerak.
4. Tekan ESC untuk Pause Menu dan menyimpan *game* (Save Game) ke Backend PostgreSQL!
