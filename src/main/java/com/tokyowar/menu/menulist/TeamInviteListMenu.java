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

public class TeamInviteListMenu {
    
    private final TokyoWar plugin;
    
    public TeamInviteListMenu(TokyoWar plugin) {
        this.plugin = plugin;
    }
    
    public void open(Player player) {
        Inventory inv = Bukkit.createInventory(null, 54, Component.text("플레이어 초대").color(NamedTextColor.GOLD));
        
        int slot = 0;
        for (Player target : Bukkit.getOnlinePlayers()) {
            if (target.equals(player)) continue;
            
            String targetTeam = plugin.getTeamMain().getPlayerTeam(target.getUniqueId());
            if (!targetTeam.equals("방랑자")) continue;
            
            if (slot >= 54) break;
            
            ItemStack head = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta meta = (SkullMeta) head.getItemMeta();
            if (meta != null) {
                meta.setOwningPlayer(target);
                meta.displayName(Component.text(target.getName()).color(NamedTextColor.YELLOW));
                meta.lore(Arrays.asList(Component.text("§7클릭하여 초대")));
                head.setItemMeta(meta);
            }
            
            inv.setItem(slot++, head);
        }
        
        player.openInventory(inv);
    }
}
