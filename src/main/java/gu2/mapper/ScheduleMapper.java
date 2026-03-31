package gu2.mapper;

import gu2.entity.Schedule;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 比赛日程Mapper接口
 */
@Mapper
public interface ScheduleMapper {

    // 新增：必须插入 our_team_id
    @Insert("INSERT INTO rugby_schedule(competition_name, opponent_teams, competition_time, status, our_team_id) " +
            "VALUES(#{competitionName}, #{opponentTeams}, #{competitionTime}, #{status}, #{ourTeamId})")
    int insert(Schedule schedule);

    // 修改：必须更新 our_team_id
    @Update("UPDATE rugby_schedule SET competition_name=#{competitionName}, opponent_teams=#{opponentTeams}, " +
            "competition_time=#{competitionTime},  status=#{status}, our_team_id=#{ourTeamId} WHERE id=#{id}")
    int update(Schedule schedule);

    @Delete("DELETE FROM rugby_schedule WHERE id=#{id}")
    int delete(Long id);

    // 单条查询：联表查队伍名称 ✅ 修复表名
    @Select("SELECT s.*, t.team_name AS our_team_name " +
            "FROM rugby_schedule s " +
            "LEFT JOIN rugby_team t ON s.our_team_id = t.id " +
            "WHERE s.id=#{id}")
    Schedule selectById(Long id);

    // 列表查询：联表查队伍名称 ✅ 修复表名
    @Select("SELECT s.*, t.team_name AS our_team_name " +
            "FROM rugby_schedule s " +
            "LEFT JOIN rugby_team t ON s.our_team_id = t.id")
    List<Schedule> selectAll();

    // 按状态查询：联表查队伍名称 ✅ 修复表名
    @Select("SELECT s.*, t.team_name AS our_team_name " +
            "FROM rugby_schedule s " +
            "LEFT JOIN rugby_team t ON s.our_team_id = t.id " +
            "WHERE s.status=#{status}")
    List<Schedule> selectByStatus(String status);
}