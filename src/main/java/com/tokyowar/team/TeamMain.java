package com.tokyowar.team;

import com.google.gson.JsonObject;
import com.tokyowar.TokyoWar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.*;

public class TeamMain {

    private final TokyoWar plugin;
    private final TeamGson teamGson;
    private final Map<String, Set<UUID>> teams; // 팀명 -> UUID 목록
    private final Map<String, UUID> teamLeaders; // 팀명 -> 팀장 UUID
    private final Map<String, TextColor> teamColors; // 팀명 -> 팀 색상
    private final Map<String, Location> teamBase1; // 팀명 -> 기지1 위치
    private final Map<String, Location> teamBase2; // 팀명 -> 기지2 위치
    private final Map<UUID, Long> leaveTimestamps; // UUID -> 탈퇴 시간
    private final Scoreboard scoreboard;

    public TeamMain(TokyoWar plugin) {
        this.plugin = plugin;
        this.teamGson = new TeamGson(plugin);
        this.teams = new HashMap<>();
        this.teamLeaders = new HashMap<>();
        this.teamColors = new HashMap<>();
        this.teamBase1 = new HashMap<>();
        this.teamBase2 = new HashMap<>();
        this.leaveTimestamps = new HashMap<>();
        this.scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();

        // 방랑자 팀 생성
        defaultTeam();
    }

    public void loadTeams() {
        JsonObject data = teamGson.load();
        if (data != null) {
            teamGson.deserialize(data, teams, teamLeaders, teamColors, teamBase1, teamBase2, leaveTimestamps);
        }
        updateAllScoreboardTeams();
    }

    public void saveTeams() {
        JsonObject data = teamGson.serialize(teams, teamLeaders, teamColors, teamBase1, teamBase2, leaveTimestamps);
        teamGson.save(data);
    }

    public void defaultTeam() {
        if (!teams.containsKey("방랑자")) {
            teams.put("방랑자", new HashSet<>());
            teamColors.put("방랑자", NamedTextColor.GRAY);
            createScoreboardTeam("방랑자");
        }
    }

    public boolean createTeam(String teamName, Player leader) {
        if (teamName.equals("NULL") || teamName.equals("방랑자")) {
            leader.sendMessage(Component.text("사용할 수 없는 팀 이름입니다.").color(NamedTextColor.RED));
            return false;
        }

        if (teams.containsKey(teamName)) {
            leader.sendMessage(Component.text("이미 존재하는 팀 이름입니다.").color(NamedTextColor.RED));
            return false;
        }

        String currentTeam = getPlayerTeam(leader.getUniqueId());
        if (!currentTeam.equals("방랑자")) {
            leader.sendMessage(Component.text("이미 팀에 소속되어 있습니다.").color(NamedTextColor.RED));
            return false;
        }

        // 방랑자에서 제거
        teams.get("방랑자").remove(leader.getUniqueId());

        // 새 팀 생성
        Set<UUID> members = new HashSet<>();
        members.add(leader.getUniqueId());
        teams.put(teamName, members);
        teamLeaders.put(teamName, leader.getUniqueId());
        teamColors.put(teamName, NamedTextColor.WHITE);

        createScoreboardTeam(teamName);
        updatePlayerScoreboardTeam(leader, teamName);

        leader.sendMessage(Component.text("팀 '").color(NamedTextColor.GREEN)
                .append(Component.text(teamName).color(teamColors.get(teamName)))
                .append(Component.text("'이(가) 생성되었습니다.")));

        saveTeams();
        return true;
    }

    public boolean deleteTeam(String teamName, Player deleter) {
        if (!teams.containsKey(teamName) || teamName.equals("방랑자")) {
            return false;
        }

        if (!isLeader(teamName, deleter.getUniqueId())) {
            return false;
        }

        // 모든 팀원을 방랑자로 이동
        Set<UUID> members = new HashSet<>(teams.get(teamName));
        for (UUID memberId : members) {
            teams.get("방랑자").add(memberId);
            Player member = Bukkit.getPlayer(memberId);
            if (member != null) {
                updatePlayerScoreboardTeam(member, "방랑자");
                member.sendMessage(Component.text("팀이 해체되어 방랑자가 되었습니다.").color(NamedTextColor.YELLOW));
            }
        }

        // 팀 데이터 제거
        teams.remove(teamName);
        teamLeaders.remove(teamName);
        teamColors.remove(teamName);
        teamBase1.remove(teamName);
        teamBase2.remove(teamName);

        removeScoreboardTeam(teamName);

        saveTeams();
        return true;
    }

    public boolean addMember(String teamName, UUID playerId) {
        if (!teams.containsKey(teamName)) {
            return false;
        }

        // 탈퇴 쿨타임 체크
        if (leaveTimestamps.containsKey(playerId)) {
            long leaveTime = leaveTimestamps.get(playerId);
            long dayInMillis = 24 * 60 * 60 * 1000L;
            if (System.currentTimeMillis() - leaveTime < dayInMillis) {
                return false;
            } else {
                leaveTimestamps.remove(playerId);
            }
        }

        String currentTeam = getPlayerTeam(playerId);
        if (!currentTeam.equals("방랑자")) {
            return false;
        }

        teams.get("방랑자").remove(playerId);
        teams.get(teamName).add(playerId);

        Player player = Bukkit.getPlayer(playerId);
        if (player != null) {
            updatePlayerScoreboardTeam(player, teamName);
        }

        saveTeams();
        return true;
    }

