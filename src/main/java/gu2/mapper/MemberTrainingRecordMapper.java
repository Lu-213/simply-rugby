package gu2.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import gu2.dto.TrainingMemberDTO;
import gu2.entity.MemberTrainingRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface MemberTrainingRecordMapper extends BaseMapper<MemberTrainingRecord> {

    // 原有：DTO 接收统计
    List<TrainingMemberDTO> selectStatistics(
            @Param("playerType") String playerType,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    // 原有：Map 接收统计（解决 null 映射）
    List<Map<String, Object>> selectStatisticsMap(
            @Param("playerType") String playerType,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    // 原有：查询单个成员无成绩记录
    List<MemberTrainingRecord> selectRecordWithoutScore(
            @Param("memberId") Long memberId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    // ===================== 新增方法（已完善） =====================
    /**
     * 查询所有成员 无成绩的训练记录
     */
    List<MemberTrainingRecord> selectAllRecordsWithoutScore(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * 无条件统计全部（时间范围）
     */
    List<Map<String, Object>> selectStatisticsAll(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * 按角色（球员类型）统计
     */
    List<Map<String, Object>> selectStatisticsByRole(
            @Param("playerType") String playerType,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}