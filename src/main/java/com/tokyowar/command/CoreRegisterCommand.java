package com.tokyowar.command;

import com.tokyowar.TokyoWar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class CoreRegisterCommand implements CommandExecutor {
    
    private final TokyoWar plugin;
    
    public CoreRegisterCommand(TokyoWar plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, 
                            @NotNull String label, @NotNull String[] args) {
        // OP 또는 콘솔만 사용 가능
        if (sender instanceof Player && !sender.isOp()) {
            sender.sendMessage(Component.text("이 명령어를 사용할 권한이 없습니다.").color(NamedTextColor.RED));
            return true;
        }
        
        if (args.length < 4) {
            sender.sendMessage(Component.text("사용법: /코어등록 <x> <y> <z> <코어이름>").color(NamedTextColor.RED));
            return true;
        }
        
        try {
            int x = Integer.parseInt(args[0]);
            int y = Integer.parseInt(args[1]);
            int z = Integer.parseInt(args[2]);
            String name = args[3];
            
            plugin.getCoreMain().registerCore(x, y, z, name);
            sender.sendMessage(Component.text("코어 '" + name + "'이(가) 등록되었습니다.")
                .color(NamedTextColor.GREEN));
            
        } catch (NumberFormatException e) {
            sender.sendMessage(Component.text("좌표는 숫자여야 합니다.").color(NamedTextColor.RED));
        }
        
        return true;
    }
}
