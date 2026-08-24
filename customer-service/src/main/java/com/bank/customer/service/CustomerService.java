package com.bank.customer.service;

import com.bank.common.enumeration.Role;
import com.bank.common.exception.ApiMessageCode;
import com.bank.common.exception.BusinessException;
import com.bank.common.exception.CustomerMessageCode;
import com.bank.common.exception.ResourceNotFoundException;
import com.bank.common.model.dto.auth.UserAccountDto;
import com.bank.common.security.SecurityUtils;
import com.bank.customer.data.entity.CustomerEntity;
import com.bank.customer.data.entity.CustomerTypeEntity;
import com.bank.customer.data.mapper.CustomerMapper;
import com.bank.customer.data.projection.CustomerProjection;
import com.bank.customer.data.repository.CustomerRepository;
import com.bank.customer.data.repository.CustomerTypeRepository;
import com.bank.customer.model.filter.CustomerFilter;
import com.bank.customer.model.vo.CustomerVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository repository;
    private final CustomerTypeRepository customerTypeRepository;
    private final CustomerMapper mapper;
    private final AuthGateway authGateway;

    @Transactional(readOnly = true)
    public CustomerVo getOne(Long id) {
        CustomerEntity entity = find(id);
        SecurityUtils.currentUser().ifPresent(principal -> {
            if (!Role.ADMIN.name().equals(principal.getRole())
                    && !Objects.equals(entity.getUserId(), principal.getUserId())) {
                throw new BusinessException(HttpStatus.FORBIDDEN, ApiMessageCode.ACCESS_DENIED);
            }
        });
        return toVo(entity);
    }

    @Transactional(readOnly = true)
    public Page<CustomerProjection> getPaging(CustomerFilter filter) {
        filter.beautifyPaging();
        return repository.getPaging(
                filter.toPageableSnake("created_datetime"),
                filter.getFullName(),
                filter.getEmail(),
                filter.getPhone(),
                filter.getLocation(),
                filter.getCustomerTypeId());
    }

    @Transactional(rollbackFor = Exception.class)
    public CustomerVo create(CustomerVo vo) {
        vo.setEmail(normalizeEmail(vo.getEmail()));
        if (repository.existsByEmailAndActiveTrue(vo.getEmail())) {
            throw new BusinessException(HttpStatus.CONFLICT, CustomerMessageCode.CUSTOMER_EMAIL_EXISTS);
        }
        CustomerTypeEntity type = loadType(vo.getCustomerTypeId());
        UserAccountDto user = resolveUser(vo);

        CustomerEntity entity = mapper.toEntity(vo);
        entity.setId(null);
        entity.setCustomerType(type);
        entity.setUserId(user == null ? null : user.getId());
        return toVo(repository.save(entity), user);
    }

    @Transactional(rollbackFor = Exception.class)
    public CustomerVo update(Long id, CustomerVo vo) {
        CustomerEntity entity = find(id);
        if (StringUtils.hasText(vo.getEmail())) {
            vo.setEmail(normalizeEmail(vo.getEmail()));
            if (repository.existsByEmailAndActiveTrueAndIdNot(vo.getEmail(), id)) {
                throw new BusinessException(HttpStatus.CONFLICT, CustomerMessageCode.CUSTOMER_EMAIL_EXISTS);
            }
        }
        UserAccountDto user = resolveUser(vo);

        mapper.updateEntity(entity, vo);
        if (user != null) {
            entity.setUserId(user.getId());
        }
        if (vo.getCustomerTypeId() != null) {
            entity.setCustomerType(loadType(vo.getCustomerTypeId()));
        }
        return toVo(repository.save(entity), user);
    }

    private UserAccountDto resolveUser(CustomerVo vo) {
        String username = vo.getUser() == null ? null : vo.getUser().getUsername();
        if (StringUtils.hasText(username)) {
            return authGateway.getByUsername(username.trim());
        }
        if (vo.getUserId() != null) {
            return authGateway.getById(vo.getUserId());
        }
        return null;
    }

    private CustomerVo toVo(CustomerEntity entity) {
        return toVo(entity, null);
    }

    private CustomerVo toVo(CustomerEntity entity, UserAccountDto knownUser) {
        CustomerVo vo = mapper.toVo(entity);
        if (knownUser != null) {
            vo.setUser(knownUser);
            return vo;
        }
        if (entity.getUserId() != null) {
            try {
                vo.setUser(authGateway.getById(entity.getUserId()));
            } catch (BusinessException e) {
                log.warn("Cannot load login {} for customer {}: {}",
                        entity.getUserId(), entity.getId(), e.getMessage());
            }
        }
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        CustomerEntity entity = find(id);
        entity.setActive(Boolean.FALSE);
        repository.save(entity);
    }

    private CustomerEntity find(Long id) {
        return repository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(CustomerMessageCode.CUSTOMER_NOT_FOUND));
    }

    private CustomerTypeEntity loadType(Long id) {
        return customerTypeRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, CustomerMessageCode.CUSTOMER_TYPE_NOT_FOUND));
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }
}
