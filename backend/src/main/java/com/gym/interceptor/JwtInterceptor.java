package com.gym.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gym.dto.Result;
import com.gym.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.PrintWriter;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = request.getHeader("Authorization");
        if (token == null || token.isEmpty()) {
            writeError(response, 401, "未登录，请先登录");
            return false;
        }

        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        if (!jwtUtil.validateToken(token)) {
            writeError(response, 401, "Token 无效或已过期，请重新登录");
            return false;
        }

        String role = jwtUtil.getRole(token);
        String requestPath = request.getRequestURI();

        if (requestPath.startsWith("/api/admin/") && !"ADMIN".equals(role)) {
            writeError(response, 403, "无管理员权限");
            return false;
        }

        if (requestPath.startsWith("/api/member/") && !"MEMBER".equals(role)) {
            writeError(response, 403, "无会员权限");
            return false;
        }

        request.setAttribute("userId", jwtUtil.getUserId(token));
        request.setAttribute("role", role);
        return true;
    }

    private void writeError(HttpServletResponse response, int code, String msg) throws Exception {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(200);
        PrintWriter writer = response.getWriter();
        writer.write(new ObjectMapper().writeValueAsString(Result.fail(code, msg)));
        writer.flush();
    }
}
