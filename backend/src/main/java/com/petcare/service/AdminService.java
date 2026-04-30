package com.petcare.service;

import com.petcare.common.BizException;
import com.petcare.dto.AdminDtos;
import com.petcare.entity.Role;
import com.petcare.entity.UserAccount;
import com.petcare.repository.UserAccountRepository;
import java.util.List;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {

    private final UserAccountRepository userAccountRepository;
    private final ViewMapper viewMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AdminService(UserAccountRepository userAccountRepository, ViewMapper viewMapper) {
        this.userAccountRepository = userAccountRepository;
        this.viewMapper = viewMapper;
    }

    public List<?> listUsers() {
        return userAccountRepository.findAll().stream().map(viewMapper::toUserView).toList();
    }

    @Transactional
    public Object saveUser(AdminDtos.SaveUserRequest request) {
        UserAccount user = request.id() == null
                ? new UserAccount()
                : userAccountRepository.findById(request.id()).orElseThrow(() -> new BizException("用户不存在"));
        user.setUsername(request.username());
        user.setDisplayName(request.displayName());
        user.setPhone(request.phone());
        user.setEmail(request.email());
        user.setRole(request.role());
        if (request.id() == null) {
            user.setPassword(passwordEncoder.encode(request.password() == null ? "123456" : request.password()));
        } else if (request.password() != null && !request.password().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.password()));
        }
        return viewMapper.toUserView(userAccountRepository.save(user));
    }

    public List<?> staffAndAdminUsers() {
        return userAccountRepository.findAll().stream()
                .filter(user -> user.getRole() == Role.STAFF || user.getRole() == Role.ADMIN)
                .map(viewMapper::toUserView)
                .toList();
    }
}
