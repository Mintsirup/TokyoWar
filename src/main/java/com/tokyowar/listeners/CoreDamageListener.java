package com.tokyowar.listeners;

import com.tokyowar.TokyoWar;
import com.tokyowar.core.CoreMain.CoreData;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Ghast;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;

public class CoreDamageListener implements Listener {

    private final TokyoWar plugin;

    public CoreDamageListener(TokyoWar plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Ghast ghast)) {
            return;
        }

        // 코어인지 확인
        CoreData core = plugin.getCoreMain().getCoreByGhast(ghast);
        if (core == null) {
            return;
        }

        // 점령 시간이 아니면 데미지 취소
        if (!plugin.getCoreMain().isCaptureTime()) {
            event.setCancelled(true);

            if (event.getDamager() instanceof Player player) {
                player.sendMessage(Component.text("점령 시간이 아닙니다. (월/수/금/일 19:00-20:00)")
                        .color(NamedTextColor.RED));
            }
            return;
        }

        if (!(event.getDamager() instanceof Player attacker)) {
            event.setCancelled(true);
            return;
        }

        String attackerTeam = plugin.getTeamMain().getPlayerTeam(attacker.getUniqueId());

        // 방랑자는 점령 불가
        if (attackerTeam.equals("방랑자")) {
            event.setCancelled(true);
            attacker.sendMessage(Component.text("방랑자는 코어를 점령할 수 없습니다.").color(NamedTextColor.RED));
            return;
        }

        // 이미 소유한 코어는 공격 불가
        if (core.owner.equals(attackerTeam)) {
            event.setCancelled(true);
            attacker.sendMessage(Component.text("이미 소유한 코어입니다.").color(NamedTextColor.YELLOW));
            return;
        }

        // CoreData의 hp를 사용 (가스트 체력은 무시)
        double damage = event.getFinalDamage();
        double newHealth = core.hp - damage;

        if (newHealth <= 0) {
            // 코어 점령
            event.setCancelled(true);

            String oldOwner = core.owner;
            plugin.getCoreMain().updateCoreOwner(core, attackerTeam);

            // 점령 메시지
            Component message = Component.text(attackerTeam).color(plugin.getTeamMain().getTeamColor(attackerTeam))
                    .append(Component.text(" 팀이 코어를 점령했습니다!").color(NamedTextColor.GOLD));

            Bukkit.broadcast(message);
        } else {
            // 체력 업데이트 (CoreData만)
            plugin.getCoreMain().updateCoreHealth(core, newHealth);
        }

        // 가스트는 데미지를 받지 않도록 취소하고 체력 1024로 회복
        event.setCancelled(true);
        ghast.setHealth(1024.0);
    }

    @EventHandler
    public void onEnvironmentalDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Ghast ghast)) {
            return;
        }

        // 코어인지 확인
        CoreData core = plugin.getCoreMain().getCoreByGhast(ghast);
        if (core != null) {
            // 플레이어가 아닌 데미지는 모두 취소
            if (event.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK) {
                event.setCancelled(true);
            }
        }
    }
}