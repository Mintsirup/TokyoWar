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

public class MainMenu {
    
    private final TokyoWar plugin;
    
    public MainMenu(TokyoWar plugin) {
        this.plugin = plugin;
    }
    
    public void open(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, Component.text("메인 메뉴").color(NamedTextColor.GOLD));
        
        // 팀 메뉴 (10번 슬롯)
        ItemStack teamItem = createItem(Material.PLAYER_HEAD, "§6팀 메뉴", 
            Arrays.asList("§7팀 관리 메뉴를 엽니다"));
        inv.setItem(10, teamItem);
        
        // 코어 메뉴 (13번 슬롯)
        ItemStack coreItem = createItem(Material.BEACON, "§6코어 메뉴", 
            Arrays.asList("§7코어 텔레포트 메뉴를 엽니다"));
        inv.setItem(13, coreItem);
        
        // 정보 메뉴 (16번 슬롯)
        ItemStack infoItem = createItem(Material.BOOK, "§6정보 메뉴", 
            Arrays.asList("§7플러그인 정보를 확인합니다"));
        inv.setItem(16, infoItem);
        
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
