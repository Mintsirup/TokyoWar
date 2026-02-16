package com.tokyowar.listeners;

import com.tokyowar.TokyoWar;
import com.tokyowar.command.TeamChestCommand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

public class MenuClickListener implements Listener {

    private final TokyoWar plugin;

    public MenuClickListener(TokyoWar plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onMenuClick(InventoryClickEvent event) {
        String title = event.getView().title().toString();

        // 국가 창고는 아이템 이동 허용하되 변경시마다 저장
        if (title.contains("국가 창고") && event.getWhoClicked() instanceof Player player) {
            // 클릭 이벤트 후 저장 (다음 틱에 실행)
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                String teamName = plugin.getTeamMain().getPlayerTeam(player.getUniqueId());
                if (!teamName.equals("방랑자")) {
                    TeamChestCommand cmd = (TeamChestCommand) plugin.getCommand("국가창고").getExecutor();
                    cmd.getTeamChest().save(teamName, event.getInventory());
                }
            }, 1L);
            return;
        }

        // 나머지 GUI는 GUIManager에서 처리
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        String title = event.getView().title().toString();

        // 국가 창고 드래그시에도 저장
        if (title.contains("국가 창고") && event.getWhoClicked() instanceof Player player) {
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                String teamName = plugin.getTeamMain().getPlayerTeam(player.getUniqueId());
                if (!teamName.equals("방랑자")) {
                    TeamChestCommand cmd = (TeamChestCommand) plugin.getCommand("국가창고").getExecutor();
                    cmd.getTeamChest().save(teamName, event.getInventory());
                }
            }, 1L);
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        String title = event.getView().title().toString();

        // 국가 창고 닫을 때도 저장
        if (title.contains("국가 창고") && event.getPlayer() instanceof Player player) {
            String teamName = plugin.getTeamMain().getPlayerTeam(player.getUniqueId());
            if (!teamName.equals("방랑자")) {
                TeamChestCommand cmd = (TeamChestCommand) plugin.getCommand("국가창고").getExecutor();
                cmd.getTeamChest().save(teamName, event.getInventory());
            }
        }
    }
}