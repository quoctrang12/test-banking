package com.bank.customer.data.repository;

import com.bank.customer.data.entity.CustomerTypeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerTypeRepository extends JpaRepository<CustomerTypeEntity, Long> {

    List<CustomerTypeEntity> findAllByActiveTrue();

    Optional<CustomerTypeEntity> findByIdAndActiveTrue(Long id);
}
