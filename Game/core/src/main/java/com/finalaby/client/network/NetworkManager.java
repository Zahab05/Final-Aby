package com.finalaby.client.network;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.net.HttpRequestBuilder;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.finalaby.client.model.PlayerManager;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class NetworkManager {
    private static final String SERVER_URL = "http://localhost:8080/api/game";

    // ========== CALLBACK INTERFACES ==========

    public interface NetworkCallback {
        void onSuccess(String response);
        void onFailure(String error);
    }

    public interface SlotCallback {
        void onSuccess(List<Map<String, Object>> slots);
        void onFailure(String error);
    }

    // ========== LOGIN ==========
    public static void login(String username, String password, NetworkCallback callback) {
        HttpRequestBuilder requestBuilder = new HttpRequestBuilder();
        Net.HttpRequest request = requestBuilder.newRequest()
            .method(Net.HttpMethods.POST)
            .url(SERVER_URL + "/login?username=" + encodeParam(username) + "&password=" + encodeParam(password))
            .build();

        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                String result = httpResponse.getResultAsString();
                int status = httpResponse.getStatus().getStatusCode();
                if (status == 200) {
                    Gdx.app.log("NetworkManager", "Login successful");
                    callback.onSuccess(result);
                } else {
                    Gdx.app.log("NetworkManager", "Login failed: " + result);
                    callback.onFailure(result);
                }
            }
            @Override
            public void failed(Throwable t) {
                Gdx.app.error("NetworkManager", "Login request failed", t);
                callback.onFailure("Connection error: " + t.getMessage());
            }
            @Override
            public void cancelled() {
                callback.onFailure("Request cancelled");
            }
        });
    }

    // ========== REGISTER ==========
    public static void register(String username, String password, NetworkCallback callback) {
        HttpRequestBuilder requestBuilder = new HttpRequestBuilder();
        Net.HttpRequest request = requestBuilder.newRequest()
            .method(Net.HttpMethods.POST)
            .url(SERVER_URL + "/register?username=" + encodeParam(username) + "&password=" + encodeParam(password))
            .build();

        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                String result = httpResponse.getResultAsString();
                int status = httpResponse.getStatus().getStatusCode();
                if (status == 200) {
                    Gdx.app.log("NetworkManager", "Register successful");
                    callback.onSuccess(result);
                } else {
                    Gdx.app.log("NetworkManager", "Register failed: " + result);
                    callback.onFailure(result);
                }
            }
            @Override
            public void failed(Throwable t) {
                Gdx.app.error("NetworkManager", "Register request failed", t);
                callback.onFailure("Connection error: " + t.getMessage());
            }
            @Override
            public void cancelled() {
                callback.onFailure("Request cancelled");
            }
        });
    }

    // ========== GET SLOT SUMMARIES ==========
    public static void getSlotSummaries(String username, SlotCallback callback) {
        HttpRequestBuilder requestBuilder = new HttpRequestBuilder();
        Net.HttpRequest request = requestBuilder.newRequest()
            .method(Net.HttpMethods.GET)
            .url(SERVER_URL + "/slots/" + encodeParam(username))
            .build();

        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                String result = httpResponse.getResultAsString();
                int status = httpResponse.getStatus().getStatusCode();
                if (status == 200) {
                    try {
                        JsonReader reader = new JsonReader();
                        JsonValue root = reader.parse(result);
                        List<Map<String, Object>> slots = new ArrayList<>();

                        for (JsonValue slotJson = root.child; slotJson != null; slotJson = slotJson.next) {
                            Map<String, Object> slot = new LinkedHashMap<>();
                            slot.put("slotNumber", slotJson.getInt("slotNumber"));
                            slot.put("isEmpty", slotJson.getBoolean("isEmpty"));

                            if (!slotJson.getBoolean("isEmpty")) {
                                slot.put("characterName", slotJson.getString("characterName", "Yusri"));
                                slot.put("gpa", slotJson.getDouble("gpa", 0));
                                slot.put("currentMentalHealth", slotJson.getInt("currentMentalHealth", 0));
                                slot.put("maxMentalHealth", slotJson.getInt("maxMentalHealth", 0));
                                slot.put("locationName", slotJson.getString("locationName", "???"));
                                slot.put("mapId", slotJson.getInt("mapId", 0));
                                slot.put("lastSavedAt", slotJson.getString("lastSavedAt", null));
                                slot.put("totalPlaytimeSeconds", slotJson.getLong("totalPlaytimeSeconds", 0));
                                slot.put("uangJajan", slotJson.getInt("uangJajan", 0));
                            }
                            slots.add(slot);
                        }
                        callback.onSuccess(slots);
                    } catch (Exception e) {
                        Gdx.app.error("NetworkManager", "Error parsing slot data", e);
                        callback.onFailure("Parse error: " + e.getMessage());
                    }
                } else {
                    callback.onFailure("Server error: " + status);
                }
            }
            @Override
            public void failed(Throwable t) {
                Gdx.app.error("NetworkManager", "Get slots failed", t);
                callback.onFailure("Connection error: " + t.getMessage());
            }
            @Override
            public void cancelled() {
                callback.onFailure("Request cancelled");
            }
        });
    }

    // ========== SAVE GAME (Slot-based) ==========
    public static void saveGame(String username, int slotNumber, NetworkCallback callback) {
        HttpRequestBuilder requestBuilder = new HttpRequestBuilder();
        PlayerManager pm = PlayerManager.getInstance();

        // Build JSON with proper inventory sync and correct values
        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"characterName\": \"Yusri\",");
        json.append("\"locationName\": \"").append(escapeJson(SessionManager.getCurrentLocationName())).append("\",");
        json.append("\"mapId\": ").append(SessionManager.getCurrentMapId()).append(",");
        json.append("\"totalPlaytimeSeconds\": ").append(SessionManager.getTotalPlaytimeSeconds()).append(",");

        // Core stats
        json.append("\"currentMentalHealth\": ").append(pm.getMentalHealth()).append(",");
        json.append("\"maxMentalHealth\": ").append(pm.getMaxMentalHealth()).append(",");
        json.append("\"currentKafein\": ").append(pm.getKafein()).append(",");
        json.append("\"maxKafein\": ").append(pm.getMaxKafein()).append(",");
        json.append("\"uangJajan\": ").append(pm.getUangJajan()).append(",");

        // Attributes
        json.append("\"strength\": ").append(pm.getStrength()).append(",");
        json.append("\"intelligence\": ").append(pm.getIntelligence()).append(",");
        json.append("\"agility\": ").append(pm.getAgility()).append(",");
        json.append("\"luck\": ").append(pm.getLuck()).append(",");

        // Progression
        json.append("\"playerLevel\": ").append(pm.getLevel()).append(",");
        json.append("\"currentExp\": ").append(pm.getExp()).append(",");
        json.append("\"skillPoints\": ").append(pm.getSkillPoints()).append(",");
        json.append("\"levelPoints\": ").append(pm.getLevelPoints()).append(",");

        // Position (actual values now!)
        json.append("\"playerX\": ").append(SessionManager.getCurrentPlayerX()).append(",");
        json.append("\"playerY\": ").append(SessionManager.getCurrentPlayerY()).append(",");

        // GPA
        json.append("\"gpa\": ").append(pm.getGpa()).append(",");

        // Equipment
        json.append("\"equippedWeapon\": \"").append(escapeJson(pm.getEquippedWeapon() != null ? pm.getEquippedWeapon() : "None")).append("\",");
        json.append("\"equippedArmor\": \"").append(escapeJson(pm.getEquippedArmor() != null ? pm.getEquippedArmor() : "None")).append("\",");
        json.append("\"equippedAccessory\": \"").append(escapeJson(pm.getEquippedAccessory() != null ? pm.getEquippedAccessory() : "None")).append("\",");

        // Skill tree (BUG FIX: overclocking was hardcoded to 0 before!)
        json.append("\"bugExploitLevel\": ").append(pm.getBugExploitLevel()).append(",");
        json.append("\"promptEngLevel\": ").append(pm.getPromptEngLevel()).append(",");
        json.append("\"databaseQueryLevel\": ").append(pm.getDatabaseQueryLevel()).append(",");
        json.append("\"overclockingLevel\": ").append(pm.getOverclockingLevel()).append(",");
        json.append("\"stackOverflowLevel\": ").append(pm.getStackOverflowLevel()).append(",");

        // Inventory - full sync!
        json.append("\"inventory\": [");
        boolean first = true;

        // Consumable items
        for (String item : pm.getItemsInventory()) {
            if (!first) json.append(",");
            json.append("{\"itemName\":\"").append(escapeJson(item)).append("\",\"quantity\":1,\"itemType\":\"CONSUMABLE\"}");
            first = false;
        }

        // Weapons inventory
        for (String weapon : pm.getWeaponsInventory()) {
            if (!first) json.append(",");
            json.append("{\"itemName\":\"").append(escapeJson(weapon)).append("\",\"quantity\":1,\"itemType\":\"WEAPON\"}");
            first = false;
        }

        // Armor inventory
        for (String armor : pm.getArmorInventory()) {
            if (!first) json.append(",");
            json.append("{\"itemName\":\"").append(escapeJson(armor)).append("\",\"quantity\":1,\"itemType\":\"ARMOR\"}");
            first = false;
        }

        // Accessory inventory
        for (String acc : pm.getAccessoryInventory()) {
            if (!first) json.append(",");
            json.append("{\"itemName\":\"").append(escapeJson(acc)).append("\",\"quantity\":1,\"itemType\":\"ACCESSORY\"}");
            first = false;
        }

        // Quest items
        for (String quest : pm.getQuestItemsInventory()) {
            if (!first) json.append(",");
            json.append("{\"itemName\":\"").append(escapeJson(quest)).append("\",\"quantity\":1,\"itemType\":\"QUEST\"}");
            first = false;
        }

        json.append("]");
        json.append("}");

        Net.HttpRequest request = requestBuilder.newRequest()
            .method(Net.HttpMethods.POST)
            .url(SERVER_URL + "/save/" + encodeParam(username) + "/" + slotNumber)
            .header("Content-Type", "application/json")
            .content(json.toString())
            .build();

        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                String result = httpResponse.getResultAsString();
                int status = httpResponse.getStatus().getStatusCode();
                if (status == 200) {
                    Gdx.app.log("NetworkManager", "Save successful: " + result);
                    if (callback != null) callback.onSuccess(result);
                } else {
                    Gdx.app.log("NetworkManager", "Save failed: " + result);
                    if (callback != null) callback.onFailure(result);
                }
            }
            @Override
            public void failed(Throwable t) {
                Gdx.app.error("NetworkManager", "Save failed", t);
                if (callback != null) callback.onFailure("Connection error: " + t.getMessage());
            }
            @Override
            public void cancelled() {
                Gdx.app.log("NetworkManager", "Save cancelled");
                if (callback != null) callback.onFailure("Request cancelled");
            }
        });
    }

    // ========== LOAD GAME (Slot-based) ==========
    public static void loadGame(String username, int slotNumber, NetworkCallback callback) {
        HttpRequestBuilder requestBuilder = new HttpRequestBuilder();
        Net.HttpRequest request = requestBuilder.newRequest()
            .method(Net.HttpMethods.GET)
            .url(SERVER_URL + "/load/" + encodeParam(username) + "/" + slotNumber)
            .build();

        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                String responseString = httpResponse.getResultAsString();
                int status = httpResponse.getStatus().getStatusCode();

                if (status != 200 || responseString == null || responseString.isEmpty()) {
                    Gdx.app.error("NetworkManager", "Load failed. Status: " + status);
                    if (callback != null) callback.onFailure("Slot tidak ditemukan");
                    return;
                }

                try {
                    JsonReader reader = new JsonReader();
                    JsonValue root = reader.parse(responseString);
                    PlayerManager pm = PlayerManager.getInstance();

                    // Core stats
                    pm.setMentalHealth(root.getInt("currentMentalHealth"));
                    pm.setMaxMentalHealth(root.getInt("maxMentalHealth"));
                    pm.setKafein(root.getInt("currentKafein"));
                    pm.setMaxKafein(root.getInt("maxKafein"));
                    pm.setUangJajan(root.getInt("uangJajan"));

                    // Attributes
                    pm.setStrength(root.getInt("strength"));
                    pm.setIntelligence(root.getInt("intelligence"));
                    pm.setAgility(root.getInt("agility"));
                    pm.setLuck(root.getInt("luck"));

                    // Progression
                    if (root.has("playerLevel")) pm.setLevel(root.getInt("playerLevel"));
                    else pm.setLevel(1); // default if old save
                    if (root.has("currentExp")) pm.setExp(root.getInt("currentExp"));
                    else pm.setExp(0);
                    pm.setSkillPoints(root.getInt("skillPoints"));
                    pm.setLevelPoints(root.getInt("levelPoints"));

                    // GPA
                    pm.setGpa(root.getDouble("gpa"));

                    // Equipment
                    pm.setEquippedWeapon(root.getString("equippedWeapon"));
                    pm.setEquippedArmor(root.getString("equippedArmor"));
                    pm.setEquippedAccessory(root.getString("equippedAccessory"));

                    // Skill tree
                    pm.setBugExploitLevel(root.getInt("bugExploitLevel"));
                    pm.setPromptEngLevel(root.getInt("promptEngLevel"));
                    pm.setDatabaseQueryLevel(root.getInt("databaseQueryLevel"));
                    pm.setOverclockingLevel(root.getInt("overclockingLevel"));
                    pm.setStackOverflowLevel(root.getInt("stackOverflowLevel"));
                    
                    pm.refreshEquippedSkills();

                    // Inventory - full restore!
                    List<String> items = new ArrayList<>();
                    List<String> weapons = new ArrayList<>();
                    List<String> armorList = new ArrayList<>();
                    List<String> accList = new ArrayList<>();
                    List<String> questItems = new ArrayList<>();

                    JsonValue inventoryArray = root.get("inventory");
                    if (inventoryArray != null) {
                        for (JsonValue itemJson = inventoryArray.child; itemJson != null; itemJson = itemJson.next) {
                            String itemName = itemJson.getString("itemName");
                            String itemType = itemJson.getString("itemType", "CONSUMABLE");
                            int quantity = itemJson.getInt("quantity", 1);
                            // Add items based on quantity
                            for (int q = 0; q < quantity; q++) {
                                switch (itemType) {
                                    case "WEAPON":
                                        weapons.add(itemName);
                                        break;
                                    case "ARMOR":
                                        armorList.add(itemName);
                                        break;
                                    case "ACCESSORY":
                                        accList.add(itemName);
                                        break;
                                    case "QUEST":
                                        questItems.add(itemName);
                                        break;
                                    case "CONSUMABLE":
                                    default:
                                        items.add(itemName);
                                        break;
                                }
                            }
                        }
                    }
                    pm.setItemsInventory(items);
                    pm.setWeaponsInventory(weapons);
                    pm.setArmorInventory(armorList);
                    pm.setAccessoryInventory(accList);
                    pm.setQuestItemsInventory(questItems);

                    // Update session with map/position data
                    int mapId = root.getInt("mapId", 0);
                    String locationName = root.getString("locationName", "Kampus");
                    float px = root.getFloat("playerX", 400);
                    float py = root.getFloat("playerY", 300);
                    long playtime = root.getLong("totalPlaytimeSeconds", 0);

                    SessionManager.updateMapInfo(mapId, locationName);
                    SessionManager.updatePlayerPosition(px, py);
                    SessionManager.setLoadedPlaytime(playtime);

                    Gdx.app.log("NetworkManager", "Load successful: All data applied.");
                    if (callback != null) callback.onSuccess("Load successful");

                } catch (Exception e) {
                    Gdx.app.error("NetworkManager", "Error parsing load data", e);
                    if (callback != null) callback.onFailure("Parse error: " + e.getMessage());
                }
            }

            @Override
            public void failed(Throwable t) {
                Gdx.app.error("NetworkManager", "Load failed", t);
                if (callback != null) callback.onFailure("Connection error: " + t.getMessage());
            }

            @Override
            public void cancelled() {
                Gdx.app.log("NetworkManager", "Load cancelled");
                if (callback != null) callback.onFailure("Request cancelled");
            }
        });
    }

    // ========== DELETE SLOT ==========
    public static void deleteSlot(String username, int slotNumber, NetworkCallback callback) {
        HttpRequestBuilder requestBuilder = new HttpRequestBuilder();
        Net.HttpRequest request = requestBuilder.newRequest()
            .method("DELETE")
            .url(SERVER_URL + "/delete/" + encodeParam(username) + "/" + slotNumber)
            .build();

        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                String result = httpResponse.getResultAsString();
                int status = httpResponse.getStatus().getStatusCode();
                if (status == 200) {
                    Gdx.app.log("NetworkManager", "Delete successful: " + result);
                    if (callback != null) callback.onSuccess(result);
                } else {
                    if (callback != null) callback.onFailure(result);
                }
            }
            @Override
            public void failed(Throwable t) {
                Gdx.app.error("NetworkManager", "Delete failed", t);
                if (callback != null) callback.onFailure("Connection error: " + t.getMessage());
            }
            @Override
            public void cancelled() {
                if (callback != null) callback.onFailure("Request cancelled");
            }
        });
    }

    // ========== HELPER METHODS ==========

    private static String encodeParam(String param) {
        if (param == null) return "";
        // Simple URL encoding for common characters
        return param.replace(" ", "%20")
                    .replace("&", "%26")
                    .replace("=", "%3D")
                    .replace("+", "%2B");
    }

    private static String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }
}
