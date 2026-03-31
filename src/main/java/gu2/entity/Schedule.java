package gu2.entity;

import lombok.Data;
import java.util.Date;

/**
 * 比赛日程实体类
 */
@Data
public class Schedule {
    private Long id;
    private String competitionName;    // 赛事名称
    private String opponentTeams;      // 对手队伍
    private Date competitionTime;      // 比赛时间
    private String status;             // 状态：NOT_STARTED / ONGOING / FINISHED / CANCELLED
    private Long ourTeamId;            // 我方队伍ID（数据库字段）
    private String ourTeamName;        // 队伍名称（查询返回用，不存库）
}