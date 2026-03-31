package gu2.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;

/**
 * 队员训练记录实体类
 * 对应数据库表：member_training_record
 */
@Data
@TableName("member_training_record")
public class MemberTrainingRecord {
    @TableId(type = IdType.AUTO)
    private Long id;             // 记录ID
    private Long memberId;       // 队员ID
    private String memberName;   // 队员姓名
    private Long trainingPlanId; // 训练计划ID
    private LocalDate trainingDate; // 训练日期
    private Double trainingHours; // 训练时长
    private Integer attendance;  // 出勤状态：1-出勤，0-缺勤
}