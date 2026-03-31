package gu2.controller;

import gu2.common.Result;
import gu2.entity.MemberTrainingRecord;
import gu2.mapper.MemberTrainingRecordMapper;
import gu2.service.MemberTrainingRecordService;
import gu2.vo.TrainingStatisticsVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/training")
public class MemberTrainingRecordController {

    @Autowired
    private MemberTrainingRecordService trainingRecordService;
    @Autowired
    private MemberTrainingRecordMapper memberTrainingRecordMapper;

    // 训练统计
    @GetMapping("/record/statistics")
    public Result<TrainingStatisticsVO> statistics(
            @RequestParam(required = false) String playerType,
            @RequestParam String month) {
        try {
            // 安全处理空值
            if (playerType == null || "null".equalsIgnoreCase(playerType) || playerType.isBlank()) {
                playerType = null;
            }
            // 安全解析月份
            YearMonth ym = YearMonth.parse(month);
            LocalDate start = ym.atDay(1);
            LocalDate end = ym.atEndOfMonth();

            // 调用统计（已做非空保护）
            TrainingStatisticsVO vo = trainingRecordService.statistics(playerType, start, end);

            // 防止返回 null
            if (vo == null) {
                vo = new TrainingStatisticsVO();
            }
            return Result.success(vo);
        } catch (DateTimeParseException e) {
            return Result.failed("月份格式错误，请使用 yyyy-MM");
        } catch (Exception e) {
            log.error("训练统计接口 500", e); // 关键：打印真实错误
            return Result.failed("服务器内部错误：" + e.getMessage());
        }
    }

    // ====================== 【修复】训练记录列表，解决 500 ======================
    @GetMapping("/record/list")
    public Result<List<MemberTrainingRecord>> getTrainingRecordList(
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) String month) {

        LocalDate startDate = null;
        LocalDate endDate = null;

        try {
            // 安全解析月份
            if (month != null && !month.isBlank()) {
                YearMonth ym = YearMonth.parse(month);
                startDate = ym.atDay(1);
                endDate = ym.atEndOfMonth();
            }

            // 处理 memberId 空值：若为空则查询所有队员记录
            List<MemberTrainingRecord> list;
            if (memberId == null) {
                list = memberTrainingRecordMapper.selectAllRecordsWithoutScore(startDate, endDate);
            } else {
                list = memberTrainingRecordMapper.selectRecordWithoutScore(memberId, startDate, endDate);
            }

            return Result.success(list);

        } catch (DateTimeParseException e) {
            log.error("月份格式解析错误", e);
            return Result.failed("月份格式错误，请使用 yyyy-MM");
        } catch (Exception e) {
            log.error("训练记录列表查询异常", e);
            return Result.failed("服务器查询失败，请稍后重试");
        }
    }

    // 按成员ID查记录
    @GetMapping("/record/listByMemberId/{memberId}")
    public Result<List<MemberTrainingRecord>> getRecordByMemberId(
            @PathVariable Long memberId,
            @RequestParam(required = false) String month) {

        try {
            if (memberId == null || memberId <= 0) {
                return Result.failed("队员ID无效");
            }

            LocalDate start = null;
            LocalDate end = null;
            if (month != null && !month.isEmpty()) {
                YearMonth ym = YearMonth.parse(month);
                start = ym.atDay(1);
                end = ym.atEndOfMonth();
            }

            List<MemberTrainingRecord> list = memberTrainingRecordMapper.selectRecordWithoutScore(
                    memberId, start, end);

            return Result.success(list);

        } catch (Exception e) {
            log.error("查询队员训练记录失败", e);
            return Result.failed("查询失败");
        }
    }
}