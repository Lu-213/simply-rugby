package gu2.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import gu2.controller.UserController;
import gu2.entity.Member;
import gu2.entity.User;
import gu2.mapper.UserMapper;
import gu2.service.MemberService;
import gu2.service.UserService;
import gu2.utils.EncryptUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Service实现类 - 恢复加密+密保+登录逻辑 + 注册同步创建Member
 */
@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    // 新增：注入MemberService
    @Autowired
    @Lazy
    private MemberService memberService;

    @Override
    public List<User> listByRole(String role) {
        // 1. 构建查询条件（MyBatis-Plus方式）
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        // 精确匹配角色（如果需要模糊匹配，改用like）
        queryWrapper.eq(User::getRole, role);
        // 可选：按用户名排序
        queryWrapper.orderByAsc(User::getName);

        // 2. 调用父类方法查询（ServiceImpl已封装selectList）
        return this.baseMapper.selectList(queryWrapper);
    }

    // 核心：根据邮箱查询用户
    @Override
    public User getByEmail(String email) {
        if (!StringUtils.hasText(email)) {
            log.warn("根据邮箱查询用户失败：邮箱为空");
            return null;
        }
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getEmail, email);
        return this.getOne(queryWrapper);
    }

    @Override
    public boolean updateEmailById(Long userId, String email) {
        if (userId == null || !StringUtils.hasText(email)) {
            log.warn("更新邮箱失败：用户ID或邮箱为空");
            return false;
        }
        try {
            LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(User::getId, userId)
                    .set(User::getEmail, email);
            boolean success = this.update(updateWrapper);
            if (success) {
                log.info("用户ID:{}的邮箱已更新为:{}", userId, email);
            } else {
                log.warn("用户ID:{}的邮箱更新失败", userId);
            }
            return success;
        } catch (Exception e) {
            log.error("更新用户ID:{}的邮箱失败", userId, e);
            return false;
        }
    }

    // 恢复：注册方法（带MD5加密+密保校验 + 同步创建Member）
    @Override
    public Integer register(User user) {
        try {
            // 1. 入参校验（原有逻辑不变）
            if (user == null) {
                log.error("注册失败：用户信息为空");
                return 2; // 2=失败
            }
            if (!StringUtils.hasText(user.getEmail())) {
                log.error("注册失败：邮箱为空");
                return 2;
            }
            if (!StringUtils.hasText(user.getPassword())) {
                log.error("注册失败：密码为空");
                return 2;
            }
            if (!StringUtils.hasText(user.getName())) {
                log.error("注册失败：用户名为空");
                return 2;
            }
            if (!StringUtils.hasText(user.getSecretAnswer())) {
                log.error("注册失败：密保答案为空");
                return 2;
            }

            // 2. 检查邮箱是否已存在（原有逻辑不变）
            if (getByEmail(user.getEmail()) != null) {
                log.warn("注册失败：邮箱{}已存在", user.getEmail());
                return 1; // 1=邮箱已存在
            }

            // 3. 恢复MD5加密（原有逻辑不变）
            String salt = EncryptUtil.generateSalt();
            String encryptPwd = EncryptUtil.md5Encrypt(user.getPassword(), salt);
            user.setSalt(salt);
            user.setPassword(encryptPwd);

            // 4. 设置默认值（原有逻辑不变）
            if (!StringUtils.hasText(user.getRole())) {
                user.setRole("NON_PLAYER"); // 默认普通用户
            }

            // 5. 插入数据库（原有逻辑不变）
            boolean saveSuccess = this.save(user);
            if (saveSuccess) {
                log.info("用户{}注册成功，ID：{}", user.getEmail(), user.getId());

                // ========== 新增核心逻辑：同步创建Member记录 ==========
                try {
                    Member member = new Member();
                    member.setUserId(user.getId());
                    member.setName(user.getName());
                    member.setEmail(user.getEmail()); // 新增：同步邮箱
                    member.setGender("未知");
                    member.setAge(0);
                    member.setPaymentStatus("UNPAID");
                    memberService.save(member);
                    log.info("为用户{}（ID：{}）创建关联队员记录，memberId：{}",
                            user.getEmail(), user.getId(), member.getId());
                } catch (Exception e) {
                    log.error("为用户{}创建关联队员记录失败", user.getEmail(), e);
                }

                return 0;
            } else {
                log.error("注册失败：数据库插入失败");
                return 2;
            }
        } catch (Exception e) {
            log.error("用户注册异常", e);
            throw new RuntimeException("注册失败：" + e.getMessage());
        }
    }

    // 以下方法均保持不变 ↓
    @Override
    public String getRoleById(Long userId) {
        if (userId == null) {
            return null;
        }
        User user = this.getById(userId);
        return user != null ? user.getRole() : null;
    }

    @Override
    public void updateRole(Long userId, String role) {
        if (userId == null || !StringUtils.hasText(role)) {
            throw new IllegalArgumentException("用户ID或角色不能为空");
        }
        baseMapper.updateUserRole(userId, role);
        log.info("用户{}角色已更新为{}", userId, role);
    }

    @Override
    public List<UserController.UserVO> listAllUsers() {
        List<User> userList = this.list();
        List<UserController.UserVO> voList = new ArrayList<>();

        for (User user : userList) {
            UserController.UserVO vo = new UserController.UserVO();
            vo.setId(user.getId());
            vo.setUsername(user.getName());
            vo.setRole(user.getRole());
            vo.setRoleName(mapRoleToName(user.getRole()));
            voList.add(vo);
        }
        return voList;
    }

    @Override
    public Long getUserIdByToken(String token) {
        if (!StringUtils.hasText(token)) {
            return null;
        }
        try {
            Jws<Claims> claimsJws = gu2.utils.JwtUtil.parseJWT(token);
            Object userIdObj = claimsJws.getBody().get("userId");
            if (userIdObj == null) {
                log.warn("Token中未包含userId");
                return null;
            }
            return Long.parseLong(userIdObj.toString());
        } catch (Exception e) {
            log.error("解析Token失败", e);
            return null;
        }
    }

    @Override
    public String login(User user) {
        User dbUser = getByEmail(user.getEmail());
        if (dbUser == null) {
            return "1"; // 用户不存在
        }
        String encryptPwd = EncryptUtil.md5Encrypt(user.getPassword(), dbUser.getSalt());
        if (!encryptPwd.equals(dbUser.getPassword())) {
            return "2"; // 密码错误
        }
        return "success";
    }

    @Override
    public User getUser() {
        return null;
    }

    @Override
    public String checkEmail(String email) {
        return getByEmail(email) == null ? "1" : "0";
    }

    @Override
    public Long getUserIdByEmail(String email) {
        User user = getByEmail(email);
        return user != null ? user.getId() : null;
    }

    @Override
    public String verifySecretByEmail(String email, String secretAnswer) {
        User user = getByEmail(email);
        if (user == null) {
            return "1"; // 用户不存在
        }
        if (!secretAnswer.equals(user.getSecretAnswer())) {
            return "2"; // 答案错误
        }
        return "0"; // 验证成功
    }

    @Override
    public Integer resetPassword(String email, String newPassword) {
        User user = getByEmail(email);
        if (user == null) {
            return 1; // 用户不存在
        }
        String newEncryptPwd = EncryptUtil.md5Encrypt(newPassword, user.getSalt());
        user.setPassword(newEncryptPwd);
        LambdaQueryWrapper<User> updateWrapper = new LambdaQueryWrapper<>();
        updateWrapper.eq(User::getEmail, email);
        boolean updateSuccess = this.update(user, updateWrapper);
        return updateSuccess ? 0 : 2;
    }

    private String mapRoleToName(String roleCode) {
        return switch (roleCode) {
            case "ADMIN" -> "系统管理员";
            case "COACH" -> "教练";
            case "CHAIRMAN" -> "主席";
            case "MEMBER_ASSISTANT" -> "会员助理";
            case "FIXTURE_ASSISTANT" -> "赛程助理";
            case "SENIOR_PLAYER" -> "高级球员";
            case "JUNIOR_PLAYER" -> "青少年球员";
            case "NON_PLAYER" -> "非球员会员";
            default -> "未知角色";
        };
    }
}