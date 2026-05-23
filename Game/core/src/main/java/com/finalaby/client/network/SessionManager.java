package com.finalaby.client.network;

public class SessionManager {
    private static String currentUsername = null;
    private static int currentSlot = -1;
    private static long sessionStartTime = 0;
    private static long loadedPlaytimeSeconds = 0;
    private static int currentMapId = 0;
    private static String currentLocationName = "Kampus";
    private static float currentPlayerX = 400;
    private static float currentPlayerY = 300;

    public static void startSession(String username) {
        currentUsername = username;
        sessionStartTime = System.currentTimeMillis() / 1000;
    }

    public static void setSlot(int slot) {
        currentSlot = slot;
    }

    public static void setLoadedPlaytime(long seconds) {
        loadedPlaytimeSeconds = seconds;
        sessionStartTime = System.currentTimeMillis() / 1000;
    }

    public static long getTotalPlaytimeSeconds() {
        long currentSessionSeconds = (System.currentTimeMillis() / 1000) - sessionStartTime;
        return loadedPlaytimeSeconds + currentSessionSeconds;
    }

    public static void updateMapInfo(int mapId, String locationName) {
        currentMapId = mapId;
        currentLocationName = locationName;
    }

    public static void updatePlayerPosition(float x, float y) {
        currentPlayerX = x;
        currentPlayerY = y;
    }

    public static String getCurrentUsername() { return currentUsername; }
    public static int getCurrentSlot() { return currentSlot; }
    public static int getCurrentMapId() { return currentMapId; }
    public static String getCurrentLocationName() { return currentLocationName; }
    public static float getCurrentPlayerX() { return currentPlayerX; }
    public static float getCurrentPlayerY() { return currentPlayerY; }

    public static void reset() {
        currentUsername = null;
        currentSlot = -1;
        sessionStartTime = 0;
        loadedPlaytimeSeconds = 0;
        currentMapId = 0;
        currentLocationName = "Kampus";
        currentPlayerX = 400;
        currentPlayerY = 300;
    }
}
