package gu2.controller;

import gu2.common.Result;
import gu2.entity.Schedule;
import gu2.service.ScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 比赛日程控制器
 */
@RestController
@RequestMapping("/schedule")
public class ScheduleController {

    @Autowired
    private ScheduleService scheduleService;

    @PostMapping("/add")
    public Result addSchedule(@RequestBody Schedule schedule) {
        boolean result = scheduleService.addSchedule(schedule);
        return result ? Result.success("新增比赛成功") : Result.failed("新增比赛失败");
    }

    @PutMapping("/update")
    public Result updateSchedule(@RequestBody Schedule schedule) {
        boolean result = scheduleService.updateSchedule(schedule);
        return result ? Result.success("修改比赛成功") : Result.failed("修改比赛失败");
    }

    @GetMapping("/get/{id}")
    public Result<Schedule> getScheduleById(@PathVariable Long id) {
        Schedule schedule = scheduleService.getScheduleById(id);
        return schedule != null ? Result.success(schedule) : Result.failed("比赛不存在");
    }

    @GetMapping("/list")
    public Result<List<Schedule>> getAllSchedules() {
        return Result.success(scheduleService.getAllSchedules());
    }

    @GetMapping("/listByStatus/{status}")
    public Result<List<Schedule>> getSchedulesByStatus(@PathVariable String status) {
        return Result.success(scheduleService.getSchedulesByStatus(status));
    }
    @DeleteMapping("/delete/{id}")
    public Result<String> deleteSchedule(@PathVariable Long id) {
        boolean result = scheduleService.deleteSchedule(id);
        return result ? Result.success("删除比赛成功") : Result.failed("删除比赛失败");
    }

    @PutMapping("/cancel/{id}")
    public Result<String> cancelSchedule(@PathVariable Long id) {
        boolean result = scheduleService.cancelSchedule(id);
        return result ? Result.success("取消比赛成功") : Result.failed("取消比赛失败");
    }
}