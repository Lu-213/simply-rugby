package gu2.service;

import com.baomidou.mybatisplus.extension.service.IService;
import gu2.entity.TrainingPlanMember;
import java.util.List;

public interface TrainingPlanMemberService extends IService<TrainingPlanMember> {
    boolean bindMembers(Long planId, List<Long> memberIds);
    List<Long> getMemberIdsByPlanId(Long planId);
    boolean unbindMembers(Long planId, List<Long> memberIds);

    // 新增：获取所有已被占用的球员ID（新增计划时用）
    List<Long> getOccupiedMemberIds();

    // 新增：排除指定计划后，获取已被占用的球员ID（编辑计划时用）
    List<Long> getOccupiedMemberIdsExcludePlan(Long excludePlanId);
    List<Long> getPlanIdsByMemberId(Long memberId);
}