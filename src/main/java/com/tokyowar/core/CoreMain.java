package com.tokyowar.core;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.tokyowar.TokyoWar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Ghast;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

public class CoreMain {

    private final TokyoWar plugin;
    private final CoreGson coreGson;
    private final List<CoreData> cores;
    private boolean captureTime = false;

    public CoreMain(TokyoWar plugin) {
        this.plugin = plugin;
        this.coreGson = new CoreGson(plugin);
        this.cores = new ArrayList<>();
    }

    public void loadCores() {
        cores.clear();

        JsonObject data = coreGson.load();
        if (data != null && data.has("cores")) {
            JsonArray coresArray = data.getAsJsonArray("cores");
            for (JsonElement element : coresArray) {
                JsonObject coreObj = element.getAsJsonObject();
                CoreData core = new CoreData();
                core.owner = coreObj.get("owner").getAsString();
                core.hp = coreObj.get("hp").getAsDouble();
                core.x = coreObj.get("x").getAsInt();
                core.y = coreObj.get("y").getAsInt();
                core.z = coreObj.get("z").getAsInt();
                if (coreObj.has("id")) {
                    core.id = coreObj.get("id").getAsInt();
                }
                if (coreObj.has("name")) {
                    core.name = coreObj.get("name").getAsString();
                }
                cores.add(core);
            }
        }
        plugin.getLogger().info("로드된 코어 수: " + cores.size());
    }

    public void saveCores() {
        // 중복 제거: 같은 좌표의 코어는 하나만 유지
        Map<String, CoreData> uniqueCores = new LinkedHashMap<>();
        for (CoreData core : cores) {
            String key = core.x + "," + core.y + "," + core.z;
            if (!uniqueCores.containsKey(key)) {
                uniqueCores.put(key, core);
            }
        }

        // cores 리스트를 중복 제거된 것으로 교체
        cores.clear();
        cores.addAll(uniqueCores.values());

        // ID 재정렬
        for (int i = 0; i < cores.size(); i++) {
            cores.get(i).id = i;
        }

        JsonObject data = new JsonObject();
        JsonArray coresArray = new JsonArray();

        for (CoreData core : cores) {
            JsonObject coreObj = new JsonObject();
            coreObj.addProperty("owner", core.owner);
            coreObj.addProperty("hp", core.hp);
            coreObj.addProperty("x", core.x);
            coreObj.addProperty("y", core.y);
            coreObj.addProperty("z", core.z);
            coreObj.addProperty("id", core.id);
            if (core.name != null && !core.name.isEmpty()) {
                coreObj.addProperty("name", core.name);
            }
            coresArray.add(coreObj);
        }

        data.add("cores", coresArray);
        coreGson.save(data);

        plugin.getLogger().info("저장된 코어 수: " + cores.size());
    }

