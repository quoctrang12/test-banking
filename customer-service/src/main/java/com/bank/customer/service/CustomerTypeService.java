package com.bank.customer.service;

import com.bank.common.exception.CustomerMessageCode;
import com.bank.common.exception.ResourceNotFoundException;
import com.bank.common.model.dto.customer.CustomerTypeDto;
import com.bank.customer.data.mapper.CustomerTypeMapper;
import com.bank.customer.data.repository.CustomerTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerTypeService {

    private final CustomerTypeRepository repository;
    private final CustomerTypeMapper mapper;

    @Transactional(readOnly = true)
    public List<CustomerTypeDto> getAll() {
        return mapper.toDto(repository.findAllByActiveTrue());
    }

    @Transactional(readOnly = true)
    public CustomerTypeDto getById(Long id) {
        return mapper.toDto(repository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(CustomerMessageCode.CUSTOMER_TYPE_NOT_FOUND)));
    }
}
