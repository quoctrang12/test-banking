package com.bank.customer.controller;

import com.bank.common.constant.Endpoint;
import com.bank.common.model.ApiResponse;
import com.bank.customer.data.projection.CustomerProjection;
import com.bank.customer.model.vo.CustomerVo;
import com.bank.customer.model.filter.CustomerFilter;
import com.bank.customer.service.CustomerService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@Tag(name = Endpoint.Customer.CUSTOMER)
@RestController(Endpoint.Customer.CUSTOMER)
@RequestMapping(Endpoint.Customer.CUSTOMER)
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping("/{id}")
    public ApiResponse<CustomerVo> getOne(@PathVariable Long id) {
        return ApiResponse.ok(customerService.getOne(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/paging")
    public ApiResponse<Page<CustomerProjection>> getPaging(@RequestBody CustomerFilter filter) {
        return ApiResponse.ok(customerService.getPaging(filter));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ApiResponse<CustomerVo> createOne(@Valid @RequestBody CustomerVo vo) {
        return ApiResponse.ok(customerService.create(vo));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ApiResponse<CustomerVo> updateOne(@PathVariable Long id, @RequestBody CustomerVo vo) {
        return ApiResponse.ok(customerService.update(id, vo));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteOne(@PathVariable Long id) {
        customerService.delete(id);
        return ApiResponse.ok();
    }
}
