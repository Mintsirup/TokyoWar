package com.tokyowar.command;

import com.tokyowar.TokyoWar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

public class GameStartCommand implements CommandExecutor {
    
    private final TokyoWar plugin;
    private final Random random = new Random();
    
    public GameStartCommand(TokyoWar plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, 
                            @NotNull String label, @NotNull String[] args) {
        // 콘솔만 사용 가능
        if (!(sender instanceof ConsoleCommandSender)) {
            sender.sendMessage(Component.text("이 명령어는 콘솔에서만 사용할 수 있습니다.").color(NamedTextColor.RED));
            return true;
        }
        
        World world = Bukkit.getWorld("world");
        if (world == null) {
            sender.sendMessage(Component.text("월드를 찾을 수 없습니다.").color(NamedTextColor.RED));
            return true;
        }
        
        // 월드보더 설정 (42000x48000)
        WorldBorder border = world.getWorldBorder();
        border.setCenter(0, 0);
        border.setSize(48000);
        
        // 모든 플레이어를 4000x4000 범위 내 안전한 곳으로 텔레포트
        for (Player player : Bukkit.getOnlinePlayers()) {
            Location safeLoc = findSafeLocation(world);
            player.teleport(safeLoc);
        }
        
        // 모든 플레이어에게 게임 시작 메시지 브로드캐스트
        Bukkit.broadcast(Component.text("국가 전쟁 게임이 시작되었습니다!").color(NamedTextColor.GOLD));
        
        sender.sendMessage(Component.text("게임이 시작되었습니다.").color(NamedTextColor.GREEN));
        return true;
    }
    
    private Location findSafeLocation(World world) {
        int maxAttempts = 100;
        int attempts = 0;
        
        while (attempts < maxAttempts) {
            // -2000 ~ 2000 범위에서 랜덤 좌표
            int x = random.nextInt(4000) - 2000;
            int z = random.nextInt(4000) - 2000;
            int y = world.getHighestBlockYAt(x, z);
            
            Location loc = new Location(world, x + 0.5, y + 1, z + 0.5);
            
            if (isSafeLocation(loc)) {
                return loc;
            }
            
            attempts++;
        }
        
        // 안전한 장소를 찾지 못한 경우 스폰 위치 반환
        return world.getSpawnLocation();
    }
    
    private boolean isSafeLocation(Location loc) {
        World world = loc.getWorld();
        if (world == null) return false;
        
        // 발판이 있는지 확인
        Material below = loc.clone().subtract(0, 1, 0).getBlock().getType();
        if (!below.isSolid()) {
            return false;
        }
        
        // 주변 4칸 이내에 용암이 있는지 확인
        for (int x = -4; x <= 4; x++) {
            for (int y = -2; y <= 2; y++) {
                for (int z = -4; z <= 4; z++) {
                    Location checkLoc = loc.clone().add(x, y, z);
                    Material mat = checkLoc.getBlock().getType();
                    if (mat == Material.LAVA) {
                        return false;
                    }
                }
            }
        }
        
        // 머리와 발 위치가 비어있는지 확인
        if (!loc.getBlock().getType().isAir() || !loc.clone().add(0, 1, 0).getBlock().getType().isAir()) {
            return false;
        }
        
        return true;
    }
}
