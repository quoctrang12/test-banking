package com.bank.auth.data.repository;

import com.bank.auth.data.entity.UserAccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserAccountRepository extends JpaRepository<UserAccountEntity, Long> {

    Optional<UserAccountEntity> findByUsernameAndActiveTrue(String username);

    boolean existsByUsernameAndActiveTrue(String username);
}
