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

public class TeamInviteConfirmMenu {
    
    private final TokyoWar plugin;
    private final String targetName;
    
    public TeamInviteConfirmMenu(TokyoWar plugin, String targetName) {
        this.plugin = plugin;
        this.targetName = targetName;
    }
    
    public void open(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, Component.text("초대 확인").color(NamedTextColor.GOLD));
        
        // 플레이어 헤드 (4번 슬롯)
        Player target = Bukkit.getPlayer(targetName);
        if (target != null) {
            ItemStack head = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta meta = (SkullMeta) head.getItemMeta();
            if (meta != null) {
                meta.setOwningPlayer(target);
                meta.displayName(Component.text(targetName).color(NamedTextColor.YELLOW));
                head.setItemMeta(meta);
            }
            inv.setItem(4, head);
        }
        
        // 수락 (19번 슬롯)
        ItemStack accept = createItem(Material.LIME_WOOL, "§a수락", 
            Arrays.asList("§7" + targetName + "을(를) 팀에 초대합니다"));
        inv.setItem(19, accept);
        
        // 취소 (25번 슬롯)
        ItemStack cancel = createItem(Material.RED_WOOL, "§c취소", 
            Arrays.asList("§7초대를 취소합니다"));
        inv.setItem(25, cancel);
        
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
