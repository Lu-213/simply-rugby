package gu2.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import gu2.common.Result;
import gu2.entity.MemberAbility;
import gu2.service.MemberAbilityService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@RestController
@RequestMapping("/member/ability")
public class MemberAbilityController {

    @Autowired
    private MemberAbilityService abilityService;

    // 1. 保存能力评估（真实写入数据库）
    @PostMapping("/save")
    public Result<Boolean> save(@RequestBody MemberAbility ability) {
        if (ability == null || ability.getMemberId() == null) {
            return Result.failed("参数错误：成员ID不能为空");
        }
        ability.setCreateTime(LocalDateTime.now());
        boolean ok = abilityService.save(ability);
        return ok ? Result.success(true) : Result.failed("保存失败");
    }

    // 2. 查询该成员所有历史评估（按时间倒序，真实从数据库查）
    @GetMapping("/history/{memberId}")
    public Result<List<MemberAbility>> history(@PathVariable Long memberId) {
        QueryWrapper<MemberAbility> wrapper = new QueryWrapper<>();
        wrapper.eq("member_id", memberId);
        wrapper.orderByDesc("create_time");
        List<MemberAbility> list = abilityService.list(wrapper);
        return Result.success(list);
    }

    // 3. 【真实】获取最新1条能力数据（用于单条雷达图）
    @GetMapping("/latest/{memberId}")
    public Result<MemberAbility> getLatest(@PathVariable Long memberId) {
        QueryWrapper<MemberAbility> wrapper = new QueryWrapper<>();
        wrapper.eq("member_id", memberId);
        wrapper.orderByDesc("create_time");
        wrapper.last("LIMIT 1");
        MemberAbility latest = abilityService.getOne(wrapper);
        if (latest == null) {
            return Result.failed("该成员暂无能力评估记录");
        }
        return Result.success(latest);
    }

    // 4. 【真实】获取最新1条的雷达图数据（前端直接用）
    @GetMapping("/radar/{memberId}")
    public Result<Map<String, Object>> getRadarData(@PathVariable Long memberId) {
        QueryWrapper<MemberAbility> wrapper = new QueryWrapper<>();
        wrapper.eq("member_id", memberId);
        wrapper.orderByDesc("create_time");
        wrapper.last("LIMIT 1");
        MemberAbility latest = abilityService.getOne(wrapper);
        if (latest == null) {
            return Result.failed("暂无能力评估数据");
        }

        Map<String, Object> radar = new HashMap<>();
        radar.put("labels", Arrays.asList("速度", "力量", "敏捷", "耐力", "技术"));
        radar.put("datasets", Collections.singletonList(
                Map.of(
                        "label", "最新能力",
                        "data", Arrays.asList(
                                latest.getSpeed(),
                                latest.getStrength(),
                                latest.getAgility(),
                                latest.getEndurance(),
                                latest.getSkill()
                        ),
                        "backgroundColor", "rgba(54, 162, 235, 0.2)",
                        "borderColor", "rgba(54, 162, 235, 1)",
                        "pointBackgroundColor", "rgba(54, 162, 235, 1)"
                )
        ));
        return Result.success(radar);
    }

    // 5. 【真实】获取最新2条能力数据（用于前后对比雷达图）
    @GetMapping("/radar/compare/{memberId}")
    public Result<Map<String, Object>> getRadarCompare(@PathVariable Long memberId) {
        QueryWrapper<MemberAbility> wrapper = new QueryWrapper<>();
        wrapper.eq("member_id", memberId);
        wrapper.orderByDesc("create_time");
        wrapper.last("LIMIT 2");
        List<MemberAbility> list = abilityService.list(wrapper);
        if (list.isEmpty()) {
            return Result.failed("暂无能力评估数据");
        }

        Map<String, Object> radar = new HashMap<>();
        radar.put("labels", Arrays.asList("速度", "力量", "敏捷", "耐力", "技术"));
        List<Map<String, Object>> datasets = new ArrayList<>();

        // 最新记录
        MemberAbility latest = list.get(0);
        datasets.add(Map.of(
                "label", "最新 (" + latest.getCreateTime().toLocalDate() + ")",
                "data", Arrays.asList(
                        latest.getSpeed(),
                        latest.getStrength(),
                        latest.getAgility(),
                        latest.getEndurance(),
                        latest.getSkill()
                ),
                "backgroundColor", "rgba(54, 162, 235, 0.2)",
                "borderColor", "rgba(54, 162, 235, 1)"
        ));

        // 上一条记录（如果有）
        if (list.size() >= 2) {
            MemberAbility prev = list.get(1);
            datasets.add(Map.of(
                    "label", "上一次 (" + prev.getCreateTime().toLocalDate() + ")",
                    "data", Arrays.asList(
                            prev.getSpeed(),
                            prev.getStrength(),
                            prev.getAgility(),
                            prev.getEndurance(),
                            prev.getSkill()
                    ),
                    "backgroundColor", "rgba(255, 99, 132, 0.2)",
                    "borderColor", "rgba(255, 99, 132, 1)"
            ));
        }

        radar.put("datasets", datasets);
        return Result.success(radar);
    }
}