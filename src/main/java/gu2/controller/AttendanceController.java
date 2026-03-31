package gu2.controller;

import gu2.common.Result;
import gu2.entity.Attendance;
import gu2.service.AttendanceService;
import gu2.vo.AttendanceVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 出勤控制器
 */
@RestController
@RequestMapping("/attendance")
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    @PostMapping("/add")
    public String addAttendance(@RequestBody Attendance attendance) {
        boolean result = attendanceService.addAttendance(attendance);
        return result ? "新增出勤记录成功" : "新增出勤记录失败";
    }

    @PutMapping("/update")
    public String updateAttendance(@RequestBody Attendance attendance) {
        boolean result = attendanceService.updateAttendance(attendance);
        return result ? "修改出勤记录成功" : "修改出勤记录失败";
    }

    @DeleteMapping("/delete/{id}")
    public String deleteAttendance(@PathVariable Long id) {
        boolean result = attendanceService.deleteAttendance(id);
        return result ? "删除出勤记录成功" : "删除出勤记录失败";
    }

    @GetMapping("/get/{id}")
    public Attendance getAttendanceById(@PathVariable Long id) {
        return attendanceService.getAttendanceById(id);
    }

    @GetMapping("/listByMember/{memberId}")
    public List<Attendance> getAttendancesByMemberId(@PathVariable Long memberId) {
        return attendanceService.getAttendancesByMemberId(memberId);
    }

    @GetMapping("/absent/{scheduleId}")
    public List<Attendance> getAbsentMembers(@PathVariable Long scheduleId) {
        return attendanceService.getAbsentMembers(scheduleId);
    }

    @PutMapping("/updateStatus/{id}/{status}/{remark}")
    public Result<String> updateAttendanceStatus(
            @PathVariable Long id,
            @PathVariable String status,
            @PathVariable String remark) {
        boolean result = attendanceService.updateAttendanceStatus(id, status, remark);
        return result ? Result.success("更新成功") : Result.failed("更新失败");
    }

    // 保留这个带姓名的 VO 接口（返回 Result 统一格式）
    @GetMapping("/listBySchedule/{scheduleId}")
    public Result listBySchedule(@PathVariable Long scheduleId) {
        List<AttendanceVO> list = attendanceService.getByScheduleIdWithName(scheduleId);
        return Result.success(list);
    }
}