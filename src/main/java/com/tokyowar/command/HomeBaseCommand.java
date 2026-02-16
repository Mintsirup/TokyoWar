package com.tokyowar.command;

import com.tokyowar.TokyoWar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class HomeBaseCommand implements CommandExecutor {
    
    private final TokyoWar plugin;
    private final int baseNumber;
    
    public HomeBaseCommand(TokyoWar plugin, int baseNumber) {
        this.plugin = plugin;
        this.baseNumber = baseNumber;
    }
    
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, 
                            @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            return true;
        }
        
        String teamName = plugin.getTeamMain().getPlayerTeam(player.getUniqueId());
        
        if (teamName.equals("방랑자")) {
            player.sendMessage(Component.text("팀에 소속되어야 기지를 설정할 수 있습니다.").color(NamedTextColor.RED));
            return true;
        }
        
        if (!plugin.getTeamMain().isLeader(teamName, player.getUniqueId())) {
            player.sendMessage(Component.text("팀장만 기지를 설정할 수 있습니다.").color(NamedTextColor.RED));
            return true;
        }
        
        Location loc = player.getLocation();
        plugin.getTeamMain().setBase(teamName, baseNumber, loc);
        
        player.sendMessage(Component.text("기지" + baseNumber + "이(가) 현재 위치로 설정되었습니다.")
            .color(NamedTextColor.GREEN));
        
        return true;
    }
}
