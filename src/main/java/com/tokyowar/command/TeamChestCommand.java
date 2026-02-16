package com.tokyowar.command;

import com.tokyowar.TokyoWar;
import com.tokyowar.team.TeamChest;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class TeamChestCommand implements CommandExecutor {
    
    private final TokyoWar plugin;
    private TeamChest teamChest;
    
    public TeamChestCommand(TokyoWar plugin) {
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
            player.sendMessage(Component.text("팀에 소속되어야 국가 창고를 사용할 수 있습니다.").color(NamedTextColor.RED));
            return true;
        }
        
        if (teamChest == null) {
            teamChest = new TeamChest(plugin);
        }
        
        teamChest.open(player, teamName);
        return true;
    }
    
    public TeamChest getTeamChest() {
        if (teamChest == null) {
            teamChest = new TeamChest(plugin);
        }
        return teamChest;
    }
}
