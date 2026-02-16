package com.tokyowar.menu;

import com.tokyowar.TokyoWar;
import com.tokyowar.core.CoreMain.CoreData;
import com.tokyowar.menu.menulist.*;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class GUIManager implements Listener {
    
    private final TokyoWar plugin;
    public final Map<UUID, String> playerMenuContext; // 플레이어가 현재 어떤 메뉴에 있는지
    private final Map<UUID, String> playerMenuData; // 메뉴 관련 임시 데이터 (예: 선택한 플레이어 이름)
    private final Map<UUID, Long> teleportCooldowns; // 텔레포트 쿨다운
    private final Map<UUID, BukkitRunnable> teleportTasks; // 텔레포트 대기 작업
    
    public GUIManager(TokyoWar plugin) {
        this.plugin = plugin;
        this.playerMenuContext = new HashMap<>();
        this.playerMenuData = new HashMap<>();
        this.teleportCooldowns = new HashMap<>();
        this.teleportTasks = new HashMap<>();
    }
    
    public void openMainMenu(Player player) {
        playerMenuContext.put(player.getUniqueId(), "MAIN");
        new MainMenu(plugin).open(player);
    }
    
    public void openTeamMenu(Player player) {
        playerMenuContext.put(player.getUniqueId(), "TEAM");
        new TeamMenu(plugin).open(player);
    }
    
    public void openTeamColorMenu(Player player) {
        playerMenuContext.put(player.getUniqueId(), "TEAM_COLOR");
        new TeamColorMenu(plugin).open(player);
    }
    
    public void openTeamInviteListMenu(Player player) {
        playerMenuContext.put(player.getUniqueId(), "TEAM_INVITE_LIST");
        new TeamInviteListMenu(plugin).open(player);
    }
    
    public void openTeamInviteConfirmMenu(Player player, String targetName) {
        playerMenuContext.put(player.getUniqueId(), "TEAM_INVITE_CONFIRM");
        playerMenuData.put(player.getUniqueId(), targetName);
        new TeamInviteConfirmMenu(plugin, targetName).open(player);
    }
    
    public void openTeamDeleteConfirmMenu(Player player) {
        playerMenuContext.put(player.getUniqueId(), "TEAM_DELETE_CONFIRM");
        new TeamDeleteConfirmMenu(plugin).open(player);
    }
    
    public void openCoreMenu(Player player) {
        playerMenuContext.put(player.getUniqueId(), "CORE");
        new CoreMenu(plugin).open(player);
    }
    
    public void openInfoMenu(Player player) {
        playerMenuContext.put(player.getUniqueId(), "INFO");
        new InfoMenu(plugin).open(player);
    }
    
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        
        UUID playerId = player.getUniqueId();
        if (!playerMenuContext.containsKey(playerId)) {
            return;
        }
        
        String menuType = playerMenuContext.get(playerId);
        
        // 국가 창고는 제외
        String title = event.getView().title().toString();
        if (title.contains("국가 창고")) {
            return;
        }
        
        event.setCancelled(true);
        
        if (event.getCurrentItem() == null || event.getCurrentItem().getType() == Material.AIR) {
            return;
        }
        
        int slot = event.getSlot();
        
        switch (menuType) {
            case "MAIN" -> handleMainMenu(player, slot);
            case "TEAM" -> handleTeamMenu(player, slot);
            case "TEAM_COLOR" -> handleTeamColorMenu(player, slot);
            case "TEAM_INVITE_LIST" -> handleTeamInviteListMenu(player, slot);
            case "TEAM_INVITE_CONFIRM" -> handleTeamInviteConfirmMenu(player, slot);
            case "TEAM_DELETE_CONFIRM" -> handleTeamDeleteConfirmMenu(player, slot);
            case "CORE" -> handleCoreMenu(player, slot);
            case "INFO" -> handleInfoMenu(player, slot);
            case "TEAM_LIST" -> handleTeamListMenu(player, slot, event.getCurrentItem());
        }
    }
    
    private void handleMainMenu(Player player, int slot) {
        switch (slot) {
            case 10 -> openTeamMenu(player);
            case 13 -> openCoreMenu(player);
            case 16 -> openInfoMenu(player);
        }
    }
    
    private void handleTeamMenu(Player player, int slot) {
        String teamName = plugin.getTeamMain().getPlayerTeam(player.getUniqueId());
        boolean isLeader = plugin.getTeamMain().isLeader(teamName, player.getUniqueId());
        
        if (isLeader) {
            switch (slot) {
                case 10 -> openTeamColorMenu(player);
                case 13 -> openTeamInviteListMenu(player);
                case 16 -> openTeamDeleteConfirmMenu(player);
            }
        } else {
            if (slot == 13) {
                player.closeInventory();
                player.performCommand("국가창고");
            }
        }
    }
    
    private void handleTeamColorMenu(Player player, int slot) {
        String teamName = plugin.getTeamMain().getPlayerTeam(player.getUniqueId());
        
        NamedTextColor color = switch (slot) {
            case 0 -> NamedTextColor.RED;
            case 1 -> NamedTextColor.GOLD;
            case 2 -> NamedTextColor.YELLOW;
            case 3 -> NamedTextColor.GREEN;
            case 4 -> NamedTextColor.DARK_GREEN;
            case 5 -> NamedTextColor.AQUA;
            case 6 -> NamedTextColor.BLUE;
            case 7 -> NamedTextColor.LIGHT_PURPLE;
            case 8 -> NamedTextColor.BLACK;
            case 13 -> NamedTextColor.WHITE;
            default -> null;
        };
        
        if (color != null) {
            plugin.getTeamMain().setTeamColor(teamName, color);
            player.sendMessage(Component.text("팀 색상이 변경되었습니다.").color(color));
            openTeamMenu(player);
        }
    }
    
    private void handleTeamInviteListMenu(Player player, int slot) {
        ItemStack item = player.getOpenInventory().getItem(slot);
        if (item != null && item.getType() == Material.PLAYER_HEAD) {
            ItemMeta meta = item.getItemMeta();
            if (meta instanceof SkullMeta skullMeta && skullMeta.hasOwner()) {
                String targetName = skullMeta.getOwningPlayer().getName();
                openTeamInviteConfirmMenu(player, targetName);
            }
        }
    }
    
    private void handleTeamInviteConfirmMenu(Player player, int slot) {
        String targetName = playerMenuData.get(player.getUniqueId());
        
        if (slot == 19) {
            // 수락 - 팀 초대
            Player target = Bukkit.getPlayer(targetName);
            if (target == null) {
                player.sendMessage(Component.text("플레이어를 찾을 수 없습니다.").color(NamedTextColor.RED));
                player.closeInventory();
                return;
            }
            
            String teamName = plugin.getTeamMain().getPlayerTeam(player.getUniqueId());
            
            if (!plugin.getTeamMain().canJoinTeam(target.getUniqueId())) {
                long remaining = plugin.getTeamMain().getRemainingCooldown(target.getUniqueId());
                long hours = remaining / (60 * 60 * 1000L);
                player.sendMessage(Component.text("해당 플레이어는 팀 초대 쿨타임이 남아있습니다. (" + hours + "시간)")
                    .color(NamedTextColor.RED));
                player.closeInventory();
                return;
            }
            
            boolean success = plugin.getTeamMain().addMember(teamName, target.getUniqueId());
            
            if (success) {
                target.sendMessage(Component.text(teamName + " 팀에 가입되었습니다!")
                    .color(plugin.getTeamMain().getTeamColor(teamName)));
                player.sendMessage(Component.text(targetName + "을(를) 팀에 초대했습니다.")
                    .color(NamedTextColor.GREEN));
            } else {
                player.sendMessage(Component.text("초대에 실패했습니다.").color(NamedTextColor.RED));
            }
            
            player.closeInventory();
        } else if (slot == 25) {
            // 취소
            openTeamInviteListMenu(player);
        }
    }
    
    private void handleTeamDeleteConfirmMenu(Player player, int slot) {
        if (slot == 19) {
            // 확인 - 팀 삭제
            String teamName = plugin.getTeamMain().getPlayerTeam(player.getUniqueId());
            boolean success = plugin.getTeamMain().deleteTeam(teamName, player);
            
            if (success) {
                player.sendMessage(Component.text("팀이 삭제되었습니다.").color(NamedTextColor.YELLOW));
            }
            
            player.closeInventory();
        } else if (slot == 25) {
            // 취소
            openTeamMenu(player);
        }
    }
    
    private void handleCoreMenu(Player player, int slot) {
        List<Integer> coreSlots = Arrays.asList(22, 21, 23, 20, 24, 31, 30, 32, 29, 33);
        List<Integer> baseSlots = Arrays.asList(48, 50);
        
        if (coreSlots.contains(slot)) {
            int coreIndex = coreSlots.indexOf(slot);
            List<CoreData> cores = plugin.getCoreMain().getAllCores();
            
            if (coreIndex < cores.size()) {
                CoreData core = cores.get(coreIndex);
                String playerTeam = plugin.getTeamMain().getPlayerTeam(player.getUniqueId());
                
                if (core.owner.equals(playerTeam)) {
                    startTeleport(player, getCoreLocation(core), "코어");
                } else {
                    player.sendMessage(Component.text("자신의 팀이 소유한 코어로만 텔레포트할 수 있습니다.")
                        .color(NamedTextColor.RED));
                }
            }
        } else if (baseSlots.contains(slot)) {
            int baseNumber = (slot == 48) ? 1 : 2;
            String playerTeam = plugin.getTeamMain().getPlayerTeam(player.getUniqueId());
            Location baseLoc = plugin.getTeamMain().getBase(playerTeam, baseNumber);
            
            if (baseLoc == null) {
                player.sendMessage(Component.text("기지" + baseNumber + "이(가) 설정되지 않았습니다.")
                    .color(NamedTextColor.RED));
            } else {
                startTeleport(player, baseLoc, "기지" + baseNumber);
            }
        }
    }
    
    private void handleInfoMenu(Player player, int slot) {
        // INFO 메뉴는 정보만 표시
    }
    
    private void handleTeamListMenu(Player player, int slot, ItemStack item) {
        if (item.getType() == Material.PLAYER_HEAD) {
            ItemMeta meta = item.getItemMeta();
            if (meta != null && meta.hasDisplayName()) {
                String teamName = net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText()
                    .serialize(meta.displayName());
                
                Player targetPlayer = Bukkit.getPlayer(teamName);
                if (targetPlayer != null) {
                    String playerTeam = plugin.getTeamMain().getPlayerTeam(player.getUniqueId());
                    if (!playerTeam.equals("방랑자")) {
                        player.sendMessage(Component.text("이미 팀에 소속되어 있습니다.").color(NamedTextColor.RED));
                        player.closeInventory();
                        return;
                    }
                    
                    UUID leaderId = plugin.getTeamMain().getTeamLeader(teamName);
                    if (leaderId != null) {
                        Player leader = Bukkit.getPlayer(leaderId);
                        if (leader != null) {
                            leader.sendMessage(Component.text(player.getName() + "이(가) 팀 가입을 요청했습니다.")
                                .color(NamedTextColor.YELLOW));
                            player.sendMessage(Component.text("팀 가입 요청을 보냈습니다.").color(NamedTextColor.GREEN));
                        }
                    }
                }
                
                player.closeInventory();
            }
        }
    }
    
    private Location getCoreLocation(CoreData core) {
        if (core.ghast != null && core.ghast.isValid()) {
            return core.ghast.getLocation();
        }
        return new Location(Bukkit.getWorld("world"), core.x, core.y + 2, core.z);
    }
    
    private void startTeleport(Player player, Location target, String destination) {
        UUID playerId = player.getUniqueId();
        
        // 쿨다운 체크
        if (teleportCooldowns.containsKey(playerId)) {
            long cooldownEnd = teleportCooldowns.get(playerId);
            if (System.currentTimeMillis() < cooldownEnd) {
                long remaining = (cooldownEnd - System.currentTimeMillis()) / 1000;
                player.sendMessage(Component.text("텔레포트 쿨타임이 남아있습니다: " + remaining + "초")
                    .color(NamedTextColor.RED));
                return;
            }
        }
        
        // 기존 텔레포트 취소
        if (teleportTasks.containsKey(playerId)) {
            teleportTasks.get(playerId).cancel();
            teleportTasks.remove(playerId);
        }
        
        player.closeInventory();
        player.sendMessage(Component.text(destination + "(으)로 텔레포트합니다. 10초간 움직이지 마세요!")
            .color(NamedTextColor.YELLOW));
        
        Location startLoc = player.getLocation().clone();
        
        BukkitRunnable task = new BukkitRunnable() {
            int countdown = 10;
            
            @Override
            public void run() {
                // 움직였는지 확인
                if (player.getLocation().distance(startLoc) > 0.5) {
                    player.sendMessage(Component.text("움직여서 텔레포트가 취소되었습니다.")
                        .color(NamedTextColor.RED));
                    teleportTasks.remove(playerId);
                    cancel();
                    return;
                }
                
                if (countdown <= 0) {
                    player.teleport(target);
                    player.sendMessage(Component.text(destination + "(으)로 텔레포트되었습니다!")
                        .color(NamedTextColor.GREEN));
                    
                    // 쿨다운 설정 (1000초)
                    teleportCooldowns.put(playerId, System.currentTimeMillis() + 1000000L);
                    teleportTasks.remove(playerId);
                    cancel();
                } else {
                    player.sendMessage(Component.text(countdown + "초...").color(NamedTextColor.YELLOW));
                    countdown--;
                }
            }
        };
        
        task.runTaskTimer(plugin, 0L, 20L);
        teleportTasks.put(playerId, task);
    }
    
    public void clearPlayerData(Player player) {
        UUID playerId = player.getUniqueId();
        playerMenuContext.remove(playerId);
        playerMenuData.remove(playerId);
        
        if (teleportTasks.containsKey(playerId)) {
            teleportTasks.get(playerId).cancel();
            teleportTasks.remove(playerId);
        }
    }
}
