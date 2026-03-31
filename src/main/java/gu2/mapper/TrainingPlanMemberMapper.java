package gu2.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import gu2.entity.TrainingPlanMember;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface TrainingPlanMemberMapper extends BaseMapper<TrainingPlanMember> {
    // 原有方法
    @Select("SELECT member_id FROM training_plan_member WHERE plan_id = #{planId}")
    List<Long> selectMemberIdsByPlanId(Long planId);

    // 新增：查询所有已被占用的球员ID
    @Select("SELECT DISTINCT member_id FROM training_plan_member")
    List<Long> selectAllOccupiedMemberIds();

    // 新增：排除指定计划后，查询已被占用的球员ID
    @Select("SELECT DISTINCT member_id FROM training_plan_member WHERE plan_id != #{excludePlanId}")
    List<Long> selectOccupiedMemberIdsExcludePlan(Long excludePlanId);
}