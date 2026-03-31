package gu2.controller;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import gu2.common.BaseContext;
import gu2.common.Result;
import gu2.entity.Member;
import gu2.entity.User;
import gu2.service.MemberService;
import gu2.service.UserService;
import gu2.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户控制器 - 最终修复版（恢复密保+适配加密+修复Token解析 + 登录兜底创建Member）
 */
@Slf4j
@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserService userService;

    @Autowired
    private MemberService memberService;

    @GetMapping("/listByRole")
    public Result<List<User>> listByRole(@RequestParam String role) {
        try {
            // 参数校验
            if (role == null || role.trim().isEmpty()) {
                return Result.failed("角色参数不能为空");
            }

            // 调用service层方法查询（如果service没有该方法，先添加）
            List<User> userList = userService.listByRole(role.trim());
            return Result.success(userList);
        } catch (Exception e) {
            log.error("根据角色{}查询用户失败", role, e);
            return Result.failed("查询失败：" + e.getMessage());
        }
    }

    // 登录接口（适配加密密码+正确生成JWT Token+兜底创建Member）
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginDTO loginDTO) {
        // 1. 入参非空校验
        if (loginDTO == null || loginDTO.getEmail() == null || loginDTO.getPassword() == null) {
            return Result.failed("邮箱和密码不能为空");
        }

        try {
            // 2. 根据邮箱查询用户
            User dbUser = userService.getByEmail(loginDTO.getEmail());
            if (dbUser == null) {
                log.warn("登录失败：邮箱{}不存在", loginDTO.getEmail());
                return Result.failed("用户不存在");
            }

            // 3. 类型转换
            User loginUser = new User();
            loginUser.setEmail(loginDTO.getEmail());
            loginUser.setPassword(loginDTO.getPassword());

            // 4. 验证密码
            String loginResult = userService.login(loginUser);
            if ("1".equals(loginResult)) {
                return Result.failed("用户不存在");
            }
            if ("2".equals(loginResult)) {
                log.warn("登录失败：邮箱{}密码错误", loginDTO.getEmail());
                return Result.failed("密码错误");
            }

            // 5. 生成Token
            Map<String, Object> claims = new HashMap<>();
            claims.put("userId", dbUser.getId());
            claims.put("role", dbUser.getRole());
            String token = JwtUtil.createJWT(claims);

            // 6. 存储userId
            BaseContext.setUserIdThreadLocal(dbUser.getId());

            // 登录接口中「查询/创建Member」部分的优化代码
// ========== 优化核心逻辑：查询memberId + 兜底创建（增强异常处理） ==========
            Long memberId = null;
            Member member = null;
            try {
                // 先判断MemberService是否注入成功（避免空指针）
                if (memberService == null) {
                    log.error("MemberService未注入，无法查询队员信息");
                    memberId = -1L; // 兜底值，不阻断登录
                } else {
                    member = memberService.getMemberByUserId(dbUser.getId());
                    if (member != null) {
                        memberId = member.getId();
                        log.info("用户{}绑定的队员ID：{}", loginDTO.getEmail(), memberId);
                    } else {
                        log.warn("用户{}未绑定队员信息，自动创建兜底记录", loginDTO.getEmail());
                        // 兜底：自动创建Member记录（增加字段非空校验）
                        Member newMember = new Member();
                        newMember.setUserId(dbUser.getId());
                        newMember.setName(dbUser.getName() == null ? "默认用户名" : dbUser.getName());
                        newMember.setGender("未知");
                        newMember.setAge(0);
                        newMember.setPaymentStatus("UNPAID");
                        // 捕获保存Member的异常，不阻断登录
                        try {
                            memberService.save(newMember);
                            memberId = newMember.getId();
                            member = newMember;
                            log.info("为用户{}自动创建队员记录，memberId：{}", loginDTO.getEmail(), memberId);
                        } catch (Exception e2) {
                            log.error("创建兜底Member记录失败", e2);
                            // 即使创建失败，也不阻断登录，memberId设为-1
                            memberId = -1L;
                        }
                    }
                }
            } catch (Exception e) {
                log.error("查询用户{}关联队员失败", loginDTO.getEmail(), e);
                // 不再直接返回失败，而是兜底返回登录成功（memberId设为-1）
                memberId = -1L;
            }

            // 7. 重构返回数据
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("token", token);
            resultMap.put("user", dbUser);
            resultMap.put("memberId", memberId);
            resultMap.put("member", member);

            log.info("用户{}登录成功，memberId：{}", loginDTO.getEmail(), memberId);
            return Result.success(resultMap);

        } catch (Exception e) {
            log.error("用户{}登录异常", loginDTO.getEmail(), e);
            return Result.failed("登录失败：" + e.getMessage());
        }
    }

    // 以下所有方法均保持不变 ↓
    @PostMapping("/register")
    public Result<Void> register(@RequestBody RegisterDTO registerDTO) {
        if (registerDTO == null) {
            return Result.failed("注册信息不能为空");
        }
        if (registerDTO.getEmail() == null || registerDTO.getEmail().isEmpty()) {
            return Result.failed("邮箱不能为空");
        }
        if (registerDTO.getPassword() == null || registerDTO.getPassword().isEmpty()) {
            return Result.failed("密码不能为空");
        }
        if (registerDTO.getUsername() == null || registerDTO.getUsername().isEmpty()) {
            return Result.failed("用户名不能为空");
        }
        if (registerDTO.getSecretAnswer() == null || registerDTO.getSecretAnswer().isEmpty()) {
            return Result.failed("密保答案不能为空");
        }

        try {
            User user = new User();
            user.setEmail(registerDTO.getEmail());
            user.setPassword(registerDTO.getPassword());
            user.setName(registerDTO.getUsername());
            user.setRole(registerDTO.getRole() == null || registerDTO.getRole().isEmpty()
                    ? "NON_PLAYER" : registerDTO.getRole());
            user.setSecretAnswer(registerDTO.getSecretAnswer());

            log.info("用户注册请求：{}", user);
            Integer result = userService.register(user);

            if (result == 0) {
                return Result.success();
            } else if (result == 1) {
                return Result.failed("邮箱已存在");
            } else {
                return Result.failed("注册失败");
            }
        } catch (Exception e) {
            log.error("用户注册失败", e);
            return Result.failed("注册失败：" + e.getMessage());
        }
    }

    @GetMapping("/getUser")
    public Result<User> getUser(
            @RequestHeader(value = "Token", required = false) String token,
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        try {
            Long userId = null;
            String realToken = null;
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                realToken = authHeader.substring(7);
            } else if (token != null) {
                realToken = token;
            }

            if (realToken != null) {
                Jws<Claims> claimsJws = JwtUtil.parseJWT(realToken);
                Object userIdObj = claimsJws.getBody().get("userId");
                if (userIdObj != null) {
                    userId = Long.parseLong(userIdObj.toString());
                }
            }

            if (userId == null) {
                userId = BaseContext.getUserIdThreadLocal();
            }

            if (userId == null) {
                return Result.failed("你尚未登录或登录已过期，请先登录");
            }

            User user = userService.getById(userId);
            return Result.success(user);
        } catch (Exception e) {
            log.error("获取用户信息失败", e);
            return Result.failed("获取用户信息失败：" + e.getMessage());
        }
    }

    @PutMapping("/adjustRole")
    public Result<Void> adjustRole(@RequestBody RoleAdjustDTO dto) {
        if (dto == null || dto.getUserId() == null || dto.getRole() == null) {
            return Result.failed("用户ID和角色不能为空");
        }
        try {
            userService.updateRole(dto.getUserId(), dto.getRole());
            return Result.success();
        } catch (Exception e) {
            log.error("调整用户角色失败", e);
            return Result.failed("调整角色失败：" + e.getMessage());
        }
    }

    @GetMapping("/listAll")
    public Result<List<UserVO>> listAllUsers() {
        try {
            return Result.success(userService.listAllUsers());
        } catch (Exception e) {
            log.error("查询所有用户失败", e);
            return Result.failed("查询用户失败：" + e.getMessage());
        }
    }

    @GetMapping("/checkEmail")
    public Result<String> checkEmail(String email) {
        if (email == null || email.isEmpty()) {
            return Result.failed("邮箱不能为空");
        }
        try {
            return Result.success(userService.checkEmail(email));
        } catch (Exception e) {
            log.error("校验邮箱失败", e);
            return Result.failed("校验邮箱失败：" + e.getMessage());
        }
    }

    @GetMapping("/getUserIdByEmail")
    public Result<Long> getUserIdByEmail(String email) {
        if (email == null || email.isEmpty()) {
            return Result.failed("邮箱不能为空");
        }
        try {
            return Result.success(userService.getUserIdByEmail(email));
        } catch (Exception e) {
            log.error("获取用户ID失败", e);
            return Result.failed("获取用户ID失败：" + e.getMessage());
        }
    }

    @GetMapping("/verifySecretByEmail")
    public Result<String> verifySecretByEmail(String email, String secretAnswer) {
        if (email == null || email.isEmpty() || secretAnswer == null || secretAnswer.isEmpty()) {
            return Result.failed("邮箱和密保答案不能为空");
        }
        try {
            return Result.success(userService.verifySecretByEmail(email, secretAnswer));
        } catch (Exception e) {
            log.error("验证密保失败", e);
            return Result.failed("验证密保失败：" + e.getMessage());
        }
    }

    @PostMapping("/resetPassword")
    public Result<Integer> resetPassword(@RequestBody ResetPasswordDTO dto) {
        if (dto == null || dto.getEmail() == null || dto.getNewPassword() == null) {
            return Result.failed("邮箱和新密码不能为空");
        }
        try {
            return Result.success(userService.resetPassword(dto.getEmail(), dto.getNewPassword()));
        } catch (Exception e) {
            log.error("重置密码失败", e);
            return Result.failed("重置密码失败：" + e.getMessage());
        }
    }

    @PutMapping("/update/email")
    public Result<?> updateUserEmail(
            @RequestHeader(value = "Token", required = false) String token,
            @RequestParam String newEmail
    ) {
        try {
            // 1. 解析Token获取用户ID
            Long userId = null;
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            if (token != null) {
                Jws<Claims> claimsJws = JwtUtil.parseJWT(token);
                userId = Long.parseLong(claimsJws.getBody().get("userId").toString());
            }
            if (userId == null) {
                return Result.failed("未获取到用户信息，请先登录");
            }

            // 2. 更新用户邮箱
            boolean updateUserSuccess = userService.updateEmailById(userId, newEmail);
            if (!updateUserSuccess) {
                return Result.failed("用户邮箱更新失败");
            }

            // 3. 同步更新Member的email
            Member member = memberService.getMemberByUserId(userId);
            if (member != null) {
                LambdaUpdateWrapper<Member> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.eq(Member::getId, member.getId())
                        .set(Member::getEmail, newEmail);
                memberService.update(updateWrapper);
                log.info("用户ID{}的邮箱更新为{}，同步更新队员ID{}的邮箱", userId, newEmail, member.getId());
            } else {
                log.warn("用户ID{}未关联队员记录，跳过邮箱同步", userId);
            }

            return Result.success("邮箱更新成功");
        } catch (Exception e) {
            log.error("更新用户邮箱失败", e);
            return Result.failed("更新失败：" + e.getMessage());
        }
    }

    @Data
    public static class LoginDTO {
        private String email;
        private String password;
    }

    @Data
    public static class RegisterDTO {
        private String username;
        private String email;
        private String password;
        private String role;
        private String phone;
        private String secretAnswer;
    }

    @Data
    public static class RoleAdjustDTO {
        private Long userId;
        private String role;
    }

    @Data
    public static class ResetPasswordDTO {
        private String email;
        private String newPassword;
    }

    @Data
    public static class UserVO {
        private Long id;
        private String username;
        private String role;
        private String roleName;
        private String phone;
    }
}