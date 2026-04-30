package com.petcare.service;

import com.petcare.common.BizException;
import com.petcare.config.AuthInterceptor;
import com.petcare.dto.AuthDtos;
import com.petcare.entity.Role;
import com.petcare.entity.UserAccount;
import com.petcare.repository.UserAccountRepository;
import com.petcare.vo.ViewObjects;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserAccountRepository userAccountRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final ViewMapper viewMapper;

    public AuthService(UserAccountRepository userAccountRepository, ViewMapper viewMapper) {
        this.userAccountRepository = userAccountRepository;
        this.viewMapper = viewMapper;
    }

    @Transactional
    public ViewObjects.UserView register(AuthDtos.RegisterRequest request) {
        userAccountRepository.findByUsername(request.username()).ifPresent(user -> {
            throw new BizException("用户名已存在");
        });
        userAccountRepository.findByPhone(request.phone()).ifPresent(user -> {
            throw new BizException("手机号已存在");
        });
        UserAccount user = UserAccount.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .displayName(request.displayName())
                .phone(request.phone())
                .email(request.email())
                .role(Role.CUSTOMER)
                .build();
        return viewMapper.toUserView(userAccountRepository.save(user));
    }

    public ViewObjects.UserView login(AuthDtos.LoginRequest request, HttpSession session) {
        UserAccount user = userAccountRepository.findByUsername(request.username())
                .orElseThrow(() -> new BizException("用户名或密码错误"));
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BizException("用户名或密码错误");
        }
        session.setAttribute(AuthInterceptor.SESSION_USER_ID, user.getId());
        return viewMapper.toUserView(user);
    }

    public void logout(HttpSession session) {
        session.invalidate();
    }

    public ViewObjects.UserView currentUser(HttpServletRequest request) {
        Long userId = (Long) request.getSession().getAttribute(AuthInterceptor.SESSION_USER_ID);
        if (userId == null) {
            throw new BizException("请先登录");
        }
        UserAccount user = userAccountRepository.findById(userId).orElseThrow(() -> new BizException("登录状态已失效"));
        return viewMapper.toUserView(user);
    }

    public BCryptPasswordEncoder passwordEncoder() {
        return passwordEncoder;
    }
}
