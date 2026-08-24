package com.bank.account.service;

import com.bank.account.config.CacheConfig;
import com.bank.account.feign.CustomerClient;
import com.bank.common.exception.AccountMessageCode;
import com.bank.common.exception.BusinessException;
import com.bank.common.model.ApiResponse;
import com.bank.common.model.dto.customer.CustomerDto;
import com.bank.common.model.dto.customer.CustomerTypeDto;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomerGateway {

    private final CustomerClient customerClient;

    @Cacheable(cacheNames = CacheConfig.CUSTOMERS, key = "#customerId")
    public CustomerDto getCustomer(Long customerId) {
        try {
            ApiResponse<CustomerDto> response = customerClient.getById(customerId);
            if (response == null || response.getData() == null) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, AccountMessageCode.CUSTOMER_NOT_FOUND);
            }
            return response.getData();
        } catch (FeignException e) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, AccountMessageCode.CUSTOMER_NOT_FOUND);
        }
    }

    @Cacheable(cacheNames = CacheConfig.CUSTOMER_TYPES, key = "#customerTypeId")
    public CustomerTypeDto getCustomerType(Long customerTypeId) {
        try {
            ApiResponse<CustomerTypeDto> response = customerClient.getCustomerTypeById(customerTypeId);
            if (response == null || response.getData() == null) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, AccountMessageCode.CUSTOMER_TYPE_NOT_FOUND);
            }
            return response.getData();
        } catch (FeignException e) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, AccountMessageCode.CUSTOMER_TYPE_NOT_FOUND);
        }
    }
}
