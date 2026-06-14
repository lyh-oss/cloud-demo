package com.atwang.user.interceptor;

import com.atwang.user.annotation.PermissionConstants;
import com.atwang.user.annotation.RequiresPermission;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.lang.reflect.Method;

@Component
public class PermissionInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        Method method = handlerMethod.getMethod();
        Class<?> clazz = handlerMethod.getBeanType();

        RequiresPermission classPermission = clazz.getAnnotation(RequiresPermission.class);
        RequiresPermission methodPermission = method.getAnnotation(RequiresPermission.class);

        if (classPermission == null && methodPermission == null) {
            return true;
        }

        String role = (String) request.getAttribute("role");
        if (role == null) {
            sendUnauthorized(response, "未登录或Token无效");
            return false;
        }

        String[] userPermissions = getUserPermissions(role);

        RequiresPermission required = methodPermission != null ? methodPermission : classPermission;
        String[] requiredPermissions = required.value();
        String logical = required.logical();

        boolean hasPermission = checkPermission(userPermissions, requiredPermissions, logical);

        if (!hasPermission) {
            sendForbidden(response, "权限不足，需要权限: " + String.join(", ", requiredPermissions));
            return false;
        }

        return true;
    }

    private String[] getUserPermissions(String role) {
        for (String[] row : PermissionConstants.ROLE_PERMISSIONS) {
            if (row[0].equalsIgnoreCase(role)) {
                return row;
            }
        }
        if ("admin".equalsIgnoreCase(role)) {
            return new String[]{"admin", PermissionConstants.USER_VIEW, PermissionConstants.USER_EDIT, 
                               PermissionConstants.PRODUCT_VIEW, PermissionConstants.PRODUCT_EDIT,
                               PermissionConstants.ORDER_VIEW, PermissionConstants.DASHBOARD_VIEW};
        }
        return new String[]{};
    }

    private boolean checkPermission(String[] userPermissions, String[] required, String logical) {
        if ("OR".equalsIgnoreCase(logical)) {
            for (String r : required) {
                if (PermissionConstants.hasPermission(userPermissions, r)) {
                    return true;
                }
            }
            return false;
        } else {
            for (String r : required) {
                if (!PermissionConstants.hasPermission(userPermissions, r)) {
                    return false;
                }
            }
            return true;
        }
    }

    private void sendUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":401,\"message\":\"" + message + "\"}");
    }

    private void sendForbidden(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":403,\"message\":\"" + message + "\"}");
    }
}
