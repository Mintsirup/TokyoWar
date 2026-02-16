package com.tokyowar.listeners;

import com.tokyowar.TokyoWar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class PvpListener implements Listener {
    
    private final TokyoWar plugin;
    
    public PvpListener(TokyoWar plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onPvp(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player victim)) {
            return;
        }
        
        if (!(event.getDamager() instanceof Player attacker)) {
            return;
        }
        
        // 같은 팀이면 데미지 취소
        if (plugin.getTeamMain().sameTeam(attacker.getUniqueId(), victim.getUniqueId())) {
            event.setCancelled(true);
            attacker.sendMessage(Component.text("같은 팀원을 공격할 수 없습니다.").color(NamedTextColor.RED));
        }
    }
}