    public boolean buildCorePlate(Location location) {
        World world = location.getWorld();
        if (world == null) return false;

        int centerX = location.getBlockX();
        int centerY = location.getBlockY();
        int centerZ = location.getBlockZ();

        // 5x5 화이트 콘크리트 설치
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                Location platePos = new Location(world, centerX + x, centerY, centerZ + z);
                platePos.getBlock().setType(Material.WHITE_CONCRETE);
            }
        }

        // 위쪽 블록 제거 (높이 10칸)
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                for (int y = 1; y <= 10; y++) {
                    Location clearPos = new Location(world, centerX + x, centerY + y, centerZ + z);
                    clearPos.getBlock().setType(Material.AIR);
                }
            }
        }

        return true;
    }

    public Ghast spawnCoreGhast(Location location) {
        World world = location.getWorld();
        if (world == null) return null;

        Location spawnLoc = new Location(world,
                location.getX() + 0.5,
                location.getY() + 2,
                location.getZ() + 0.5);

        Ghast ghast = (Ghast) world.spawnEntity(spawnLoc, EntityType.GHAST);
        ghast.setAI(false);
        ghast.setSilent(true);
        ghast.setInvulnerable(false);
        ghast.setMaxHealth(1024.0);
        ghast.setHealth(1024.0);
        ghast.setGravity(false);
        ghast.setPersistent(true);
        ghast.setRemoveWhenFarAway(false);
        ghast.customName(Component.text("코어").color(NamedTextColor.RED));
        ghast.setCustomNameVisible(true);

        plugin.getLogger().info("가스트 생성: " + spawnLoc);
        return ghast;
    }

    public void removeAllCoreGhasts() {
        int removed = 0;

        // cores 리스트의 가스트 제거
        for (CoreData core : cores) {
            if (core.ghast != null && core.ghast.isValid()) {
                core.ghast.remove();
                removed++;
            }
            core.ghast = null;
        }

        // 모든 월드의 코어 가스트 제거
        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntities()) {
                if (entity instanceof Ghast ghast) {
                    Component name = ghast.customName();
                    if (name != null) {
                        String plainName = net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText().serialize(name);
                        if (plainName.equals("코어")) {
                            ghast.remove();
                            removed++;
                        }
                    }
                }
            }
        }

        plugin.getLogger().info("제거된 가스트 수: " + removed);
    }

    public boolean reloadCoreFromConfig(boolean restoreHealth) {
        plugin.getLogger().info("=== 코어 재생성 시작 ===");

        // 모든 가스트 제거
        removeAllCoreGhasts();

        // 코어 재생성
        boolean allSuccess = true;
        for (int i = 0; i < cores.size(); i++) {
            CoreData core = cores.get(i);
            plugin.getLogger().info("코어 " + i + " 생성 중: " + core.name);

            Location loc = new Location(Bukkit.getWorld("world"), core.x, core.y, core.z);

            if (!buildCorePlate(loc)) {
                plugin.getLogger().warning("코어 " + i + " 플레이트 생성 실패");
                allSuccess = false;
                continue;
            }

            Ghast ghast = spawnCoreGhast(loc);
            if (ghast == null) {
                plugin.getLogger().warning("코어 " + i + " 가스트 생성 실패");
                allSuccess = false;
                continue;
            }

            core.hp = 5000.0;
            core.ghast = ghast;
            plugin.getLogger().info("코어 " + i + " 생성 완료");
        }

        saveCores();
        plugin.getLogger().info("=== 코어 재생성 완료 ===");
        return allSuccess;
    }

    public void startTimeChecker() {
        new BukkitRunnable() {
            @Override
            public void run() {
                checkCaptureTime();
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    private void checkCaptureTime() {
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Seoul"));
        DayOfWeek day = now.getDayOfWeek();
        int hour = now.getHour();
        int minute = now.getMinute();

        boolean isValidDay = day == DayOfWeek.MONDAY || day == DayOfWeek.WEDNESDAY ||
                day == DayOfWeek.FRIDAY || day == DayOfWeek.SUNDAY;
        boolean isValidTime = (hour == 19 && minute >= 0) || (hour < 20);

        boolean newCaptureTime = isValidDay && isValidTime;

        if (captureTime && !newCaptureTime) {
            resetAllCoreHealth();
            checkVictory();
        }

        captureTime = newCaptureTime;
    }

    public boolean isCaptureTime() {
        return captureTime;
    }

    private void resetAllCoreHealth() {
        for (CoreData core : cores) {
            core.hp = 5000.0;
        }
        saveCores();
    }

    public void checkVictory() {
        Map<String, Integer> teamCoreCount = new HashMap<>();

        for (CoreData core : cores) {
            if (!core.owner.equals("없음") && !core.owner.equals("NULL")) {
                teamCoreCount.put(core.owner, teamCoreCount.getOrDefault(core.owner, 0) + 1);
            }
        }

        for (Map.Entry<String, Integer> entry : teamCoreCount.entrySet()) {
            if (entry.getValue() >= cores.size()) {
                announceVictory(entry.getKey());
                break;
            }
        }
    }

    private void announceVictory(String teamName) {
        Component title = Component.text(teamName + " 팀이 승리했습니다!")
                .color(plugin.getTeamMain().getTeamColor(teamName));
        Component subtitle = Component.text("모든 코어를 점령했습니다!").color(NamedTextColor.GOLD);

        Title victoryTitle = Title.title(title, subtitle);

        for (Player player : Bukkit.getOnlinePlayers()) {
            player.showTitle(victoryTitle);
            launchFirework(player.getLocation());
        }
    }

    private void launchFirework(Location location) {
        Firework firework = (Firework) location.getWorld().spawnEntity(location, EntityType.FIREWORK_ROCKET);
        FireworkMeta meta = firework.getFireworkMeta();

        FireworkEffect effect = FireworkEffect.builder()
                .with(FireworkEffect.Type.BALL_LARGE)
                .withColor(Color.RED, Color.YELLOW, Color.GREEN, Color.BLUE)
                .withFade(Color.WHITE)
                .flicker(true)
                .trail(true)
                .build();

        meta.addEffect(effect);
        meta.setPower(1);
        firework.setFireworkMeta(meta);
    }

    public CoreData getCoreByGhast(Ghast ghast) {
        for (CoreData core : cores) {
            if (core.ghast != null && core.ghast.equals(ghast)) {
                return core;
            }
        }
        return null;
    }

    public List<CoreData> getAllCores() {
        return new ArrayList<>(cores);
    }

    public void registerCore(int x, int y, int z, String name) {
        CoreData core = new CoreData();
        core.owner = "NULL";
        core.hp = 5000.0;
        core.x = x;
        core.y = y;
        core.z = z;
        core.name = name;
        core.id = cores.size();

        cores.add(core);

        Location loc = new Location(Bukkit.getWorld("world"), x, y, z);
        buildCorePlate(loc);
        core.ghast = spawnCoreGhast(loc);

        saveCores();
    }

    public void updateCoreOwner(CoreData core, String newOwner) {
        core.owner = newOwner;
        core.hp = 5000.0;
        saveCores();
    }

    public void updateCoreHealth(CoreData core, double health) {
        core.hp = health;
        saveCores();
    }

    public static class CoreData {
        public String owner = "NULL";
        public double hp = 5000.0;
        public int x;
        public int y;
        public int z;
        public int id = -1;
        public String name = "";
        public Ghast ghast;
    }
}