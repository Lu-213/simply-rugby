package gu2.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("training_plan_member")
public class TrainingPlanMember {
    @TableId(type = IdType.AUTO)
    private Long id;                // 主键
    private Long planId;            // 训练计划ID
    private Long memberId;          // 球员ID
    private LocalDateTime createTime; // 创建时间
}