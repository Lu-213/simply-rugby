package gu2.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import gu2.entity.TeamMember;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface TeamMemberMapper extends BaseMapper<TeamMember> {

    @Insert("INSERT INTO team_member(team_id, member_id, status) VALUES(#{teamId}, #{memberId}, #{status})")
    int insert(TeamMember teamMember);

    // ===================== 【新增：批量插入成员】 =====================
    @Insert({
            "<script>",
            "INSERT INTO team_member(team_id, member_id, status) VALUES ",
            "<foreach collection='list' item='item' separator=','>",
            "(#{item.teamId}, #{item.memberId}, #{item.status})",
            "</foreach>",
            "</script>"
    })
    int batchInsert(@Param("list") List<TeamMember> list);
    // ===============================================================

    @Delete("DELETE FROM team_member WHERE team_id=#{teamId}")
    void deleteByTeamId(Long teamId);

    @Select("SELECT m.* FROM member m " +
            "INNER JOIN team_member tm ON m.id = tm.member_id " +
            "WHERE tm.team_id = #{teamId} AND tm.status = '正常'")
    List<Map<String, Object>> getMembersByTeamId(Long teamId);

    @Select("SELECT u.id, u.name " +
            "FROM team_member tm " +
            "LEFT JOIN user u ON tm.member_id = u.id " +
            "WHERE tm.team_id = #{teamId}")
    List<Map<String, Object>> selectMembersByTeamId(Long teamId);

}