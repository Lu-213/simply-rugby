package gu2.dto;

import lombok.Data;

/**
 * 单个队员训练统计 DTO
 */
@Data
public class TrainingMemberDTO {
    // 队员ID
    private Long memberId;
    // 队员姓名
    private String memberName;
    // 训练次数
    private Integer trainingCount;
    // 总训练时长（小时）
    private Double totalHours;
    // 出勤率（%）
    private Double attendanceRate;

    // ===================== 新增字段，解决报错 =====================
    // 未完成训练次数（score为空）
    private Integer unfinishedCount;
}