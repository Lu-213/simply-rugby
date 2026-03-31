package gu2.service;

import gu2.entity.Schedule;

import java.util.List;

/**
 * 比赛日程Service接口
 */
public interface ScheduleService {
    boolean addSchedule(Schedule schedule);

    boolean updateSchedule(Schedule schedule);

    boolean deleteSchedule(Long id);

    Schedule getScheduleById(Long id);

    List<Schedule> getAllSchedules();

    List<Schedule> getSchedulesByStatus(String status);

    boolean cancelSchedule(Long id);
}