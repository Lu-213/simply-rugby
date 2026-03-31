package gu2.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import gu2.common.Result;
import gu2.common.ResultCode;
import gu2.entity.*;
import gu2.mapper.UserMapper;
import gu2.service.TrainingPlanService;
import gu2.service.MemberTrainingRecordService;
import gu2.service.TrainingPlanMemberService;
import gu2.service.MemberService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/training")
public class TrainingPlanController {
    @Autowired
    private TrainingPlanService trainingService;

    @Autowired
    private MemberTrainingRecordService trainingRecordService;

    @Autowired
    private TrainingPlanMemberService planMemberService;

    @Autowired
    private MemberService memberService;

    @Autowired
    private TrainingPlanMemberService trainingPlanMemberService;

    @Autowired
    private UserMapper userMapper;

    // ========== 训练计划列表接口 ==========
    @GetMapping("/list")
    public Result<List<Map<String, Object>>> getTrainingList() {
        try {
            List<TrainingPlan> planList = trainingService.list();
            List<Map<String, Object>> resultList = new ArrayList<>();

            for (TrainingPlan plan : planList) {
                Map<String, Object> planMap = new HashMap<>();
                planMap.put("id", plan.getId());
                planMap.put("planName", plan.getPlanName());
                planMap.put("trainingDate", plan.getTrainingDate());
                planMap.put("hours", plan.getHours());
                planMap.put("content", plan.getContent());

                planMap.put("coach", plan.getCoach() == null ? "-" : plan.getCoach());
                String statusText = plan.getStatus() == 0 ? "未完成" : "已完成";
                planMap.put("status", plan.getStatus());
                planMap.put("statusText", statusText);

                try {
                    List<Long> memberIds = planMemberService.getMemberIdsByPlanId(plan.getId());
                    planMap.put("memberIds", memberIds);
                    List<String> memberNames = memberService.listNamesByIds(memberIds);
                    planMap.put("memberNames", memberNames);
                    planMap.put("memberNameStr", memberNames.isEmpty() ? "-" : String.join("、", memberNames));
                } catch (Exception e) {
                    planMap.put("memberIds", new ArrayList<>());
                    planMap.put("memberNames", new ArrayList<>());
                    planMap.put("memberNameStr", "-");
                    log.warn("查询计划{}的球员失败：{}", plan.getId(), e.getMessage());
                }

                resultList.add(planMap);
            }

            return Result.success(resultList);
        } catch (Exception e) {
            log.error("查询训练计划列表失败", e);
            return Result.failed(ResultCode.SYSTEM_INNER_ERROR.getCode(), "查询训练计划列表失败：" + e.getMessage());
        }
    }

    /**
     * 编辑训练计划 + 智能更新球员
     */
    @PutMapping("/updateWithMembers/{id}")
    public Result<Boolean> updateTrainingWithMembers(
            @PathVariable Long id,
            @RequestBody Map<String, Object> params) {
        try {
            if (id == null || id <= 0) return Result.failed("ID无效");
            TrainingPlan plan = trainingService.getById(id);
            if (plan == null) return Result.failed("训练计划不存在");

            String planName = (String) params.get("planName");
            String trainingDate = (String) params.get("trainingDate");
            Double hours = Double.parseDouble(String.valueOf(params.get("hours")));
            String content = (String) params.get("content");
            String coach = (String) params.get("coach");
            Integer status = (Integer) params.get("status");

            plan.setPlanName(planName);
            plan.setTrainingDate(LocalDate.parse(trainingDate));
            plan.setHours(hours);
            plan.setContent(content);
            plan.setCoach(coach);
            plan.setStatus(status);
            trainingService.updateById(plan);

            List<Long> newMemberIds = new ArrayList<>();
            Object memberIdsObj = params.get("memberIds");
            if (memberIdsObj != null && memberIdsObj instanceof List<?>) {
                List<?> tempList = (List<?>) memberIdsObj;
                for (Object obj : tempList) {
                    if (obj != null) {
                        newMemberIds.add(Long.valueOf(obj.toString()));
                    }
                }
            }

            List<Long> oldMemberIds = planMemberService.getMemberIdsByPlanId(id);

            for (Long oldId : oldMemberIds) {
                if (!newMemberIds.contains(oldId)) {
                    planMemberService.remove(
                            new QueryWrapper<TrainingPlanMember>()
                                    .eq("plan_id", id)
                                    .eq("member_id", oldId)
                    );
                }
            }
            for (Long newId : newMemberIds) {
                if (!oldMemberIds.contains(newId)) {
                    TrainingPlanMember pm = new TrainingPlanMember();
                    pm.setPlanId(id);
                    pm.setMemberId(newId);
                    planMemberService.save(pm);
                }
            }

            return Result.success(true, "保存成功！");
        } catch (Exception e) {
            log.error("编辑训练计划（带球员）失败", e);
            return Result.failed("保存失败：" + e.getMessage());
        }
    }

