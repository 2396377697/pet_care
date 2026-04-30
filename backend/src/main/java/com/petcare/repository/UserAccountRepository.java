package com.petcare.repository;

import com.petcare.entity.Role;
import com.petcare.entity.UserAccount;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

    Optional<UserAccount> findByUsername(String username);

    Optional<UserAccount> findByPhone(String phone);

    List<UserAccount> findByRole(Role role);
}
