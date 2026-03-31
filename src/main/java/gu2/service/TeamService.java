package gu2.service;

import gu2.entity.Team;

import java.util.List;

/**
 * 队伍Service接口
 */
public interface TeamService {
    boolean addTeam(Team team);

    boolean updateTeam(Team team);

    boolean deleteTeam(Long id);

    Team getTeamById(Long id);

    List<Team> getAllTeams();

    List<Team> getTeamsByStatus(String status);

    boolean adjustTeamMember(Long teamId, Long memberId, String operation);
}