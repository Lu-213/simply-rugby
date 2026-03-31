package gu2.service;

import com.baomidou.mybatisplus.extension.service.IService;
import gu2.entity.TeamMember;

import java.util.List;
import java.util.Map;

public interface TeamMemberService extends IService<TeamMember> {
    /**
     * 根据队伍ID查询队员列表
     */
    List<Map<String, Object>> getMembersByTeamId(Long teamId);

    /**
     * 移出队伍队员
     */
    boolean removeMemberFromTeam(Long teamId, Long memberId);
}