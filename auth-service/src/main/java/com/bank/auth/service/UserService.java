package com.bank.auth.service;

import com.bank.auth.data.entity.UserAccountEntity;
import com.bank.auth.data.repository.UserAccountRepository;
import com.bank.common.exception.AuthMessageCode;
import com.bank.common.exception.ResourceNotFoundException;
import com.bank.common.model.dto.auth.UserAccountDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserAccountRepository repository;

    @Transactional(readOnly = true)
    public UserAccountDto getById(Long id) {
        return toDto(repository.findById(id)
                .filter(u -> Boolean.TRUE.equals(u.getActive()))
                .orElseThrow(() -> new ResourceNotFoundException(AuthMessageCode.USER_NOT_FOUND)));
    }

    @Transactional(readOnly = true)
    public UserAccountDto getByUsername(String username) {
        return toDto(repository.findByUsernameAndActiveTrue(username)
                .orElseThrow(() -> new ResourceNotFoundException(AuthMessageCode.USER_NOT_FOUND)));
    }

    private UserAccountDto toDto(UserAccountEntity user) {
        UserAccountDto dto = new UserAccountDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setRole(user.getRole().name());
        dto.setEnabled(user.getEnabled());
        return dto;
    }
}
