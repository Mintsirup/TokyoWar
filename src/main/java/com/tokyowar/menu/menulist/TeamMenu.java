package com.tokyowar.menu.menulist;

import com.tokyowar.TokyoWar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;

public class TeamMenu {
    
    private final TokyoWar plugin;
    
    public TeamMenu(TokyoWar plugin) {
        this.plugin = plugin;
    }
    
    public void open(Player player) {
        String teamName = plugin.getTeamMain().getPlayerTeam(player.getUniqueId());
        boolean isLeader = plugin.getTeamMain().isLeader(teamName, player.getUniqueId());
        
        Inventory inv = Bukkit.createInventory(null, 27, Component.text("팀 메뉴").color(NamedTextColor.GOLD));
        
        if (isLeader) {
            // 팀장 메뉴
            ItemStack colorItem = createItem(Material.WHITE_DYE, "§6팀 색 설정",
                Arrays.asList("§7팀의 색상을 변경합니다"));
            inv.setItem(10, colorItem);
            
            ItemStack inviteItem = createItem(Material.PAPER, "§6팀원 초대", 
                Arrays.asList("§7플레이어를 팀에 초대합니다"));
            inv.setItem(13, inviteItem);
            
            ItemStack deleteItem = createItem(Material.BARRIER, "§c팀 삭제", 
                Arrays.asList("§7팀을 삭제합니다"));
            inv.setItem(16, deleteItem);
        } else {
            // 팀원 메뉴
            ItemStack chestItem = createItem(Material.CHEST, "§6국가 창고", 
                Arrays.asList("§7국가 창고를 엽니다"));
            inv.setItem(13, chestItem);
        }
        
        player.openInventory(inv);
    }
    
    private ItemStack createItem(Material material, String name, java.util.List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text(name));
            if (lore != null) {
                meta.lore(lore.stream().map(Component::text).toList());
            }
            item.setItemMeta(meta);
        }
        return item;
    }
}
