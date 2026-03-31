package gu2.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import gu2.entity.TrainingPlanMember;
import gu2.mapper.TrainingPlanMemberMapper;
import gu2.service.TrainingPlanMemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TrainingPlanMemberServiceImpl extends ServiceImpl<TrainingPlanMemberMapper, TrainingPlanMember> implements TrainingPlanMemberService {

    @Autowired
    private TrainingPlanMemberMapper planMemberMapper;
    // 批量绑定球员（事务保证原子性）
    @Override
    @Transactional
    public boolean bindMembers(Long planId, List<Long> memberIds) {
        // 先删除该计划已绑定的球员（可选，根据业务是否允许重复绑定）
        QueryWrapper<TrainingPlanMember> wrapper = new QueryWrapper<>();
        wrapper.eq("plan_id", planId);
        this.remove(wrapper);

        // 批量插入新关联
        List<TrainingPlanMember> list = memberIds.stream()
                .map(memberId -> {
                    TrainingPlanMember tpm = new TrainingPlanMember();
                    tpm.setPlanId(planId);
                    tpm.setMemberId(memberId);
                    return tpm;
                }).collect(Collectors.toList());
        return this.saveBatch(list);
    }

    // 根据计划ID查球员ID列表
    @Override
    public List<Long> getMemberIdsByPlanId(Long planId) {
        return baseMapper.selectMemberIdsByPlanId(planId);
    }

    // 解除绑定
    @Override
    @Transactional
    public boolean unbindMembers(Long planId, List<Long> memberIds) {
        QueryWrapper<TrainingPlanMember> wrapper = new QueryWrapper<>();
        wrapper.eq("plan_id", planId)
                .in("member_id", memberIds);
        return this.remove(wrapper);
    }
    @Override
    public List<Long> getOccupiedMemberIdsExcludePlan(Long excludePlanId) {
        return baseMapper.selectOccupiedMemberIdsExcludePlan(excludePlanId);
    }
    @Override
    public List<Long> getOccupiedMemberIds() {
        return baseMapper.selectAllOccupiedMemberIds();
    }
    @Override
    public List<Long> getPlanIdsByMemberId(Long memberId) {
        QueryWrapper<TrainingPlanMember> wrapper = new QueryWrapper<>();
        wrapper.eq("member_id", memberId);
        List<TrainingPlanMember> list = planMemberMapper.selectList(wrapper);
        return list.stream()
                .map(TrainingPlanMember::getPlanId)
                .collect(Collectors.toList());
    }
}