    // 可用球员接
    @GetMapping("/availableMembers")
    public Result<List<Member>> getAvailableMembers(@RequestParam(required = false) Long excludePlanId) {
        try {
            // 1. 先从user表查询球员角色的用户ID
            List<Long> playerUserIds = userMapper.selectList(Wrappers.<User>lambdaQuery()
                            .in(User::getRole, "JUNIOR_PLAYER", "SENIOR_PLAYER"))
                    .stream().map(User::getId).collect(Collectors.toList());

            // 2. 根据user_id查询member
            List<Member> members = memberService.list(Wrappers.<Member>lambdaQuery()
                    .in(Member::getUserId, playerUserIds));

            return Result.success(members);
        } catch (Exception e) {
            log.error("查询可用球员失败", e);
            return Result.failed("查询可用球员失败");
        }
    }

    @GetMapping("/get/{id}")
    public Result<Map<String, Object>> getTrainingPlanById(@PathVariable Long id) {
        try {
            if (id == null || id <= 0) {
                return Result.failed(ResultCode.PARAM_IS_INVALID.getCode(), "训练计划ID无效");
            }
            TrainingPlan plan = trainingService.getById(id);
            if (plan == null) {
                return Result.failed(ResultCode.DATA_NOT_FOUND);
            }
            List<Long> memberIds = planMemberService.getMemberIdsByPlanId(id);

            Map<String, Object> result = new HashMap<>();
            result.put("plan", plan);
            result.put("memberIds", memberIds);

            return Result.success(result);
        } catch (Exception e) {
            log.error("查询训练计划详情失败, id:{}", id, e);
            return Result.failed(ResultCode.SYSTEM_INNER_ERROR.getCode(), "查询训练计划详情失败：" + e.getMessage());
        }
    }

    @PostMapping("/add")
    public Result<Boolean> addTraining(@RequestBody TrainingPlan plan) {
        try {
            if (plan == null) {
                return Result.failed(ResultCode.PARAM_IS_BLANK.getCode(), "训练计划参数不能为空");
            }
            if (plan.getPlanName() == null || plan.getPlanName().trim().isEmpty()) {
                return Result.failed(ResultCode.PARAM_IS_BLANK.getCode(), "计划名称不能为空");
            }
            if (plan.getTrainingDate() == null) {
                return Result.failed(ResultCode.PARAM_IS_BLANK.getCode(), "训练日期不能为空");
            }
            if (plan.getHours() == null || plan.getHours() <= 0) {
                return Result.failed(ResultCode.PARAM_IS_INVALID.getCode(), "训练时长必须大于0");
            }

            boolean success = trainingService.save(plan);
            if (success) {
                return Result.success(true, "新增训练计划成功");
            } else {
                return Result.failed(ResultCode.DB_ERROR.getCode(), "新增训练计划失败：数据库保存失败");
            }
        } catch (DateTimeParseException e) {
            log.error("训练日期格式错误", e);
            return Result.failed(ResultCode.PARAM_TYPE_ERROR.getCode(), "训练日期格式错误，请使用 yyyy-MM-dd 格式");
        } catch (Exception e) {
            log.error("新增训练计划失败", e);
            return Result.failed(ResultCode.DB_ERROR.getCode(), "新增训练计划失败：" + e.getMessage());
        }
    }

