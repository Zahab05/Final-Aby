package com.finalaby.client.state;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.finalaby.client.model.PlayerManager;
import com.finalaby.client.network.NetworkManager;
import com.finalaby.client.network.SessionManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SaveLoadState extends State {

    public enum Mode { SAVE, LOAD }

    private Mode mode;
    private BitmapFont titleFont;
    private BitmapFont font;
    private BitmapFont smallFont;
    private ShapeRenderer shapeRenderer;

    private int selectedSlot = 0; // 0, 1, 2 (maps to slot 1, 2, 3)
    private List<Map<String, Object>> slotData;
    private boolean isLoading = true;
    private String feedbackMessage = "";
    private Color feedbackColor = Color.WHITE;
    private boolean waitingForAction = false;

    public SaveLoadState(GameStateManager gsm, Mode mode) {
        super(gsm);
        this.mode = mode;

        titleFont = new BitmapFont();
        titleFont.getData().setScale(2.2f);
        titleFont.setColor(Color.valueOf("FF6B35"));

        font = new BitmapFont();
        font.getData().setScale(1.2f);
        font.setColor(Color.WHITE);

        smallFont = new BitmapFont();
        smallFont.getData().setScale(1f);
        smallFont.setColor(Color.LIGHT_GRAY);

        shapeRenderer = new ShapeRenderer();
        slotData = new ArrayList<>();

        // Fetch slot data from server
        fetchSlotData();
    }

    private void fetchSlotData() {
        isLoading = true;
        feedbackMessage = "Memuat data slot...";
        feedbackColor = Color.CYAN;

        String username = SessionManager.getCurrentUsername();
        if (username == null) {
            feedbackMessage = "Error: Belum login!";
            feedbackColor = Color.RED;
            isLoading = false;
            return;
        }

        NetworkManager.getSlotSummaries(username, new NetworkManager.SlotCallback() {
            @Override
            public void onSuccess(List<Map<String, Object>> slots) {
                Gdx.app.postRunnable(() -> {
                    slotData = slots;
                    isLoading = false;
                    feedbackMessage = "";
                });
            }

            @Override
            public void onFailure(String error) {
                Gdx.app.postRunnable(() -> {
                    isLoading = false;
                    feedbackMessage = "Gagal memuat: " + error;
                    feedbackColor = Color.RED;
                });
            }
        });
    }

    @Override
    public void handleInput() {
        if (isLoading || waitingForAction) return;

        if (Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.W)) {
            selectedSlot = (selectedSlot - 1 + 3) % 3;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN) || Gdx.input.isKeyJustPressed(Input.Keys.S)) {
            selectedSlot = (selectedSlot + 1) % 3;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            gsm.pop();
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            int slotNumber = selectedSlot + 1;
            if (mode == Mode.SAVE) {
                performSave(slotNumber);
            } else {
                // LOAD mode: only load non-empty slots
                if (slotData.size() > selectedSlot) {
                    Map<String, Object> slot = slotData.get(selectedSlot);
                    boolean isEmpty = (boolean) slot.get("isEmpty");
                    if (!isEmpty) {
                        performLoad(slotNumber);
                    } else {
                        feedbackMessage = "Slot ini kosong!";
                        feedbackColor = Color.YELLOW;
                    }
                }
            }
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.DEL) || Gdx.input.isKeyJustPressed(Input.Keys.FORWARD_DEL)) {
            if (slotData.size() > selectedSlot) {
                Map<String, Object> slot = slotData.get(selectedSlot);
                boolean isEmpty = (boolean) slot.get("isEmpty");
                if (!isEmpty) {
                    performDelete(selectedSlot + 1);
                }
            }
        }
    }

    private void performSave(int slotNumber) {
        waitingForAction = true;
        feedbackMessage = "Menyimpan ke Slot " + slotNumber + "...";
        feedbackColor = Color.CYAN;

        SessionManager.setSlot(slotNumber);
        String username = SessionManager.getCurrentUsername();

        NetworkManager.saveGame(username, slotNumber, new NetworkManager.NetworkCallback() {
            @Override
            public void onSuccess(String response) {
                Gdx.app.postRunnable(() -> {
                    waitingForAction = false;
                    feedbackMessage = "Berhasil disimpan di Slot " + slotNumber + "!";
                    feedbackColor = Color.GREEN;
                    fetchSlotData(); // Refresh
                });
            }
            @Override
            public void onFailure(String error) {
                Gdx.app.postRunnable(() -> {
                    waitingForAction = false;
                    feedbackMessage = "Gagal menyimpan: " + error;
                    feedbackColor = Color.RED;
                });
            }
        });
    }

    private void performLoad(int slotNumber) {
        waitingForAction = true;
        feedbackMessage = "Memuat dari Slot " + slotNumber + "...";
        feedbackColor = Color.CYAN;

        String username = SessionManager.getCurrentUsername();
        SessionManager.setSlot(slotNumber);

        NetworkManager.loadGame(username, slotNumber, new NetworkManager.NetworkCallback() {
            @Override
            public void onSuccess(String response) {
                Gdx.app.postRunnable(() -> {
                    waitingForAction = false;
                    // Navigate to exploration at the saved map position
                    int mapId = SessionManager.getCurrentMapId();
                    float px = SessionManager.getCurrentPlayerX();
                    float py = SessionManager.getCurrentPlayerY();
                    gsm.set(new ExplorationState(gsm, mapId, px, py));
                });
            }
            @Override
            public void onFailure(String error) {
                Gdx.app.postRunnable(() -> {
                    waitingForAction = false;
                    feedbackMessage = "Gagal memuat: " + error;
                    feedbackColor = Color.RED;
                });
            }
        });
    }

    private void performDelete(int slotNumber) {
        waitingForAction = true;
        feedbackMessage = "Menghapus Slot " + slotNumber + "...";
        feedbackColor = Color.YELLOW;

        String username = SessionManager.getCurrentUsername();

        NetworkManager.deleteSlot(username, slotNumber, new NetworkManager.NetworkCallback() {
            @Override
            public void onSuccess(String response) {
                Gdx.app.postRunnable(() -> {
                    waitingForAction = false;
                    feedbackMessage = "Slot " + slotNumber + " dihapus.";
                    feedbackColor = Color.GREEN;
                    fetchSlotData();
                });
            }
            @Override
            public void onFailure(String error) {
                Gdx.app.postRunnable(() -> {
                    waitingForAction = false;
                    feedbackMessage = "Gagal menghapus: " + error;
                    feedbackColor = Color.RED;
                });
            }
        });
    }

    @Override
    public void update(float dt) {}

    @Override
    public void render(SpriteBatch sb) {
        Gdx.gl.glClearColor(0.1f, 0.05f, 0.08f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        // Header background
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.15f, 0.08f, 0.12f, 0.9f);
        shapeRenderer.rect(50, 520, 700, 55);
        // Orange accent line under header
        shapeRenderer.setColor(1f, 0.42f, 0.21f, 1f);
        shapeRenderer.rect(50, 518, 700, 3);

        // Draw 3 slot boxes
        for (int i = 0; i < 3; i++) {
            float y = 370 - i * 155;
            boolean isSelected = (i == selectedSlot);

            // Slot background
            if (isSelected) {
                shapeRenderer.setColor(0.25f, 0.15f, 0.22f, 0.95f);
            } else {
                shapeRenderer.setColor(0.16f, 0.09f, 0.14f, 0.85f);
            }
            shapeRenderer.rect(80, y, 640, 140);

            // Selection border highlight
            if (isSelected) {
                shapeRenderer.setColor(1f, 0.42f, 0.21f, 1f);
                shapeRenderer.rect(80, y, 640, 3); // bottom
                shapeRenderer.rect(80, y + 137, 640, 3); // top
                shapeRenderer.rect(80, y, 3, 140); // left
                shapeRenderer.rect(717, y, 3, 140); // right
            }
        }

        // Feedback area
        shapeRenderer.setColor(0.12f, 0.06f, 0.1f, 0.9f);
        shapeRenderer.rect(50, 20, 700, 40);
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        sb.begin();

        // Title
        String titleText = (mode == Mode.SAVE) ? "SAVE GAME" : "LOAD GAME";
        titleFont.draw(sb, titleText, 280, 565);

        // Draw slot contents
        for (int i = 0; i < 3; i++) {
            float y = 370 - i * 155;
            int slotNum = i + 1;
            boolean isSelected = (i == selectedSlot);

            if (isLoading) {
                font.setColor(Color.GRAY);
                font.draw(sb, "Slot " + slotNum + " — Memuat...", 110, y + 120);
            } else if (slotData.size() > i) {
                Map<String, Object> slot = slotData.get(i);
                boolean isEmpty = (boolean) slot.get("isEmpty");

                if (isEmpty) {
                    font.setColor(isSelected ? Color.LIGHT_GRAY : Color.GRAY);
                    font.draw(sb, "Slot " + slotNum + " — [KOSONG]", 110, y + 120);
                    smallFont.setColor(Color.DARK_GRAY);
                    if (mode == Mode.SAVE) {
                        smallFont.draw(sb, "Tekan ENTER untuk menyimpan di sini", 110, y + 85);
                    } else {
                        smallFont.draw(sb, "Tidak ada data tersimpan", 110, y + 85);
                    }
                } else {
                    // Slot header
                    font.setColor(isSelected ? Color.valueOf("FF6B35") : Color.WHITE);
                    String charName = slot.get("characterName") != null ? slot.get("characterName").toString() : "Yusri";
                    font.draw(sb, "Slot " + slotNum + " — " + charName, 110, y + 125);

                    // Stats line
                    smallFont.setColor(Color.valueOf("FFD700")); // Gold
                    double gpa = slot.get("gpa") != null ? ((Number)slot.get("gpa")).doubleValue() : 0;
                    int mh = slot.get("currentMentalHealth") != null ? ((Number)slot.get("currentMentalHealth")).intValue() : 0;
                    int maxMh = slot.get("maxMentalHealth") != null ? ((Number)slot.get("maxMentalHealth")).intValue() : 0;
                    int money = slot.get("uangJajan") != null ? ((Number)slot.get("uangJajan")).intValue() : 0;
                    smallFont.draw(sb, String.format("IPK: %.2f  |  Sanity: %d/%d  |  Rp %,d", gpa, mh, maxMh, money), 110, y + 95);

                    // Location & time
                    smallFont.setColor(Color.LIGHT_GRAY);
                    String loc = slot.get("locationName") != null ? slot.get("locationName").toString() : "???";
                    String lastSaved = slot.get("lastSavedAt") != null ? slot.get("lastSavedAt").toString() : "???";
                    // Format lastSaved to be shorter
                    if (lastSaved.length() > 16) lastSaved = lastSaved.substring(0, 16).replace("T", " ");
                    smallFont.draw(sb, "Lokasi: " + loc + "  |  Disimpan: " + lastSaved, 110, y + 65);

                    // Playtime
                    long playtime = slot.get("totalPlaytimeSeconds") != null ? ((Number)slot.get("totalPlaytimeSeconds")).longValue() : 0;
                    long hours = playtime / 3600;
                    long mins = (playtime % 3600) / 60;
                    long secs = playtime % 60;
                    smallFont.setColor(Color.GRAY);
                    smallFont.draw(sb, String.format("Waktu Bermain: %02d:%02d:%02d", hours, mins, secs), 110, y + 40);

                    // Delete hint
                    smallFont.setColor(Color.DARK_GRAY);
                    if (isSelected) {
                        smallFont.draw(sb, "[DEL] Hapus", 580, y + 40);
                    }
                }
            }
        }

        // Feedback message
        if (!feedbackMessage.isEmpty()) {
            smallFont.setColor(feedbackColor);
            smallFont.draw(sb, feedbackMessage, 70, 48);
        }

        // Controls hint
        smallFont.setColor(Color.DARK_GRAY);
        smallFont.draw(sb, "W/S: Navigasi  |  ENTER: Pilih  |  ESC: Kembali", 230, 15);

        sb.end();
    }

    @Override
    public void dispose() {
        titleFont.dispose();
        font.dispose();
        smallFont.dispose();
        shapeRenderer.dispose();
    }
}
