package com.petcare.config;

import com.petcare.common.BizException;
import com.petcare.entity.Role;
import com.petcare.entity.UserAccount;
import com.petcare.repository.UserAccountRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Arrays;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String SESSION_USER_ID = "SESSION_USER_ID";

    private final UserAccountRepository userAccountRepository;

    public AuthInterceptor(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
        if (requireRole == null) {
            requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }
        if (requireRole == null) {
            return true;
        }

        Object userId = request.getSession().getAttribute(SESSION_USER_ID);
        if (!(userId instanceof Long id)) {
            throw new BizException("请先登录");
        }

        UserAccount user = userAccountRepository.findById(id)
                .orElseThrow(() -> new BizException("登录状态已失效"));

        boolean allowed = Arrays.stream(requireRole.value()).anyMatch(role -> role == user.getRole());
        if (!allowed) {
            throw new BizException("没有访问权限");
        }

        request.setAttribute("CURRENT_USER", user);
        return true;
    }

    public static UserAccount currentUser(HttpServletRequest request) {
        Object user = request.getAttribute("CURRENT_USER");
        if (user instanceof UserAccount account) {
            return account;
        }
        throw new BizException("当前用户不存在");
    }
}
