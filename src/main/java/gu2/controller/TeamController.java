package gu2.controller;

import cn.hutool.core.util.StrUtil;
import gu2.common.Result;
import gu2.entity.Team;
import gu2.service.TeamService;
import gu2.service.TeamMemberService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/team")
public class TeamController {

    @Autowired
    private TeamService teamService;
    @Autowired
    private TeamMemberService teamMemberService;

    // ===================== 【修复】新增队伍：彻底解决500 =====================
    @PostMapping("/add")
    public Result<?> addTeam(@RequestBody Team team) {
        try {
            // 【修复】校验 teamName 不是 name
            if (team.getTeamName() == null || team.getTeamName().trim().isEmpty()) {
                return Result.failed("队伍名称不能为空");
            }
            boolean result = teamService.addTeam(team);
            return result ? Result.success("新增队伍成功") : Result.failed("新增队伍失败");
        } catch (Exception e) {
            log.error("新增队伍异常", e);
            return Result.failed("服务器错误：" + e.getMessage());
        }
    }

    // ===================== 以下全部保持我之前给你的修复版 =====================
    @PutMapping("/update")
    public Result<?> updateTeam(@RequestBody Team team) {
        try {
            // 1. 基础校验
            if (team.getId() == null) {
                return Result.failed("队伍ID不能为空");
            }
            if (StrUtil.isBlank(team.getTeamName())) {
                return Result.failed("队伍名称不能为空");
            }
            // 2. 调用Service层（处理主表+中间表）
            boolean result = teamService.updateTeam(team);
            return result ? Result.success("修改队伍成功") : Result.failed("修改队伍失败");
        } catch (Exception e) {
            log.error("修改队伍异常", e);
            return Result.failed("服务器错误：" + e.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    public Result<?> deleteTeam(@PathVariable Long id) {
        try {
            boolean result = teamService.deleteTeam(id);
            return result ? Result.success("删除队伍成功") : Result.failed("删除队伍失败");
        } catch (Exception e) {
            log.error("删除队伍异常", e);
            return Result.failed("服务器错误：" + e.getMessage());
        }
    }

    @GetMapping("/get/{id}")
    public Result<Team> getTeamById(@PathVariable Long id) {
        Team team = teamService.getTeamById(id);
        return team != null ? Result.success(team) : Result.failed("队伍不存在");
    }

    @GetMapping("/list")
    public Result<List<Team>> getAllTeams() {
        return Result.success(teamService.getAllTeams());
    }

    @GetMapping("/listByStatus/{status}")
    public Result<List<Team>> getTeamsByStatus(@PathVariable String status) {
        return Result.success(teamService.getTeamsByStatus(status));
    }

    @PutMapping("/adjustMember/{teamId}/{memberId}/{operation}")
    public Result<?> adjustTeamMember(
            @PathVariable Long teamId,
            @PathVariable Long memberId,
            @PathVariable String operation
    ) {
        try {
            boolean result = teamService.adjustTeamMember(teamId, memberId, operation);
            return result ? Result.success("队员调整成功") : Result.failed("队员调整失败");
        } catch (Exception e) {
            log.error("调整队员异常", e);
            return Result.failed("服务器错误：" + e.getMessage());
        }
    }

    @GetMapping("/members/{teamId}")
    public Result<List<Map<String, Object>>> getMembersByTeamId(@PathVariable Long teamId) {
        return Result.success(teamMemberService.getMembersByTeamId(teamId));
    }

    @PutMapping("/removeMember/{teamId}/{memberId}")
    public Result<?> removeTeamMember(
            @PathVariable Long teamId,
            @PathVariable Long memberId
    ) {
        try {
            boolean result = teamMemberService.removeMemberFromTeam(teamId, memberId);
            return result ? Result.success("移出队员成功") : Result.failed("移出队员失败");
        } catch (Exception e) {
            log.error("移出队员异常", e);
            return Result.failed("服务器错误：" + e.getMessage());
        }
    }
}