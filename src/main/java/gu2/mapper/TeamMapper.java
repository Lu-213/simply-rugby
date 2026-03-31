package gu2.mapper;

import gu2.entity.Team;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface TeamMapper {

    @Insert("INSERT INTO rugby_team(team_name, captain, coach_id, member_count, create_time, status) " +
            "VALUES(#{teamName}, #{captain}, #{coachId}, #{memberCount}, #{createTime}, #{status})")
    int insert(Team team);

    // 【修复】这里加上 coach_id
    @Update("UPDATE rugby_team SET team_name=#{teamName}, captain=#{captain}, coach_id=#{coachId}, member_count=#{memberCount}, status=#{status} WHERE id=#{id}")
    int update(Team team);

    @Delete("DELETE FROM rugby_team WHERE id=#{id}")
    int delete(Long id);

    @Select("SELECT * FROM rugby_team WHERE id=#{id}")
    Team selectById(Long id);

    @Select("SELECT * FROM rugby_team")
    List<Team> selectAll();

    @Select("SELECT * FROM rugby_team WHERE status=#{status}")
    List<Team> selectByStatus(String status);

    @Select("SELECT t.*, u.name as coachName " +
            "FROM rugby_team t " +
            "LEFT JOIN user u ON t.coach_id = u.id")
    List<Team> selectAllWithCoach();
}