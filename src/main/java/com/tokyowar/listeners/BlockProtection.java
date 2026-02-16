package com.tokyowar.listeners;

import com.tokyowar.TokyoWar;
import com.tokyowar.core.CoreMain.CoreData;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityExplodeEvent;

import java.util.Iterator;

public class BlockProtection implements Listener {
    
    private final TokyoWar plugin;
    
    public BlockProtection(TokyoWar plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        Location loc = event.getBlock().getLocation();
        
        // 코어 영역인지 확인
        for (CoreData core : plugin.getCoreMain().getAllCores()) {
            if (isInCoreArea(loc, core)) {
                event.setCancelled(true);
                return;
            }
        }
    }
    
    @EventHandler
    public void onExplode(EntityExplodeEvent event) {
        Iterator<org.bukkit.block.Block> iterator = event.blockList().iterator();
        
        while (iterator.hasNext()) {
            org.bukkit.block.Block block = iterator.next();
            Location loc = block.getLocation();
            
            // 코어 영역인지 확인
            for (CoreData core : plugin.getCoreMain().getAllCores()) {
                if (isInCoreArea(loc, core)) {
                    iterator.remove();
                    break;
                }
            }
        }
    }
    
    private boolean isInCoreArea(Location loc, CoreData core) {
        int x = loc.getBlockX();
        int y = loc.getBlockY();
        int z = loc.getBlockZ();
        
        // 5x5 영역 확인 (중심에서 ±2)
        boolean inXRange = x >= core.x - 2 && x <= core.x + 2;
        boolean inZRange = z >= core.z - 2 && z <= core.z + 2;
        boolean inYRange = y >= core.y && y <= core.y + 10;
        
        return inXRange && inZRange && inYRange;
    }
}
