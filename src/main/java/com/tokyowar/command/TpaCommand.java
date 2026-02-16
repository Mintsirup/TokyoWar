package com.tokyowar.command;

import com.tokyowar.TokyoWar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class TpaCommand implements CommandExecutor, TabCompleter {
    
    private final TokyoWar plugin;
    
    public TpaCommand(TokyoWar plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, 
                            @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            return true;
        }
        
        if (args.length == 0) {
            player.sendMessage(Component.text("사용법: /tpa <플레이어>").color(NamedTextColor.RED));
            return true;
        }
        
        // /tpa accept <플레이어>
        if (args[0].equalsIgnoreCase("accept") && args.length >= 2) {
            plugin.getTpaMain().accept(player, args[1]);
            return true;
        }
        
        // /tpa deny <플레이어>
        if (args[0].equalsIgnoreCase("deny") && args.length >= 2) {
            plugin.getTpaMain().deny(player, args[1]);
            return true;
        }
        
        // /tpa <플레이어>
        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) {
            player.sendMessage(Component.text("플레이어를 찾을 수 없습니다.").color(NamedTextColor.RED));
            return true;
        }
        
        if (target.equals(player)) {
            player.sendMessage(Component.text("자기 자신에게는 TPA를 보낼 수 없습니다.").color(NamedTextColor.RED));
            return true;
        }
        
        plugin.getTpaMain().sendRequest(player, target);
        return true;
    }
    
    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, 
                                                @NotNull String label, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();
        
        if (args.length == 1) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (player.getName().toLowerCase().startsWith(args[0].toLowerCase())) {
                    completions.add(player.getName());
                }
            }
        }
        
        return completions;
    }
}
