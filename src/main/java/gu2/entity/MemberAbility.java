package gu2.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("member_ability")
public class MemberAbility {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long memberId;
    private Double speed;
    private Double strength;
    private Double agility;
    private Double endurance;
    private Double skill;
    private LocalDateTime createTime;
}