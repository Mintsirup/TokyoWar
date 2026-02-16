package com.tokyowar.tpa;

import com.tokyowar.TokyoWar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TpaMain {
    
    private final TokyoWar plugin;
    private final Map<UUID, UUID> activeRequests; // 요청받은 사람 -> 요청한 사람
    private final Map<UUID, Long> cooldowns; // 요청한 사람 -> 쿨다운 종료 시간
    private final long COOLDOWN_TIME = 20 * 60 * 1000L; // 20분 (밀리초)
    private final long REQUEST_EXPIRE_TIME = 60 * 1000L; // 1분 (밀리초)
    
    public TpaMain(TokyoWar plugin) {
        this.plugin = plugin;
        this.activeRequests = new HashMap<>();
        this.cooldowns = new HashMap<>();
    }
    
    public boolean hasCooldown(UUID playerId) {
        if (!cooldowns.containsKey(playerId)) {
            return false;
        }
        
        long endTime = cooldowns.get(playerId);
        if (System.currentTimeMillis() >= endTime) {
            cooldowns.remove(playerId);
            return false;
        }
        
        return true;
    }
    
    public long getRemainCooldown(UUID playerId) {
        if (!cooldowns.containsKey(playerId)) {
            return 0;
        }
        
        long endTime = cooldowns.get(playerId);
        long remaining = endTime - System.currentTimeMillis();
        return Math.max(0, remaining);
    }
    
    public void sendRequest(Player requester, Player target) {
        // 쿨다운 체크
        if (hasCooldown(requester.getUniqueId())) {
            long remaining = getRemainCooldown(requester.getUniqueId());
            long minutes = remaining / (60 * 1000L);
            long seconds = (remaining % (60 * 1000L)) / 1000L;
            requester.sendMessage(Component.text("TPA 쿨다운이 남아있습니다: " + minutes + "분 " + seconds + "초")
                .color(NamedTextColor.RED));
            return;
        }
        
        // 같은 팀인지 확인
        if (!plugin.getTeamMain().sameTeam(requester.getUniqueId(), target.getUniqueId())) {
            requester.sendMessage(Component.text("같은 팀원에게만 TPA 요청을 보낼 수 있습니다.").color(NamedTextColor.RED));
            return;
        }
        
        // 요청 등록
        activeRequests.put(target.getUniqueId(), requester.getUniqueId());
        
        // 대상에게 메시지 전송
        Component message = Component.text(requester.getName() + "이(가) 당신에게 TPA 요청을 보냈습니다. ")
            .color(NamedTextColor.YELLOW)
            .append(Component.text("이 요청은 1분 후에 만료됩니다.").color(NamedTextColor.GRAY))
            .append(Component.newline())
            .append(Component.text("[수락]").color(NamedTextColor.GREEN).decorate(TextDecoration.BOLD)
                .clickEvent(ClickEvent.runCommand("/tpa accept " + requester.getName())))
            .append(Component.text(" "))
            .append(Component.text("[거절]").color(NamedTextColor.RED).decorate(TextDecoration.BOLD)
                .clickEvent(ClickEvent.runCommand("/tpa deny " + requester.getName())));
        
        target.sendMessage(message);
        requester.sendMessage(Component.text(target.getName() + "에게 TPA 요청을 보냈습니다.").color(NamedTextColor.GREEN));
        
        // 1분 후 자동 만료
        new BukkitRunnable() {
            @Override
            public void run() {
                if (activeRequests.containsKey(target.getUniqueId()) && 
                    activeRequests.get(target.getUniqueId()).equals(requester.getUniqueId())) {
                    activeRequests.remove(target.getUniqueId());
                    
                    Player req = Bukkit.getPlayer(requester.getUniqueId());
                    if (req != null) {
                        req.sendMessage(Component.text("TPA 요청이 만료되었습니다.").color(NamedTextColor.YELLOW));
                    }
                }
            }
        }.runTaskLater(plugin, 20L * 60L); // 60초 후
    }
    
    public void accept(Player accepter, String requesterName) {
        if (!hasRequest(accepter.getUniqueId())) {
            accepter.sendMessage(Component.text("받은 TPA 요청이 없습니다.").color(NamedTextColor.RED));
            return;
        }
        
        UUID requesterId = activeRequests.get(accepter.getUniqueId());
        Player requester = Bukkit.getPlayer(requesterId);
        
        if (requester == null || !requester.getName().equals(requesterName)) {
            accepter.sendMessage(Component.text("요청자를 찾을 수 없습니다.").color(NamedTextColor.RED));
            activeRequests.remove(accepter.getUniqueId());
            return;
        }
        
        // 텔레포트
        requester.teleport(accepter.getLocation());
        
        // 메시지
        requester.sendMessage(Component.text(accepter.getName() + "에게 텔레포트되었습니다.").color(NamedTextColor.GREEN));
        accepter.sendMessage(Component.text(requester.getName() + "이(가) 텔레포트되었습니다.").color(NamedTextColor.GREEN));
        
        // 쿨다운 설정
        cooldowns.put(requesterId, System.currentTimeMillis() + COOLDOWN_TIME);
        
        // 요청 제거
        activeRequests.remove(accepter.getUniqueId());
    }
    
    public void deny(Player denier, String requesterName) {
        if (!hasRequest(denier.getUniqueId())) {
            denier.sendMessage(Component.text("받은 TPA 요청이 없습니다.").color(NamedTextColor.RED));
            return;
        }
        
        UUID requesterId = activeRequests.get(denier.getUniqueId());
        Player requester = Bukkit.getPlayer(requesterId);
        
        if (requester == null || !requester.getName().equals(requesterName)) {
            activeRequests.remove(denier.getUniqueId());
            return;
        }
        
        requester.sendMessage(Component.text("TPA 요청이 거절되었습니다.").color(NamedTextColor.RED));
        denier.sendMessage(Component.text("TPA 요청을 거절했습니다.").color(NamedTextColor.YELLOW));
        
        activeRequests.remove(denier.getUniqueId());
    }
    
    public boolean hasRequest(UUID playerId) {
        return activeRequests.containsKey(playerId);
    }
    
    public void cancelExpire(UUID playerId) {
        activeRequests.remove(playerId);
    }
}