    public boolean removeMember(String teamName, UUID playerId) {
        if (!teams.containsKey(teamName) || teamName.equals("방랑자")) {
            return false;
        }

        if (!teams.get(teamName).contains(playerId)) {
            return false;
        }

        teams.get(teamName).remove(playerId);
        teams.get("방랑자").add(playerId);
        leaveTimestamps.put(playerId, System.currentTimeMillis());

        Player player = Bukkit.getPlayer(playerId);
        if (player != null) {
            updatePlayerScoreboardTeam(player, "방랑자");
        }

        // 팀장이 나가면 팀 해체
        if (isLeader(teamName, playerId)) {
            Set<UUID> remainingMembers = new HashSet<>(teams.get(teamName));
            for (UUID memberId : remainingMembers) {
                teams.get(teamName).remove(memberId);
                teams.get("방랑자").add(memberId);
                Player member = Bukkit.getPlayer(memberId);
                if (member != null) {
                    updatePlayerScoreboardTeam(member, "방랑자");
                    member.sendMessage(Component.text("팀장이 탈퇴하여 팀이 해체되었습니다.").color(NamedTextColor.YELLOW));
                }
            }
            teams.remove(teamName);
            teamLeaders.remove(teamName);
            teamColors.remove(teamName);
            teamBase1.remove(teamName);
            teamBase2.remove(teamName);
            removeScoreboardTeam(teamName);
        }

        saveTeams();
        return true;
    }

    public String getPlayerTeam(UUID playerId) {
        for (Map.Entry<String, Set<UUID>> entry : teams.entrySet()) {
            if (entry.getValue().contains(playerId)) {
                return entry.getKey();
            }
        }
        return "방랑자";
    }

    public boolean isLeader(String teamName, UUID playerId) {
        return teamLeaders.containsKey(teamName) && teamLeaders.get(teamName).equals(playerId);
    }

    public boolean sameTeam(UUID player1, UUID player2) {
        String team1 = getPlayerTeam(player1);
        String team2 = getPlayerTeam(player2);
        return team1.equals(team2) && !team1.equals("방랑자");
    }

    public void setTeamColor(String teamName, TextColor color) {
        if (teams.containsKey(teamName)) {
            teamColors.put(teamName, color);
            updateScoreboardTeamColor(teamName, color);
            saveTeams();
        }
    }

    public TextColor getTeamColor(String teamName) {
        return teamColors.getOrDefault(teamName, NamedTextColor.WHITE);
    }

    public void setBase(String teamName, int baseNumber, Location location) {
        if (baseNumber == 1) {
            teamBase1.put(teamName, location);
        } else if (baseNumber == 2) {
            teamBase2.put(teamName, location);
        }
        saveTeams();
    }

    public Location getBase(String teamName, int baseNumber) {
        if (baseNumber == 1) {
            return teamBase1.get(teamName);
        } else if (baseNumber == 2) {
            return teamBase2.get(teamName);
        }
        return null;
    }

    public Set<String> getAllTeamNames() {
        return new HashSet<>(teams.keySet());
    }

    public Set<UUID> getTeamMembers(String teamName) {
        return teams.getOrDefault(teamName, new HashSet<>());
    }

    public UUID getTeamLeader(String teamName) {
        return teamLeaders.get(teamName);
    }

    public boolean canJoinTeam(UUID playerId) {
        if (!leaveTimestamps.containsKey(playerId)) {
            return true;
        }

        long leaveTime = leaveTimestamps.get(playerId);
        long dayInMillis = 24 * 60 * 60 * 1000L;
        return System.currentTimeMillis() - leaveTime >= dayInMillis;
    }

    public long getRemainingCooldown(UUID playerId) {
        if (!leaveTimestamps.containsKey(playerId)) {
            return 0;
        }

        long leaveTime = leaveTimestamps.get(playerId);
        long dayInMillis = 24 * 60 * 60 * 1000L;
        long elapsed = System.currentTimeMillis() - leaveTime;
        return Math.max(0, dayInMillis - elapsed);
    }

    // Scoreboard 관련 메서드
    private void createScoreboardTeam(String teamName) {
        Team team = scoreboard.getTeam(teamName);
        if (team == null) {
            team = scoreboard.registerNewTeam(teamName);
        }
        TextColor color = getTeamColor(teamName);
        if (color instanceof NamedTextColor namedColor) {
            team.color(namedColor);
        }
    }

    private void removeScoreboardTeam(String teamName) {
        Team team = scoreboard.getTeam(teamName);
        if (team != null) {
            team.unregister();
        }
    }

    private void updateScoreboardTeamColor(String teamName, TextColor color) {
        Team team = scoreboard.getTeam(teamName);
        if (team != null && color instanceof NamedTextColor namedColor) {
            team.color(namedColor);
        }
    }

    private void updatePlayerScoreboardTeam(Player player, String teamName) {
        // 모든 팀에서 제거
        for (Team team : scoreboard.getTeams()) {
            team.removeEntry(player.getName());
        }

        // 새 팀에 추가
        Team team = scoreboard.getTeam(teamName);
        if (team != null) {
            team.addEntry(player.getName());
        }
    }

    private void updateAllScoreboardTeams() {
        // 기존 팀 정리
        for (Team team : new ArrayList<>(scoreboard.getTeams())) {
            team.unregister();
        }

        // 모든 팀 재생성
        for (String teamName : teams.keySet()) {
            createScoreboardTeam(teamName);
            for (UUID memberId : teams.get(teamName)) {
                Player player = Bukkit.getPlayer(memberId);
                if (player != null) {
                    updatePlayerScoreboardTeam(player, teamName);
                }
            }
        }
    }
}