package gu2.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import gu2.entity.TrainingPlan;
import gu2.mapper.TrainingPlanMapper;
import gu2.service.TrainingPlanService;
import org.springframework.stereotype.Service;

@Service
public class TrainingPlanServiceImpl extends ServiceImpl<TrainingPlanMapper, TrainingPlan> implements TrainingPlanService {

}