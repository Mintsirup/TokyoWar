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

public class TeamDeleteConfirmMenu {
    
    private final TokyoWar plugin;
    
    public TeamDeleteConfirmMenu(TokyoWar plugin) {
        this.plugin = plugin;
    }
    
    public void open(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, Component.text("팀 삭제 확인").color(NamedTextColor.RED));
        
        // 철 칼 (4번 슬롯)
        ItemStack sword = createItem(Material.IRON_SWORD, "§c경고", 
            Arrays.asList("§7팀을 삭제하면 모든 팀원이", "§7방랑자가 됩니다!"));
        inv.setItem(4, sword);
        
        // 확인 (19번 슬롯)
        ItemStack confirm = createItem(Material.REDSTONE_BLOCK, "§c확인", 
            Arrays.asList("§7팀을 삭제합니다"));
        inv.setItem(19, confirm);
        
        // 취소 (25번 슬롯)
        ItemStack cancel = createItem(Material.EMERALD_BLOCK, "§a취소", 
            Arrays.asList("§7팀 메뉴로 돌아갑니다"));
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
