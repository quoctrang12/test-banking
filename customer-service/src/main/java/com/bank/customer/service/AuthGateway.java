package com.bank.customer.service;

import com.bank.common.exception.BusinessException;
import com.bank.common.exception.CustomerMessageCode;
import com.bank.common.model.ApiResponse;
import com.bank.common.model.dto.auth.UserAccountDto;
import com.bank.customer.feign.AuthClient;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.function.Supplier;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthGateway {

    private final AuthClient authClient;

    public UserAccountDto getById(Long userId) {
        return call(() -> authClient.getById(userId), "userId=" + userId);
    }

    public UserAccountDto getByUsername(String username) {
        return call(() -> authClient.getByUsername(username), "username=" + username);
    }

    private UserAccountDto call(Supplier<ApiResponse<UserAccountDto>> lookup, String what) {
        try {
            ApiResponse<UserAccountDto> response = lookup.get();
            if (response == null || response.getData() == null) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, CustomerMessageCode.CUSTOMER_USER_NOT_FOUND);
            }
            return response.getData();
        } catch (FeignException.NotFound e) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, CustomerMessageCode.CUSTOMER_USER_NOT_FOUND);
        } catch (FeignException e) {
            log.error("User lookup failed ({}): {}", what, e.getMessage());
            throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE, CustomerMessageCode.AUTH_SERVICE_UNAVAILABLE);
        }
    }
}