    @PutMapping("/update/{id}")
    public Result<Boolean> updateTraining(@PathVariable Long id, @RequestBody TrainingPlan plan) {
        try {
            if (id == null || id <= 0) {
                return Result.failed(ResultCode.PARAM_IS_INVALID.getCode(), "训练计划ID无效");
            }
            if (plan == null || !id.equals(plan.getId())) {
                return Result.failed(ResultCode.PARAM_IS_INVALID.getCode(), "参数ID不一致");
            }
            if (plan.getPlanName() == null || plan.getPlanName().trim().isEmpty()) {
                return Result.failed(ResultCode.PARAM_IS_BLANK.getCode(), "计划名称不能为空");
            }
            if (plan.getTrainingDate() == null) {
                return Result.failed(ResultCode.PARAM_IS_BLANK.getCode(), "训练日期不能为空");
            }

            if (trainingService.getById(id) == null) {
                return Result.failed(ResultCode.DATA_NOT_FOUND.getCode(), "训练计划不存在，无法修改");
            }

            boolean success = trainingService.updateById(plan);
            if (success) {
                return Result.success(true, "修改训练计划成功");
            } else {
                return Result.failed(ResultCode.DB_ERROR.getCode(), "修改训练计划失败：数据库更新失败");
            }
        } catch (Exception e) {
            log.error("修改训练计划失败, id:{}", id, e);
            return Result.failed(ResultCode.DB_ERROR.getCode(), "修改训练计划失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    public Result<Boolean> deleteTraining(@PathVariable Long id) {
        try {
            if (id == null || id <= 0) {
                return Result.failed(ResultCode.PARAM_IS_INVALID.getCode(), "训练计划ID无效");
            }

            if (trainingService.getById(id) == null) {
                return Result.failed(ResultCode.DATA_NOT_FOUND.getCode(), "训练计划不存在，无法删除");
            }

            QueryWrapper<TrainingPlanMember> wrapper = new QueryWrapper<>();
            wrapper.eq("plan_id", id);
            planMemberService.remove(wrapper);

            boolean success = trainingService.removeById(id);
            if (success) {
                return Result.success(true, "删除训练计划成功");
            } else {
                return Result.failed(ResultCode.DB_ERROR.getCode(), "删除训练计划失败：数据库删除失败");
            }
        } catch (Exception e) {
            log.error("删除训练计划失败, id:{}", id, e);
            return Result.failed(ResultCode.DB_ERROR.getCode(), "删除训练计划失败：" + e.getMessage());
        }
    }

    @PostMapping("/{planId}/bindMembers")
    public Result<Boolean> bindMembers(
            @PathVariable Long planId,
            @RequestBody List<Long> memberIds) {
        try {
            if (planId == null || planId <= 0) {
                return Result.failed(ResultCode.PARAM_IS_INVALID.getCode(), "训练计划ID无效");
            }
            if (memberIds == null || memberIds.isEmpty()) {
                return Result.failed(ResultCode.PARAM_IS_BLANK.getCode(), "球员ID列表不能为空");
            }
            boolean success = planMemberService.bindMembers(planId, memberIds);
            if (success) {
                return Result.success(true, "绑定球员成功");
            } else {
                return Result.failed(ResultCode.DB_ERROR.getCode(), "绑定球员失败");
            }
        } catch (Exception e) {
            log.error("绑定球员失败, planId:{}", planId, e);
            return Result.failed(ResultCode.SYSTEM_INNER_ERROR.getCode(), "绑定球员失败：" + e.getMessage());
        }
    }

    @PostMapping("/{planId}/unbindMembers")
    public Result<Boolean> unbindMembers(
            @PathVariable Long planId,
            @RequestBody(required = false) List<Long> memberIds) {
        try {
            if (planId == null || planId <= 0) {
                return Result.failed(ResultCode.PARAM_IS_INVALID.getCode(), "训练计划ID无效");
            }

            QueryWrapper<TrainingPlanMember> wrapper = new QueryWrapper<>();
            wrapper.eq("plan_id", planId);
            planMemberService.remove(wrapper);

            return Result.success(true, "解绑成功");
        } catch (Exception e) {
            log.error("解绑球员失败, planId:{}", planId, e);
            return Result.failed(ResultCode.SYSTEM_INNER_ERROR.getCode(), "解绑失败：" + e.getMessage());
        }
    }

    @GetMapping("/{planId}/members")
    public Result<List<Long>> getPlanMembers(@PathVariable Long planId) {
        try {
            if (planId == null || planId <= 0) {
                return Result.failed(ResultCode.PARAM_IS_INVALID.getCode(), "训练计划ID无效");
            }
            List<Long> memberIds = planMemberService.getMemberIdsByPlanId(planId);
            return Result.success(memberIds);
        } catch (Exception e) {
            log.error("查询训练计划球员失败, planId:{}", planId, e);
            return Result.failed(ResultCode.SYSTEM_INNER_ERROR.getCode(), "查询训练计划球员失败：" + e.getMessage());
        }
    }

    @GetMapping("/checkConflict")
    public Result<Boolean> checkMemberConflict(
            @RequestParam Long memberId,
            @RequestParam String trainingDate,
            @RequestParam(required = false) Long excludePlanId) {
        try {
            if (memberId == null || trainingDate == null || trainingDate.trim().isEmpty()) {
                return Result.failed(ResultCode.PARAM_IS_BLANK.getCode(), "球员ID和训练日期不能为空");
            }

            LocalDate targetDate = LocalDate.parse(trainingDate);

            QueryWrapper<TrainingPlanMember> tpMemberWrapper = new QueryWrapper<>();
            tpMemberWrapper.eq("member_id", memberId);
            List<TrainingPlanMember> tpMembers = planMemberService.list(tpMemberWrapper);
            if (tpMembers.isEmpty()) {
                return Result.success(false);
            }

            List<Long> relatedPlanIds = tpMembers.stream()
                    .map(TrainingPlanMember::getPlanId)
                    .filter(id -> id != null)
                    .collect(Collectors.toList());
            if (relatedPlanIds.isEmpty()) {
                return Result.success(false);
            }

            QueryWrapper<TrainingPlan> planWrapper = new QueryWrapper<>();
            planWrapper.in("id", relatedPlanIds)
                    .eq("training_date", targetDate)
                    .eq("status", 0);
            if (excludePlanId != null) {
                planWrapper.ne("id", excludePlanId);
            }
            List<TrainingPlan> conflictPlans = trainingService.list(planWrapper);

            boolean hasConflict = !conflictPlans.isEmpty();
            log.info("球员{}在{}的训练冲突：{}", memberId, targetDate, hasConflict);
            return Result.success(hasConflict);

        } catch (DateTimeParseException e) {
            return Result.failed(ResultCode.PARAM_TYPE_ERROR.getCode(), "日期格式错误，请使用yyyy-MM-dd");
        } catch (Exception e) {
            log.error("校验球员训练冲突失败", e);
            return Result.failed(ResultCode.SYSTEM_INNER_ERROR.getCode(), "校验冲突失败：" + e.getMessage());
        }
    }

    @GetMapping("/batchCheckConflict")
    public Result<Map<Long, Boolean>> batchCheckMemberConflict(
            @RequestParam List<Long> memberIds,
            @RequestParam String trainingDate,
            @RequestParam(required = false) Long excludePlanId) {
        try {
            Map<Long, Boolean> resultMap = new HashMap<>();
            if (memberIds == null || memberIds.isEmpty()) {
                return Result.success(resultMap);
            }
            LocalDate targetDate = LocalDate.parse(trainingDate);

            for (Long memberId : memberIds) {
                boolean conflict = checkConflictSingle(memberId, targetDate, excludePlanId);
                resultMap.put(memberId, conflict);
            }
            return Result.success(resultMap);
        } catch (Exception e) {
            log.error("批量校验球员冲突失败", e);
            return Result.failed(ResultCode.SYSTEM_INNER_ERROR.getCode(), "批量校验失败：" + e.getMessage());
        }
    }

    private boolean checkConflictSingle(Long memberId, LocalDate targetDate, Long excludePlanId) {
        QueryWrapper<TrainingPlanMember> tpMemberWrapper = new QueryWrapper<>();
        tpMemberWrapper.eq("member_id", memberId);
        List<TrainingPlanMember> tpMembers = planMemberService.list(tpMemberWrapper);
        if (tpMembers.isEmpty()) return false;

        List<Long> relatedPlanIds = tpMembers.stream()
                .map(TrainingPlanMember::getPlanId)
                .filter(id -> id != null)
                .collect(Collectors.toList());
        if (relatedPlanIds.isEmpty()) return false;

        QueryWrapper<TrainingPlan> planWrapper = new QueryWrapper<>();
        planWrapper.in("id", relatedPlanIds)
                .eq("training_date", targetDate)
                .eq("status", 0);
        if (excludePlanId != null) {
            planWrapper.ne("id", excludePlanId);
        }
        return !trainingService.list(planWrapper).isEmpty();
    }

    /**
     * 批量保存训练出勤记录（强制同步训练计划日期）
     */
    @PostMapping("/record/batchSaveAttendance")
    public Result<Boolean> batchSaveAttendance(@RequestBody List<MemberTrainingRecord> recordList) {
        try {
            if (recordList == null || recordList.isEmpty()) {
                return Result.failed("出勤数据不能为空");
            }

            for (MemberTrainingRecord record : recordList) {
                Long planId = record.getTrainingPlanId();
                if (planId == null) {
                    return Result.failed("训练计划ID不能为空");
                }

                // 从计划获取日期，强制覆盖，保证和计划一致
                TrainingPlan plan = trainingService.getById(planId);
                if (plan == null) {
                    return Result.failed("训练计划不存在，planId: " + planId);
                }

                // ✅ 核心：日期 100% 同步训练计划
                record.setTrainingDate(plan.getTrainingDate());
                record.setTrainingHours(plan.getHours());

                // 自动填充姓名
                if (record.getMemberId() != null) {
                    Member member = memberService.getById(record.getMemberId());
                    if (member != null) {
                        record.setMemberName(member.getName());
                    }
                }
            }

            boolean success = trainingRecordService.saveOrUpdateBatch(recordList);
            return Result.success(success);
        } catch (Exception e) {
            log.error("批量保存出勤记录失败", e);
            return Result.failed("保存失败：" + e.getMessage());
        }
    }
}