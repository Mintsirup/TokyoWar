package com.tokyowar.command;

import com.tokyowar.TokyoWar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class TeamLeaveCommand implements CommandExecutor {
    
    private final TokyoWar plugin;
    
    public TeamLeaveCommand(TokyoWar plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, 
                            @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            return true;
        }
        
        String teamName = plugin.getTeamMain().getPlayerTeam(player.getUniqueId());
        
        if (teamName.equals("방랑자")) {
            player.sendMessage(Component.text("현재 팀에 소속되어 있지 않습니다.").color(NamedTextColor.RED));
            return true;
        }
        
        boolean success = plugin.getTeamMain().removeMember(teamName, player.getUniqueId());
        
        if (success) {
            player.sendMessage(Component.text("팀에서 탈퇴했습니다. 1일 동안 팀 초대를 받을 수 없습니다.")
                .color(NamedTextColor.YELLOW));
        } else {
            player.sendMessage(Component.text("팀 탈퇴에 실패했습니다.").color(NamedTextColor.RED));
        }
        
        return true;
    }
}
