package gu2.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import gu2.entity.Member;
import gu2.mapper.MemberMapper;
import gu2.service.MemberService;
import gu2.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class MemberServiceImpl extends ServiceImpl<MemberMapper, Member> implements MemberService {

    @Autowired // 注入UserService
    private UserService userService;

    // 根据用户ID查询队员（核心实现）
    @Override
    public Member getMemberByUserId(Long userId) {
        LambdaQueryWrapper<Member> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Member::getUserId, userId); // 前提：Member表有userId字段
        return this.getOne(queryWrapper);
    }

    // 根据ID列表查询名称列表
    @Override
    public List<String> listNamesByIds(List<Long> memberIds) {
        if (memberIds == null || memberIds.isEmpty()) {
            return List.of();
        }
        LambdaQueryWrapper<Member> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(Member::getId, memberIds);
        return this.list(queryWrapper).stream()
                .map(Member::getName)
                .collect(Collectors.toList());
    }

    // 根据ID列表查询ID-名称映射
    @Override
    public Map<Long, String> getIdNameMap(List<Long> memberIds) {
        if (memberIds == null || memberIds.isEmpty()) {
            return new HashMap<>();
        }
        LambdaQueryWrapper<Member> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(Member::getId, memberIds);
        return this.list(queryWrapper).stream()
                .collect(Collectors.toMap(Member::getId, Member::getName));
    }

    // 查询可用球员
    @Override
    public List<Member> listAvailableMembers(List<Long> occupiedMemberIds) {
        LambdaQueryWrapper<Member> queryWrapper = new LambdaQueryWrapper<>();
        if (occupiedMemberIds != null && !occupiedMemberIds.isEmpty()) {
            queryWrapper.notIn(Member::getId, occupiedMemberIds);
        }
        return this.list(queryWrapper);
    }

    // 根据姓名模糊查询
    @Override
    public List<Member> listByNameLike(String name) {
        LambdaQueryWrapper<Member> queryWrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isEmpty()) {
            queryWrapper.like(Member::getName, name);
        }
        return this.list(queryWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean updateMemberEmail(Long memberId, String email) {
        if (memberId == null || !StringUtils.hasText(email)) {
            log.warn("更新队员邮箱失败：队员ID或邮箱为空");
            return false;
        }

        try {
            // 1. 查询队员信息（获取关联的userId）
            Member member = this.getById(memberId);
            if (member == null) {
                // 修复：使用字符串拼接或{}占位符（Slf4j支持）
                log.warn("更新队员邮箱失败：队员ID{}不存在", memberId);
                return false;
            }
            Long userId = member.getUserId();
            if (userId == null) {
                log.warn("更新队员邮箱失败：队员ID{}未关联用户", memberId);
                return false;
            }

            // 2. 更新队员邮箱
            LambdaUpdateWrapper<Member> memberUpdateWrapper = new LambdaUpdateWrapper<>();
            memberUpdateWrapper.eq(Member::getId, memberId)
                    .set(Member::getEmail, email);
            boolean updateMemberSuccess = this.update(memberUpdateWrapper);

            // 3. 同步更新用户邮箱
            boolean updateUserSuccess = userService.updateEmailById(userId, email);

            // 4. 校验更新结果
            if (updateMemberSuccess && updateUserSuccess) {
                log.info("队员ID{}（关联用户ID{}）的邮箱已同步更新为:{}", memberId, userId, email);
                return true;
            } else {
                log.error("队员ID{}邮箱更新失败：Member更新{}，User更新{}", memberId, updateMemberSuccess, updateUserSuccess);
                throw new RuntimeException("邮箱同步更新失败");
            }
        } catch (Exception e) {
            log.error("同步更新队员ID{}的邮箱失败", memberId, e);
            throw new RuntimeException("邮箱更新失败：" + e.getMessage());
        }
    }
    @Override
    public List<Member> selectNormalMembers(List<Long> occupiedMemberIds) {
        return baseMapper.selectNormalMembers(occupiedMemberIds);
    }
}