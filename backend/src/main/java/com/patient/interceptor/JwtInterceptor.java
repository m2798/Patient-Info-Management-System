package com.patient.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.patient.annotation.RequireRole;
import com.patient.common.Result;
import com.patient.util.JwtUtil;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.List;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Resource
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            writeError(response, 401, "未登录或Token无效");
            return false;
        }
        token = token.substring(7);

        if (jwtUtil.isExpired(token)) {
            writeError(response, 401, "Token已过期，请重新登录");
            return false;
        }

        String userId = jwtUtil.getUserId(token);
        String role = jwtUtil.getRole(token);
        request.setAttribute("userId", userId);
        request.setAttribute("role", role);

        if (handler instanceof HandlerMethod) {
            HandlerMethod hm = (HandlerMethod) handler;
            RequireRole annotation = hm.getMethodAnnotation(RequireRole.class);
            if (annotation == null) {
                annotation = hm.getBeanType().getAnnotation(RequireRole.class);
            }
            if (annotation != null) {
                List<String> allowedRoles = Arrays.asList(annotation.value());
                if (!allowedRoles.contains(role)) {
                    writeError(response, 403, "权限不足，请联系管理员开通角色");
                    return false;
                }
            }
        }

        return true;
    }

    private void writeError(HttpServletResponse response, int code, String message) throws Exception {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(200);
        response.getWriter().write(new ObjectMapper().writeValueAsString(Result.fail(code, message)));
    }
}
