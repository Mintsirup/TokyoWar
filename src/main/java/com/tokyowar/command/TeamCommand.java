package com.tokyowar.command;

import com.tokyowar.TokyoWar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class TeamCommand implements CommandExecutor {
    
    private final TokyoWar plugin;
    
    public TeamCommand(TokyoWar plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, 
                            @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            return true;
        }
        
        if (args.length == 0) {
            player.sendMessage(Component.text("사용법: /팀 <팀이름>").color(NamedTextColor.RED));
            return true;
        }
        
        String teamName = args[0];
        plugin.getTeamMain().createTeam(teamName, player);
        
        return true;
    }
}
