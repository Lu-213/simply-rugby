package gu2.service.impl;

import gu2.entity.Team;
import gu2.entity.TeamMember;
import gu2.mapper.TeamMapper;
import gu2.mapper.TeamMemberMapper;
import gu2.service.TeamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class TeamServiceImpl implements TeamService {

    @Autowired
    private TeamMapper teamMapper;

    @Autowired
    private TeamMemberMapper teamMemberMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addTeam(Team team) {
        // 初始化人数
        if (team.getMemberCount() == null) {
            team.setMemberCount(0);
        }
        return teamMapper.insert(team) > 0;
    }

    // ======================================
    // 【优化版】修改队伍 —— 保存教练 + 球员
    // ======================================
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateTeam(Team team) {
        // 1. 非空校验
        if (team == null || team.getId() == null) {
            return false;
        }
        Long teamId = team.getId();
        List<Long> memberIds = team.getMemberIds();

        // 2. 先删除该队伍所有旧成员
        teamMemberMapper.deleteByTeamId(teamId);

        // 3. 批量插入新成员
        if (!CollectionUtils.isEmpty(memberIds)) {
            List<TeamMember> memberList = new ArrayList<>();
            for (Long memberId : memberIds) {
                TeamMember tm = new TeamMember();
                tm.setTeamId(teamId);
                tm.setMemberId(memberId);
                tm.setStatus("正常");
                memberList.add(tm);
            }
            // 推荐使用批量插入（效率更高），没有批量方法就保留循环插入
            teamMemberMapper.batchInsert(memberList);
        }

        // 4. 一次性更新队伍信息 + 人数（只执行一次update）
        team.setMemberCount(CollectionUtils.isEmpty(memberIds) ? 0 : memberIds.size());
        return teamMapper.update(team) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteTeam(Long id) {
        // 先删关联成员，再删队伍
        teamMemberMapper.deleteByTeamId(id);
        return teamMapper.delete(id) > 0;
    }

    @Override
    public Team getTeamById(Long id) {
        Team team = teamMapper.selectById(id);
        if (team == null) {
            return null;
        }

        List<Map<String, Object>> memberList = teamMemberMapper.selectMembersByTeamId(id);
        List<Long> memberIds = new ArrayList<>();
        List<String> memberNames = new ArrayList<>();

        for (Map<String, Object> map : memberList) {
            memberIds.add((Long) map.get("id"));
            memberNames.add((String) map.get("name"));
        }

        team.setMemberIds(memberIds);
        team.setMemberNames(memberNames);
        return team;
    }

    @Override
    public List<Team> getAllTeams() {
        List<Team> teamList = teamMapper.selectAllWithCoach();
        // 装配成员信息
        for (Team team : teamList) {
            List<Map<String, Object>> members = teamMemberMapper.selectMembersByTeamId(team.getId());
            team.setMembers(members);

            // ===================== 【缺失的关键代码：加上这一段】 =====================
            List<Long> memberIds = new ArrayList<>();
            List<String> memberNames = new ArrayList<>();
            for (Map<String, Object> map : members) {
                memberIds.add((Long) map.get("id"));
                memberNames.add((String) map.get("name"));
            }
            team.setMemberIds(memberIds);
            team.setMemberNames(memberNames);
            // ======================================================================
        }
        return teamList;
    }

    @Override
    public List<Team> getTeamsByStatus(String status) {
        return teamMapper.selectByStatus(status);
    }

    // ======================================
    // 【修复版】单独调整成员数量
    // ======================================
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean adjustTeamMember(Long teamId, Long memberId, String operation) {
        Team team = teamMapper.selectById(teamId);
        if (team == null) {
            return false;
        }

        int count = team.getMemberCount() == null ? 0 : team.getMemberCount();
        if ("ADD".equalsIgnoreCase(operation)) {
            team.setMemberCount(count + 1);
        } else if ("REMOVE".equalsIgnoreCase(operation)) {
            // 防止人数为负数
            team.setMemberCount(Math.max(0, count - 1));
        } else {
            return false;
        }

        return teamMapper.update(team) > 0;
    }
}