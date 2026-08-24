package com.bank.customer.controller;

import com.bank.common.constant.Endpoint;
import com.bank.common.model.ApiResponse;
import com.bank.common.model.dto.customer.CustomerTypeDto;
import com.bank.customer.service.CustomerTypeService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = Endpoint.Customer.CUSTOMER_TYPE)
@RestController(Endpoint.Customer.CUSTOMER_TYPE)
@RequestMapping(Endpoint.Customer.CUSTOMER_TYPE)
@RequiredArgsConstructor
public class CustomerTypeController {

    private final CustomerTypeService customerTypeService;

    @GetMapping
    public ApiResponse<List<CustomerTypeDto>> getAll() {
        return ApiResponse.ok(customerTypeService.getAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<CustomerTypeDto> getById(@PathVariable Long id) {
        return ApiResponse.ok(customerTypeService.getById(id));
    }
}
