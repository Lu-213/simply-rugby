package gu2.config;

import gu2.common.BaseContext;
import gu2.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.PrintWriter;

@Component
public class JwtInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 放行 OPTIONS 跨域预检请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        if ("/error".equals(request.getRequestURI())) {
            return true;
        }

        String authorization = request.getHeader("Authorization");
        String token = null;

        if (authorization != null && authorization.startsWith("Bearer ")) {
            token = authorization.substring(7);
        } else {
            token = request.getHeader("Token");
        }

        if (token == null || token.isEmpty()) {
            response.setContentType("application/json;charset=UTF-8");
            // 在这里声明 writer
            PrintWriter writer = response.getWriter();
            writer.write("{\"code\":401,\"msg\":\"请先登录，请求头中未携带token\"}");
            writer.close();
            response.setStatus(401);
            return false;
        }

        try {
            Jws<Claims> claims = JwtUtil.parseJWT(token);
            Long userId = Long.valueOf(claims.getPayload().get("userId").toString());
            BaseContext.setUserIdThreadLocal(userId);
            return true;
        } catch (Exception e) {
            response.setContentType("application/json;charset=UTF-8");
            response.setCharacterEncoding("UTF-8");
            PrintWriter writer = response.getWriter();
            // ✅ 修复：统一错误信息，避免特殊字符导致前端解析异常
            writer.write("{\"code\":401,\"msg\":\"登录已过期，请重新登录\"}");
            writer.flush();
            writer.close();
            response.setStatus(401);
            return false;
        }
    }
}