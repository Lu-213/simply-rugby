package gu2.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import gu2.dto.TrainingMemberDTO;
import gu2.entity.MemberTrainingRecord;
import gu2.mapper.MemberTrainingRecordMapper;
import gu2.service.MemberTrainingRecordService;
import gu2.vo.TrainingStatisticsVO;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class MemberTrainingRecordServiceImpl extends ServiceImpl<MemberTrainingRecordMapper, MemberTrainingRecord> implements MemberTrainingRecordService {

    private static final Logger log = LoggerFactory.getLogger(MemberTrainingRecordServiceImpl.class);
    private final MemberTrainingRecordMapper trainingRecordMapper;

    @Override
    public boolean saveBatch(Collection<MemberTrainingRecord> entityList, int batchSize) {
        return super.saveBatch(entityList, batchSize);
    }

    // ================= 修复：playerType 为 null 时不拼接条件 =================
    @Override
    public TrainingStatisticsVO statistics(String playerType, LocalDate startDate, LocalDate endDate) {
        List<Map<String, Object>> mapList;

        // ✅ 核心修复：区分有无角色条件，调用不同方法
        if (playerType == null || playerType.trim().isEmpty()) {
            mapList = trainingRecordMapper.selectStatisticsAll(startDate, endDate);
        } else {
            mapList = trainingRecordMapper.selectStatisticsByRole(playerType, startDate, endDate);
        }

        log.info("统计结果数量：{}", mapList.size());

        TrainingStatisticsVO vo = new TrainingStatisticsVO();

        if (mapList.isEmpty()) {
            vo.setTotalCount(0);
            vo.setMonthCount(0);
            vo.setAvgHours(0.0);
            vo.setUnfinishedCount(0);
            vo.setMemberData(Collections.emptyMap());
            vo.setMemberList(Collections.emptyList());
            return vo;
        }

        int totalCount = 0;
        BigDecimal totalHours = BigDecimal.ZERO;
        List<TrainingMemberDTO> memberList = new ArrayList<>();
        Map<Long, TrainingMemberDTO> memberMap = new HashMap<>();

        for (Map<String, Object> map : mapList) {
            Long memberId = ((Number) map.get("memberId")).longValue();
            String memberName = (String) map.get("memberName");
            Integer trainingCount = ((Number) map.get("trainingCount")).intValue();
            Double hours = ((Number) map.get("totalHours")).doubleValue();
            Double attendanceRate = ((Number) map.get("attendanceRate")).doubleValue();

            totalCount += trainingCount;
            totalHours = totalHours.add(BigDecimal.valueOf(hours));

            TrainingMemberDTO dto = new TrainingMemberDTO();
            dto.setMemberId(memberId);
            dto.setMemberName(memberName);
            dto.setTrainingCount(trainingCount);
            dto.setTotalHours(hours);
            dto.setAttendanceRate(attendanceRate);

            memberList.add(dto);
            memberMap.put(memberId, dto);
        }

        BigDecimal avgHours = totalHours.divide(BigDecimal.valueOf(mapList.size()), 1, RoundingMode.HALF_UP);

        vo.setTotalCount(totalCount);
        vo.setMonthCount(totalCount);
        vo.setAvgHours(avgHours.doubleValue());
        vo.setUnfinishedCount(0);
        vo.setMemberList(memberList);
        vo.setMemberData(memberMap);

        return vo;
    }
}