package com.tokyowar.menu.menulist;

import com.tokyowar.TokyoWar;
import com.tokyowar.core.CoreMain.CoreData;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CoreMenu {
    
    private final TokyoWar plugin;
    
    public CoreMenu(TokyoWar plugin) {
        this.plugin = plugin;
    }
    
    public void open(Player player) {
        Inventory inv = Bukkit.createInventory(null, 54, Component.text("코어 메뉴").color(NamedTextColor.GOLD));
        
        // 테두리 (회색 유리판)
        ItemStack pane = createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 54; i++) {
            if (i < 9 || i >= 45 || i % 9 == 0 || i % 9 == 8) {
                inv.setItem(i, pane);
            }
        }
        
        String playerTeam = plugin.getTeamMain().getPlayerTeam(player.getUniqueId());
        List<CoreData> cores = plugin.getCoreMain().getAllCores();
        List<Integer> coreSlots = Arrays.asList(22, 21, 23, 20, 24, 31, 30, 32, 29, 33);
        
        for (int i = 0; i < Math.min(cores.size(), coreSlots.size()); i++) {
            CoreData core = cores.get(i);
            int slot = coreSlots.get(i);
            
            boolean owned = core.owner.equals(playerTeam);
            Material material = owned ? Material.BEACON : Material.BARRIER;
            
            String coreName = core.name != null && !core.name.isEmpty() ? core.name : "코어 " + core.id;
            String status = owned ? "§a소유 중" : "§c미소유";
            
            List<String> lore = new ArrayList<>();
            lore.add("§7소유자: " + core.owner);
            lore.add("§7체력: " + String.format("%.0f", core.hp) + "/5000");
            lore.add(status);
            if (owned) {
                lore.add("§e클릭하여 텔레포트");
            }
            
            ItemStack coreItem = createItem(material, "§6" + coreName, lore);
            inv.setItem(slot, coreItem);
        }
        
        // 기지 텔레포트 (48, 50번 슬롯)
        Location base1 = plugin.getTeamMain().getBase(playerTeam, 1);
        Location base2 = plugin.getTeamMain().getBase(playerTeam, 2);
        
        ItemStack base1Item = createItem(Material.BRICKS, "§6기지 1", 
            base1 != null ? Arrays.asList("§e클릭하여 텔레포트") : Arrays.asList("§c미설정"));
        ItemStack base2Item = createItem(Material.BRICKS, "§6기지 2", 
            base2 != null ? Arrays.asList("§e클릭하여 텔레포트") : Arrays.asList("§c미설정"));
        
        inv.setItem(48, base1Item);
        inv.setItem(50, base2Item);
        
        player.openInventory(inv);
    }
    
    private ItemStack createItem(Material material, String name, List<String> lore) {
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
