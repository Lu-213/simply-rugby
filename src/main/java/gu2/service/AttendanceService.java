package gu2.service;

import gu2.entity.Attendance;
import gu2.vo.AttendanceVO;

import java.util.List;

/**
 * 出勤Service接口
 */
public interface AttendanceService {
    boolean addAttendance(Attendance attendance);

    boolean updateAttendance(Attendance attendance);

    boolean deleteAttendance(Long id);

    Attendance getAttendanceById(Long id);

    List<Attendance> getAttendancesByScheduleId(Long scheduleId);

    List<Attendance> getAttendancesByMemberId(Long memberId);

    List<Attendance> getAbsentMembers(Long scheduleId);

    boolean updateAttendanceStatus(Long id, String status, String remark);

    List<AttendanceVO> getByScheduleIdWithName(Long scheduleId);
}