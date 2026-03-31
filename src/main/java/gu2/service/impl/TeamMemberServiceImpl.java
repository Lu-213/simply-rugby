package gu2.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import gu2.entity.TeamMember;
import gu2.mapper.TeamMemberMapper;
import gu2.service.TeamMemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class TeamMemberServiceImpl extends ServiceImpl<TeamMemberMapper, TeamMember> implements TeamMemberService {

    @Autowired
    private TeamMemberMapper teamMemberMapper;

    @Override
    public List<Map<String, Object>> getMembersByTeamId(Long teamId) {
        return teamMemberMapper.selectMembersByTeamId(teamId);
    }

    @Override
    public boolean removeMemberFromTeam(Long teamId, Long memberId) {
        QueryWrapper<TeamMember> wrapper = new QueryWrapper<>();
        wrapper.eq("team_id", teamId)
                .eq("member_id", memberId)
                .eq("status", "NORMAL");
        TeamMember teamMember = this.getOne(wrapper);
        if (teamMember != null) {
            teamMember.setStatus("REMOVED");
            return this.updateById(teamMember);
        }
        return false;
    }


}