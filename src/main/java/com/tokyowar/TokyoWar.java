package com.tokyowar;

import com.tokyowar.command.*;
import com.tokyowar.core.CoreMain;
import com.tokyowar.listeners.*;
import com.tokyowar.menu.GUIManager;
import com.tokyowar.team.TeamMain;
import com.tokyowar.tpa.TpaMain;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Ghast;
import org.bukkit.plugin.java.JavaPlugin;

public class TokyoWar extends JavaPlugin {
    
    private static TokyoWar instance;
    private TeamMain teamMain;
    private CoreMain coreMain;
    private TpaMain tpaMain;
    private GUIManager guiManager;

    @Override
    public void onEnable() {
        instance = this;

        if (!getDataFolder().exists()) {
            getDataFolder().mkdirs();
        }

        // 매니저 초기화
        teamMain = new TeamMain(this);
        coreMain = new CoreMain(this);
        tpaMain = new TpaMain(this);
        guiManager = new GUIManager(this);

        // 명령어 등록
        registerCommands();

        // 리스너 등록
        registerListeners();

        // 데이터 로드
        teamMain.loadTeams();
        coreMain.loadCores();

        // 기존 가스트 제거
        coreMain.removeAllCoreGhasts();

        // 코어 생성 (1틱 후에 실행)
        Bukkit.getScheduler().runTaskLater(this, () -> {
            coreMain.reloadCoreFromConfig(false);
        }, 1L);

        // 코어 시간 체커 시작
        coreMain.startTimeChecker();

        getLogger().info("TokyoWar 플러그인이 활성화되었습니다!");
    }

    @Override
    public void onDisable() {
        // 모든 가스트 제거
        for (World world : Bukkit.getWorlds()) {
            world.getEntitiesByClass(Ghast.class).forEach(ghast -> {
                if (ghast.customName() != null) {
                    ghast.remove();
                }
            });
        }

        // 데이터 저장
        if (teamMain != null) {
            teamMain.saveTeams();
        }
        if (coreMain != null) {
            coreMain.saveCores();
        }

        getLogger().info("TokyoWar 플러그인이 비활성화되었습니다!");
    }
    
    private void registerCommands() {
        getCommand("메뉴").setExecutor(new MenuCommand(this));
        getCommand("gamestart").setExecutor(new GameStartCommand(this));
        getCommand("gamecontinue").setExecutor(new GameContinueCommand(this));
        getCommand("팀").setExecutor(new TeamCommand(this));
        
        TpaCommand tpaCommand = new TpaCommand(this);
        getCommand("tpa").setExecutor(tpaCommand);
        getCommand("tpa").setTabCompleter(tpaCommand);
        
        getCommand("국가창고").setExecutor(new TeamChestCommand(this));
        getCommand("코어등록").setExecutor(new CoreRegisterCommand(this));
        getCommand("기지1").setExecutor(new HomeBaseCommand(this, 1));
        getCommand("기지2").setExecutor(new HomeBaseCommand(this, 2));
        getCommand("팀탈퇴").setExecutor(new TeamLeaveCommand(this));
        getCommand("팀목록").setExecutor(new TeamListCommand(this));
    }
    
    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new PlayerDistanceDetect(this), this);
        getServer().getPluginManager().registerEvents(new MenuClickListener(this), this);
        getServer().getPluginManager().registerEvents(new BlockProtection(this), this);
        getServer().getPluginManager().registerEvents(new CoreDamageListener(this), this);
        getServer().getPluginManager().registerEvents(new PvpListener(this), this);
        getServer().getPluginManager().registerEvents(guiManager, this);
    }
    
    public static TokyoWar getInstance() {
        return instance;
    }
    
    public TeamMain getTeamMain() {
        return teamMain;
    }
    
    public CoreMain getCoreMain() {
        return coreMain;
    }
    
    public TpaMain getTpaMain() {
        return tpaMain;
    }
    
    public GUIManager getGuiManager() {
        return guiManager;
    }
}
