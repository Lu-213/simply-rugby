package gu2.mapper;

import gu2.entity.Attendance;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 出勤Mapper接口
 */
@Mapper
public interface AttendanceMapper {
    @Insert("INSERT INTO rugby_attendance(schedule_id, member_id, attendance_status, remark) " +
            "VALUES(#{scheduleId}, #{memberId}, #{attendanceStatus}, #{remark})")
    int insert(Attendance attendance);

    @Update("UPDATE rugby_attendance SET attendance_status=#{attendanceStatus}, remark=#{remark} WHERE id=#{id}")
    int update(Attendance attendance);

    @Delete("DELETE FROM rugby_attendance WHERE id=#{id}")
    int delete(Long id);

    @Select("SELECT * FROM rugby_attendance WHERE id=#{id}")
    Attendance selectById(Long id);

    @Select("SELECT * FROM rugby_attendance WHERE schedule_id=#{scheduleId}")
    List<Attendance> selectByScheduleId(Long scheduleId);

    @Select("SELECT * FROM rugby_attendance WHERE member_id=#{memberId}")
    List<Attendance> selectByMemberId(Long memberId);

    @Select("SELECT * FROM rugby_attendance WHERE attendance_status=#{status}")
    List<Attendance> selectByAttendanceStatus(String status);
}