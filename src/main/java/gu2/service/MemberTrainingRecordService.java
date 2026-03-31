package gu2.service;

import com.baomidou.mybatisplus.extension.service.IService;
import gu2.entity.MemberTrainingRecord;
import gu2.vo.TrainingStatisticsVO;

import java.time.LocalDate;

public interface MemberTrainingRecordService extends IService<MemberTrainingRecord> {
    TrainingStatisticsVO statistics(String playerType, LocalDate startDate, LocalDate endDate);
}