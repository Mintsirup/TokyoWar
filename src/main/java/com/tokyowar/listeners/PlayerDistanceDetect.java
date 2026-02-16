package com.tokyowar.listeners;

import com.tokyowar.TokyoWar;
import com.tokyowar.core.CoreMain.CoreData;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.time.Duration;
import java.util.*;

public class PlayerDistanceDetect implements Listener {

    private final TokyoWar plugin;
    private final Map<UUID, Map<Integer, BossBar>> playerBossBars; // 플레이어 UUID -> (코어 ID -> BossBar)
    private final Map<UUID, Integer> playerNearCore; // 플레이어 UUID -> 가까운 코어 ID
    private final Map<UUID, Set<Integer>> warnedCores; // 경고한 코어 기록

    public PlayerDistanceDetect(TokyoWar plugin) {
        this.plugin = plugin;
        this.playerBossBars = new HashMap<>();
        this.playerNearCore = new HashMap<>();
        this.warnedCores = new HashMap<>();
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        Location playerLoc = player.getLocation();

        boolean nearAnyCore = false;

        for (CoreData core : plugin.getCoreMain().getAllCores()) {
            Location coreLoc = getCoreLocation(core);
            if (coreLoc == null) continue;

            double distance = playerLoc.distance(coreLoc);

            if (distance <= 250) {
                nearAnyCore = true;

                // 보스바 표시
                showBossBar(player, core);

                // 적군 코어인지 확인
                String playerTeam = plugin.getTeamMain().getPlayerTeam(player.getUniqueId());
                if (!core.owner.equals(playerTeam) && !core.owner.equals("NULL") && !core.owner.equals("없음")) {
                    // 최초 진입시에만 경고
                    if (!hasWarnedForCore(player.getUniqueId(), core.id)) {
                        handleIntruder(player, core, playerTeam);
                        markCoreWarned(player.getUniqueId(), core.id);
                    }
                }

                playerNearCore.put(player.getUniqueId(), core.id);
            } else {
                // 범위를 벗어나면 보스바 제거 및 경고 기록 삭제
                removeBossBar(player, core.id);
                clearCoreWarning(player.getUniqueId(), core.id);
            }
        }

        // 모든 코어 범위를 벗어났으면 기록 제거
        if (!nearAnyCore) {
            playerNearCore.remove(player.getUniqueId());
            warnedCores.remove(player.getUniqueId());
        }
    }

    private boolean hasWarnedForCore(UUID playerId, int coreId) {
        if (!warnedCores.containsKey(playerId)) {
            return false;
        }
        return warnedCores.get(playerId).contains(coreId);
    }

    private void markCoreWarned(UUID playerId, int coreId) {
        warnedCores.computeIfAbsent(playerId, k -> new HashSet<>()).add(coreId);
    }

    private void clearCoreWarning(UUID playerId, int coreId) {
        if (warnedCores.containsKey(playerId)) {
            warnedCores.get(playerId).remove(coreId);
        }
    }

    private Location getCoreLocation(CoreData core) {
        if (core.ghast != null && core.ghast.isValid()) {
            return core.ghast.getLocation();
        }
        return new Location(Bukkit.getWorld("world"), core.x, core.y + 2, core.z);
    }

    private void showBossBar(Player player, CoreData core) {
        UUID playerId = player.getUniqueId();

        if (!playerBossBars.containsKey(playerId)) {
            playerBossBars.put(playerId, new HashMap<>());
        }

        Map<Integer, BossBar> coreBars = playerBossBars.get(playerId);

        String coreName = core.name != null && !core.name.isEmpty() ? core.name : "코어 " + core.id;
        Component title = Component.text(coreName + ": ")
                .color(NamedTextColor.YELLOW)
                .append(Component.text(String.format("%.0f", core.hp) + "/5000")
                        .color(NamedTextColor.WHITE));

        float progress = (float) Math.max(0.0, Math.min(1.0, core.hp / 5000.0));

        if (!coreBars.containsKey(core.id)) {
            BossBar bossBar = BossBar.bossBar(
                    title,
                    progress,
                    BossBar.Color.RED,
                    BossBar.Overlay.PROGRESS
            );

            player.showBossBar(bossBar);
            coreBars.put(core.id, bossBar);
        } else {
            // 기존 보스바 업데이트 (실시간 반영)
            BossBar bossBar = coreBars.get(core.id);
            bossBar.name(title);
            bossBar.progress(progress);
        }
    }

    private void removeBossBar(Player player, int coreId) {
        UUID playerId = player.getUniqueId();

        if (!playerBossBars.containsKey(playerId)) {
            return;
        }

        Map<Integer, BossBar> coreBars = playerBossBars.get(playerId);
        BossBar bossBar = coreBars.remove(coreId);

        if (bossBar != null) {
            player.hideBossBar(bossBar);
        }

        if (coreBars.isEmpty()) {
            playerBossBars.remove(playerId);
        }
    }

    private void handleIntruder(Player intruder, CoreData core, String intruderTeam) {
        // 침입자에게 타이틀 표시
        Component title = Component.text("경고!").color(NamedTextColor.RED);
        Component subtitle = Component.text("적 코어 지역입니다").color(NamedTextColor.YELLOW);

        intruder.showTitle(Title.title(
                title,
                subtitle,
                Title.Times.times(Duration.ZERO, Duration.ofSeconds(1), Duration.ZERO)
        ));

        // 발광 효과 부여
        intruder.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 20, 0, false, false));

        // 소유 팀원들에게 경고
        if (!core.owner.equals("NULL") && !core.owner.equals("없음")) {
            Component warning = Component.text("[침입 경고] ")
                    .color(NamedTextColor.RED)
                    .append(Component.text(intruder.getName()).color(NamedTextColor.YELLOW))
                    .append(Component.text("이(가) 코어에 접근하고 있습니다!").color(NamedTextColor.RED));

            for (UUID memberId : plugin.getTeamMain().getTeamMembers(core.owner)) {
                Player member = Bukkit.getPlayer(memberId);
                if (member != null) {
                    member.sendMessage(warning);
                }
            }
        }
    }
}