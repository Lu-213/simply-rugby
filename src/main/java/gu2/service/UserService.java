package gu2.service;

import com.baomidou.mybatisplus.extension.service.IService;
import gu2.controller.UserController;
import gu2.entity.User;

import java.util.List;

/**
 * Service接口，继承IService，适配MyBatis-Plus
 */
public interface UserService extends IService<User> {
    // 注册（返回值：0=成功，1=邮箱已存在，2=失败）
    Integer register(User user);

    // 登录（简化版，实际需返回Token）
    String login(User user);

    // 获取当前登录用户
    User getUser();

    // 检查邮箱是否存在（1=可用，0=已存在）
    String checkEmail(String email);

    // 根据邮箱获取用户ID
    Long getUserIdByEmail(String email);

    // 验证密保答案（0=成功，1=用户不存在，2=答案错误）
    String verifySecretByEmail(String email, String secretAnswer);

    // 重置密码（0=成功，1=用户不存在，2=失败）
    Integer resetPassword(String email, String newPassword);

    // 权限相关
    String getRoleById(Long userId);
    void updateRole(Long userId, String role);
    List<UserController.UserVO> listAllUsers();
    Long getUserIdByToken(String token);
    User getByEmail(String email);
    boolean updateEmailById(Long userId, String email);
    List<User> listByRole(String role);
}