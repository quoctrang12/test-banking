package com.bank.account.feign;

import com.bank.common.constant.Endpoint;
import com.bank.common.model.ApiResponse;
import com.bank.common.model.dto.customer.CustomerDto;
import com.bank.common.model.dto.customer.CustomerTypeDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = Endpoint.CUSTOMER_SERVICE, configuration = FeignAuthConfig.class)
public interface CustomerClient {

    @GetMapping(Endpoint.Customer.CUSTOMER + "/{id}")
    ApiResponse<CustomerDto> getById(@PathVariable("id") Long id);

    @GetMapping(Endpoint.Customer.CUSTOMER_TYPE + "/{id}")
    ApiResponse<CustomerTypeDto> getCustomerTypeById(@PathVariable("id") Long id);
}
