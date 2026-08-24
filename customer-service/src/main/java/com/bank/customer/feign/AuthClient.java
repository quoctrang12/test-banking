package com.bank.customer.feign;

import com.bank.common.constant.Endpoint;
import com.bank.common.model.ApiResponse;
import com.bank.common.model.dto.auth.UserAccountDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = Endpoint.AUTH_SERVICE, configuration = FeignAuthConfig.class)
public interface AuthClient {

    @GetMapping(Endpoint.Auth.USER + "/{id}")
    ApiResponse<UserAccountDto> getById(@PathVariable("id") Long id);

    @GetMapping(Endpoint.Auth.USER + "/by-username/{username}")
    ApiResponse<UserAccountDto> getByUsername(@PathVariable("username") String username);
}
