package com.tokyowar.core;

import com.google.gson.*;
import com.tokyowar.TokyoWar;

import java.io.*;

public class CoreGson {
    
    private final TokyoWar plugin;
    private final File file;
    private final Gson gson;
    
    public CoreGson(TokyoWar plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "core.json");
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }
    
    public JsonObject load() {
        if (!file.exists()) {
            return null;
        }
        
        try (FileReader reader = new FileReader(file)) {
            return gson.fromJson(reader, JsonObject.class);
        } catch (IOException e) {
            plugin.getLogger().warning("코어 데이터 로드 실패: " + e.getMessage());
            return null;
        }
    }
    
    public void save(JsonObject data) {
        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(data, writer);
        } catch (IOException e) {
            plugin.getLogger().severe("코어 데이터 저장 실패: " + e.getMessage());
        }
    }
}
