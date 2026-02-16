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
import org.bukkit.inventory.meta.SkullMeta;

import java.util.Arrays;
import java.util.Set;
import java.util.UUID;

public class TeamListMenu {
    
    private final TokyoWar plugin;
    
    public TeamListMenu(TokyoWar plugin) {
        this.plugin = plugin;
    }
    
    public void open(Player player) {
        Inventory inv = Bukkit.createInventory(null, 54, Component.text("팀 목록").color(NamedTextColor.GOLD));
        
        plugin.getGuiManager().playerMenuContext.put(player.getUniqueId(), "TEAM_LIST");
        
        Set<String> teams = plugin.getTeamMain().getAllTeamNames();
        int slot = 0;
        
        for (String teamName : teams) {
            if (teamName.equals("방랑자")) continue;
            if (slot >= 54) break;
            
            UUID leaderId = plugin.getTeamMain().getTeamLeader(teamName);
            if (leaderId == null) continue;
            
            Player leader = Bukkit.getPlayer(leaderId);
            if (leader == null) continue;
            
            ItemStack head = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta meta = (SkullMeta) head.getItemMeta();
            if (meta != null) {
                meta.setOwningPlayer(leader);
                meta.displayName(Component.text(teamName).color(plugin.getTeamMain().getTeamColor(teamName)));
                
                int memberCount = plugin.getTeamMain().getTeamMembers(teamName).size();
                meta.lore(Arrays.asList(
                    Component.text("§7팀장: " + leader.getName()),
                    Component.text("§7팀원 수: " + memberCount),
                    Component.text("§e클릭하여 가입 요청")
                ));
                head.setItemMeta(meta);
            }
            
            inv.setItem(slot++, head);
        }
        
        player.openInventory(inv);
    }
}
