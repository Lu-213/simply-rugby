package gu2.service.impl;

import gu2.entity.Schedule;
import gu2.mapper.ScheduleMapper;
import gu2.service.ScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 比赛日程Service实现类
 */
@Service
public class ScheduleServiceImpl implements ScheduleService {

    @Autowired
    private ScheduleMapper scheduleMapper;

    @Override
    @Transactional
    public boolean addSchedule(Schedule schedule) {
        return scheduleMapper.insert(schedule) > 0;
    }

    @Override
    @Transactional
    public boolean updateSchedule(Schedule schedule) {
        return scheduleMapper.update(schedule) > 0;
    }

    @Override
    @Transactional
    public boolean deleteSchedule(Long id) {
        return scheduleMapper.delete(id) > 0;
    }

    @Override
    public Schedule getScheduleById(Long id) {
        return scheduleMapper.selectById(id);
    }

    @Override
    public List<Schedule> getAllSchedules() {
        return scheduleMapper.selectAll();
    }

    @Override
    public List<Schedule> getSchedulesByStatus(String status) {
        return scheduleMapper.selectByStatus(status);
    }

    @Override
    @Transactional
    public boolean cancelSchedule(Long id) {
        Schedule schedule = scheduleMapper.selectById(id);
        if (schedule == null) {
            return false;
        }
        schedule.setStatus("CANCELLED");
        return scheduleMapper.update(schedule) > 0;
    }
}