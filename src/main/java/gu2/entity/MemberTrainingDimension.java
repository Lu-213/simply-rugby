package gu2.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 队员训练维度评分表（雷达图数据来源）
 */
@Data
@TableName("member_training_dimension")
public class MemberTrainingDimension {
    @TableId(type = IdType.AUTO)
    private Long id;             // 主键ID
    private Long memberId;       // 队员ID
    private String memberName;   // 队员姓名
    private Integer speedScore;  // 速度得分（0-100）
    private Integer strengthScore;// 力量得分（0-100）
    private Integer enduranceScore;// 耐力得分（0-100）
    private Integer skillScore;  // 技巧得分（0-100）
    private Integer cooperationScore;// 配合得分（0-100）
    private Integer tacticsScore;// 战术理解得分（0-100）
    private String createTime;   // 评分时间
}