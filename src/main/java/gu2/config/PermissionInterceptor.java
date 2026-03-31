package gu2.config;

import gu2.common.BaseContext;
import gu2.common.RoleEnum;
import gu2.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class PermissionInterceptor implements HandlerInterceptor {

    @Autowired
    private UserService userService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        // 获取当前用户ID和角色
        Long userId = BaseContext.getUserIdThreadLocal();
        if (userId == null) {
            response.setStatus(401);
            return false;
        }

        String roleCode = userService.getRoleById(userId);
        RoleEnum role = RoleEnum.getByCode(roleCode);

        // 获取请求的权限码（从请求头或URL解析，此处简化为从URL提取）
        String requestUri = request.getRequestURI();
        String permission = getPermissionFromUri(requestUri);

        // 管理员拥有所有权限
        if (RoleEnum.ADMIN.equals(role)) {
            return true;
        }

        // 检查当前角色是否拥有该权限
        for (String perm : role.getPermissions()) {
            if (perm.equals(permission)) {
                return true;
            }
        }

        // 无权限
        response.setStatus(403);
        return false;
    }

    // 从URL解析权限码（需和RoleEnum中的权限码对应）
    private String getPermissionFromUri(String uri) {
        if (uri.contains("/member/adjust")) return "member-adjust";
        if (uri.contains("/member/pay")) return "member-payment";
        if (uri.contains("/training/plan")) return "training-plan";
        if (uri.contains("/training/radar")) return "training-radar";
        if (uri.contains("/schedule")) return "schedule-competition";
        if (uri.contains("/user/adjustRole")) return "user-role-adjust";
        return "";
    }
}