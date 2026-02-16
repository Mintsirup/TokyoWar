package com.tokyowar.team;

import com.google.gson.*;
import com.tokyowar.TokyoWar;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.io.*;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

public class TeamChest {
    
    private final TokyoWar plugin;
    private final File file;
    private final Gson gson;
    private final Map<String, String> teamChests; // 팀명 -> Base64 인코딩된 인벤토리 데이터
    
    public TeamChest(TokyoWar plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "teamchest.json");
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.teamChests = new HashMap<>();
        load();
    }
    
    public void open(Player player, String teamName) {
        if (teamName.equals("방랑자")) {
            return;
        }
        
        Inventory inv = Bukkit.createInventory(null, 54, "§6국가 창고 - " + teamName);
        
        // 저장된 데이터가 있으면 복원
        if (teamChests.containsKey(teamName)) {
            ItemStack[] contents = deserialize(teamChests.get(teamName));
            if (contents != null) {
                inv.setContents(contents);
            }
        }
        
        player.openInventory(inv);
    }
    
    public void save(String teamName, Inventory inventory) {
        if (teamName.equals("방랑자")) {
            return;
        }
        
        String serialized = serialize(inventory.getContents());
        teamChests.put(teamName, serialized);
        saveToFile();
    }
    
    private String serialize(ItemStack[] items) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            org.bukkit.util.io.BukkitObjectOutputStream dataOutput = new org.bukkit.util.io.BukkitObjectOutputStream(outputStream);
            
            dataOutput.writeInt(items.length);
            for (ItemStack item : items) {
                dataOutput.writeObject(item);
            }
            
            dataOutput.close();
            return Base64.getEncoder().encodeToString(outputStream.toByteArray());
        } catch (Exception e) {
            plugin.getLogger().severe("인벤토리 직렬화 실패: " + e.getMessage());
            return "";
        }
    }
    
    private ItemStack[] deserialize(String data) {
        try {
            ByteArrayInputStream inputStream = new ByteArrayInputStream(Base64.getDecoder().decode(data));
            org.bukkit.util.io.BukkitObjectInputStream dataInput = new org.bukkit.util.io.BukkitObjectInputStream(inputStream);
            
            int size = dataInput.readInt();
            ItemStack[] items = new ItemStack[size];
            
            for (int i = 0; i < size; i++) {
                items[i] = (ItemStack) dataInput.readObject();
            }
            
            dataInput.close();
            return items;
        } catch (Exception e) {
            plugin.getLogger().severe("인벤토리 역직렬화 실패: " + e.getMessage());
            return null;
        }
    }
    
    private void load() {
        if (!file.exists()) {
            return;
        }
        
        try (FileReader reader = new FileReader(file)) {
            JsonObject data = gson.fromJson(reader, JsonObject.class);
            if (data != null && data.has("chests")) {
                JsonObject chests = data.getAsJsonObject("chests");
                for (Map.Entry<String, JsonElement> entry : chests.entrySet()) {
                    teamChests.put(entry.getKey(), entry.getValue().getAsString());
                }
            }
        } catch (IOException e) {
            plugin.getLogger().warning("국가 창고 데이터 로드 실패: " + e.getMessage());
        }
    }
    
    private void saveToFile() {
        JsonObject data = new JsonObject();
        JsonObject chests = new JsonObject();
        
        for (Map.Entry<String, String> entry : teamChests.entrySet()) {
            chests.addProperty(entry.getKey(), entry.getValue());
        }
        
        data.add("chests", chests);
        
        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(data, writer);
        } catch (IOException e) {
            plugin.getLogger().severe("국가 창고 데이터 저장 실패: " + e.getMessage());
        }
    }
}
