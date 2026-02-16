package com.tokyowar.team;

import com.google.gson.*;
import com.tokyowar.TokyoWar;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;

import java.io.*;
import java.util.*;

public class TeamGson {
    
    private final TokyoWar plugin;
    private final File file;
    private final Gson gson;
    
    public TeamGson(TokyoWar plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "teams.json");
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }
    
    public JsonObject load() {
        if (!file.exists()) {
            return defaultData();
        }
        
        try (FileReader reader = new FileReader(file)) {
            return gson.fromJson(reader, JsonObject.class);
        } catch (IOException e) {
            plugin.getLogger().warning("팀 데이터 로드 실패: " + e.getMessage());
            return defaultData();
        }
    }
    
    public void save(JsonObject data) {
        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(data, writer);
        } catch (IOException e) {
            plugin.getLogger().severe("팀 데이터 저장 실패: " + e.getMessage());
        }
    }
    
    private JsonObject defaultData() {
        JsonObject data = new JsonObject();
        data.add("teams", new JsonObject());
        data.add("leaders", new JsonObject());
        data.add("colors", new JsonObject());
        data.add("base1", new JsonObject());
        data.add("base2", new JsonObject());
        data.add("leaveTimes", new JsonObject());
        return data;
    }
    
    public JsonObject serialize(Map<String, Set<UUID>> teams, Map<String, UUID> leaders, 
                                Map<String, TextColor> colors, Map<String, Location> base1,
                                Map<String, Location> base2, Map<UUID, Long> leaveTimes) {
        JsonObject data = new JsonObject();
        
        // 팀 멤버
        JsonObject teamsObj = new JsonObject();
        for (Map.Entry<String, Set<UUID>> entry : teams.entrySet()) {
            JsonArray members = new JsonArray();
            for (UUID uuid : entry.getValue()) {
                members.add(uuid.toString());
            }
            teamsObj.add(entry.getKey(), members);
        }
        data.add("teams", teamsObj);
        
        // 팀장
        JsonObject leadersObj = new JsonObject();
        for (Map.Entry<String, UUID> entry : leaders.entrySet()) {
            leadersObj.addProperty(entry.getKey(), entry.getValue().toString());
        }
        data.add("leaders", leadersObj);
        
        // 팀 색상
        JsonObject colorsObj = new JsonObject();
        for (Map.Entry<String, TextColor> entry : colors.entrySet()) {
            colorsObj.addProperty(entry.getKey(), colorToString(entry.getValue()));
        }
        data.add("colors", colorsObj);
        
        // 기지1
        JsonObject base1Obj = new JsonObject();
        for (Map.Entry<String, Location> entry : base1.entrySet()) {
            base1Obj.add(entry.getKey(), locationToJson(entry.getValue()));
        }
        data.add("base1", base1Obj);
        
        // 기지2
        JsonObject base2Obj = new JsonObject();
        for (Map.Entry<String, Location> entry : base2.entrySet()) {
            base2Obj.add(entry.getKey(), locationToJson(entry.getValue()));
        }
        data.add("base2", base2Obj);
        
        // 탈퇴 시간
        JsonObject leaveTimesObj = new JsonObject();
        for (Map.Entry<UUID, Long> entry : leaveTimes.entrySet()) {
            leaveTimesObj.addProperty(entry.getKey().toString(), entry.getValue());
        }
        data.add("leaveTimes", leaveTimesObj);
        
        return data;
    }
    
    public void deserialize(JsonObject data, Map<String, Set<UUID>> teams, Map<String, UUID> leaders,
                           Map<String, TextColor> colors, Map<String, Location> base1,
                           Map<String, Location> base2, Map<UUID, Long> leaveTimes) {
        // 팀 멤버
        if (data.has("teams")) {
            JsonObject teamsObj = data.getAsJsonObject("teams");
            for (Map.Entry<String, JsonElement> entry : teamsObj.entrySet()) {
                Set<UUID> members = new HashSet<>();
                JsonArray membersArray = entry.getValue().getAsJsonArray();
                for (JsonElement element : membersArray) {
                    try {
                        members.add(UUID.fromString(element.getAsString()));
                    } catch (IllegalArgumentException e) {
                        plugin.getLogger().warning("잘못된 UUID 형식: " + element.getAsString());
                    }
                }
                teams.put(entry.getKey(), members);
            }
        }
        
        // 팀장
        if (data.has("leaders")) {
            JsonObject leadersObj = data.getAsJsonObject("leaders");
            for (Map.Entry<String, JsonElement> entry : leadersObj.entrySet()) {
                try {
                    leaders.put(entry.getKey(), UUID.fromString(entry.getValue().getAsString()));
                } catch (IllegalArgumentException e) {
                    plugin.getLogger().warning("잘못된 UUID 형식: " + entry.getValue().getAsString());
                }
            }
        }
        
        // 팀 색상
        if (data.has("colors")) {
            JsonObject colorsObj = data.getAsJsonObject("colors");
            for (Map.Entry<String, JsonElement> entry : colorsObj.entrySet()) {
                colors.put(entry.getKey(), stringToColor(entry.getValue().getAsString()));
            }
        }
        
        // 기지1
        if (data.has("base1")) {
            JsonObject base1Obj = data.getAsJsonObject("base1");
            for (Map.Entry<String, JsonElement> entry : base1Obj.entrySet()) {
                Location loc = jsonToLocation(entry.getValue().getAsJsonObject());
                if (loc != null) {
                    base1.put(entry.getKey(), loc);
                }
            }
        }
        
        // 기지2
        if (data.has("base2")) {
            JsonObject base2Obj = data.getAsJsonObject("base2");
            for (Map.Entry<String, JsonElement> entry : base2Obj.entrySet()) {
                Location loc = jsonToLocation(entry.getValue().getAsJsonObject());
                if (loc != null) {
                    base2.put(entry.getKey(), loc);
                }
            }
        }
        
        // 탈퇴 시간
        if (data.has("leaveTimes")) {
            JsonObject leaveTimesObj = data.getAsJsonObject("leaveTimes");
            for (Map.Entry<String, JsonElement> entry : leaveTimesObj.entrySet()) {
                try {
                    UUID uuid = UUID.fromString(entry.getKey());
                    long time = entry.getValue().getAsLong();
                    leaveTimes.put(uuid, time);
                } catch (IllegalArgumentException e) {
                    plugin.getLogger().warning("잘못된 UUID 형식: " + entry.getKey());
                }
            }
        }
    }
    
    private String colorToString(TextColor color) {
        if (color == NamedTextColor.RED) return "RED";
        if (color == NamedTextColor.GOLD) return "GOLD";
        if (color == NamedTextColor.YELLOW) return "YELLOW";
        if (color == NamedTextColor.GREEN) return "GREEN";
        if (color == NamedTextColor.DARK_GREEN) return "DARK_GREEN";
        if (color == NamedTextColor.AQUA) return "AQUA";
        if (color == NamedTextColor.BLUE) return "BLUE";
        if (color == NamedTextColor.LIGHT_PURPLE) return "LIGHT_PURPLE";
        if (color == NamedTextColor.BLACK) return "BLACK";
        if (color == NamedTextColor.WHITE) return "WHITE";
        if (color == NamedTextColor.GRAY) return "GRAY";
        return "WHITE";
    }
    
    private TextColor stringToColor(String colorName) {
        return switch (colorName) {
            case "RED" -> NamedTextColor.RED;
            case "GOLD" -> NamedTextColor.GOLD;
            case "YELLOW" -> NamedTextColor.YELLOW;
            case "GREEN" -> NamedTextColor.GREEN;
            case "DARK_GREEN" -> NamedTextColor.DARK_GREEN;
            case "AQUA" -> NamedTextColor.AQUA;
            case "BLUE" -> NamedTextColor.BLUE;
            case "LIGHT_PURPLE" -> NamedTextColor.LIGHT_PURPLE;
            case "BLACK" -> NamedTextColor.BLACK;
            case "GRAY" -> NamedTextColor.GRAY;
            default -> NamedTextColor.WHITE;
        };
    }
    
    private JsonObject locationToJson(Location loc) {
        JsonObject obj = new JsonObject();
        obj.addProperty("world", loc.getWorld().getName());
        obj.addProperty("x", loc.getX());
        obj.addProperty("y", loc.getY());
        obj.addProperty("z", loc.getZ());
        obj.addProperty("yaw", loc.getYaw());
        obj.addProperty("pitch", loc.getPitch());
        return obj;
    }
    
    private Location jsonToLocation(JsonObject obj) {
        try {
            String worldName = obj.get("world").getAsString();
            double x = obj.get("x").getAsDouble();
            double y = obj.get("y").getAsDouble();
            double z = obj.get("z").getAsDouble();
            float yaw = obj.get("yaw").getAsFloat();
            float pitch = obj.get("pitch").getAsFloat();
            
            return new Location(Bukkit.getWorld(worldName), x, y, z, yaw, pitch);
        } catch (Exception e) {
            plugin.getLogger().warning("위치 데이터 변환 실패: " + e.getMessage());
            return null;
        }
    }
}
