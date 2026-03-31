package gu2.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 队伍队员关联表
 */
@Data
@TableName("team_member")
public class TeamMember {
    @TableId(type = IdType.AUTO)
    private Long id;          // 主键ID
    private Long teamId;      // 队伍ID
    private Long memberId;    // 队员ID
    private String position;  // 队员位置（前锋/后卫等）
    private String status;    // 状态（正常/移出）
}