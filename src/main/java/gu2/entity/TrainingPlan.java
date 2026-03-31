package gu2.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;

@Data
@TableName("training_plan")
public class TrainingPlan {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String planName;        // 计划名称（对应数据库 plan_name）
    private LocalDate trainingDate; // 训练日期（对应数据库 training_date）
    private Double hours;           // 训练时长
    private String content;         // 训练内容
    private String coach;           // 教练
    private Integer status;         // 训练状态：0-未完成，1-已完成
}