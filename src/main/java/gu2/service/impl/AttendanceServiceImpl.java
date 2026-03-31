package gu2.service.impl;

import gu2.entity.Attendance;
import gu2.entity.Member;
import gu2.mapper.AttendanceMapper;
import gu2.mapper.MemberMapper;
import gu2.service.AttendanceService;
import gu2.vo.AttendanceVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 出勤Service实现类
 */
@Service
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceMapper attendanceMapper;
    private final MemberMapper memberMapper;

    public AttendanceServiceImpl(AttendanceMapper attendanceMapper, MemberMapper memberMapper) {
        this.attendanceMapper = attendanceMapper;
        this.memberMapper = memberMapper;
    }

    @Override
    @Transactional
    public boolean addAttendance(Attendance attendance) {
        return attendanceMapper.insert(attendance) > 0;
    }

    @Override
    @Transactional
    public boolean updateAttendance(Attendance attendance) {
        return attendanceMapper.update(attendance) > 0;
    }

    @Override
    @Transactional
    public boolean deleteAttendance(Long id) {
        return attendanceMapper.delete(id) > 0;
    }

    @Override
    public Attendance getAttendanceById(Long id) {
        return attendanceMapper.selectById(id);
    }

    @Override
    public List<Attendance> getAttendancesByScheduleId(Long scheduleId) {
        return attendanceMapper.selectByScheduleId(scheduleId);
    }

    @Override
    public List<Attendance> getAttendancesByMemberId(Long memberId) {
        return attendanceMapper.selectByMemberId(memberId);
    }

    @Override
    public List<Attendance> getAbsentMembers(Long scheduleId) {
        List<Attendance> list = attendanceMapper.selectByScheduleId(scheduleId);
        return list.stream().filter(a -> "ABSENT".equals(a.getAttendanceStatus())).toList();
    }

    @Override
    @Transactional
    public boolean updateAttendanceStatus(Long id, String status, String remark) {
        Attendance attendance = attendanceMapper.selectById(id);
        if (attendance == null) {
            return false;
        }
        attendance.setAttendanceStatus(status);
        attendance.setRemark(remark);
        return attendanceMapper.update(attendance) > 0;
    }

    @Override
    public List<AttendanceVO> getByScheduleIdWithName(Long scheduleId) {
        List<Attendance> list = attendanceMapper.selectByScheduleId(scheduleId);
        return list.stream().map(att -> {
            AttendanceVO vo = new AttendanceVO();
            vo.setId(att.getId());
            vo.setMemberId(att.getMemberId());
            vo.setAttendanceStatus(att.getAttendanceStatus());
            vo.setRemark(att.getRemark());

            // 查队员姓名
            Member m = memberMapper.selectById(att.getMemberId());
            vo.setMemberName(m != null ? m.getName() : "未知");
            return vo;
        }).collect(Collectors.toList());
    }
}