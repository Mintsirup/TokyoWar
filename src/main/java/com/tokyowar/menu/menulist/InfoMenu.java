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
import java.util.List;

public class InfoMenu {
    
    private final TokyoWar plugin;
    
    public InfoMenu(TokyoWar plugin) {
        this.plugin = plugin;
    }
    
    public void open(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, Component.text("정보 메뉴").color(NamedTextColor.GOLD));
        
        // 플러그인 소개 (10번 슬롯)
        ItemStack book = createItem(Material.BOOK, "§6국가 전쟁 플러그인", Arrays.asList(
            "§7국가 전쟁 플러그인입니다.",
            "§7",
            "§e점령 시간:",
            "§7월요일, 수요일, 금요일, 일요일",
            "§719:00 ~ 20:00 (한국 시간)",
            "§7",
            "§e승리 조건:",
            "§7한 팀이 모든 코어를 점령하면 승리!"
        ));
        inv.setItem(10, book);
        
        // 명령어 (13번 슬롯)
        ItemStack stick = createItem(Material.DEBUG_STICK, "§6명령어 목록", Arrays.asList(
            "§7/메뉴 - 메인 메뉴 열기",
            "§7/팀 <이름> - 팀 생성",
            "§7/팀탈퇴 - 팀 탈퇴",
            "§7/팀목록 - 팀 목록 보기",
            "§7/tpa <플레이어> - TPA 요청",
            "§7/국가창고 - 국가 창고 열기",
            "§7/기지1, /기지2 - 기지 설정 (팀장만)"
        ));
        inv.setItem(13, stick);
        
        // 제작자 (16번 슬롯)
        ItemStack commandBlock = createItem(Material.COMMAND_BLOCK, "§6제작자", Arrays.asList(
            "§7제작자: §eMintina_"
        ));
        inv.setItem(16, commandBlock);
        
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
