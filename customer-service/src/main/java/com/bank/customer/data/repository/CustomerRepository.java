package com.bank.customer.data.repository;

import com.bank.customer.data.entity.CustomerEntity;
import com.bank.customer.data.projection.CustomerProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<CustomerEntity, Long> {

    Optional<CustomerEntity> findByIdAndActiveTrue(Long id);

    boolean existsByEmailAndActiveTrue(String email);

    boolean existsByEmailAndActiveTrueAndIdNot(String email, Long id);

    @Query(value =
            "SELECT c.id AS id, c.full_name AS fullName, c.email AS email, " +
            "       c.phone AS phone, c.location AS location, " +
            "       c.customer_type_id AS customerTypeId, ct.name AS customerTypeName, " +
            "       c.user_id AS userId, " +
            "       c.created_datetime AS createdDate, c.updated_datetime AS updatedDate " +
            "FROM customer c " +
            "LEFT JOIN customer_type ct ON ct.id = c.customer_type_id " +
            "WHERE c.active IS TRUE " +
            "AND (CAST(:customerTypeId AS BIGINT) IS NULL " +
            "     OR c.customer_type_id = CAST(:customerTypeId AS BIGINT)) " +
            "AND (UPPER(COALESCE(c.full_name,'')) LIKE CONCAT('%', UPPER(CAST(:fullName AS TEXT)), '%')) " +
            "AND (UPPER(COALESCE(c.email,''))     LIKE CONCAT('%', UPPER(CAST(:email AS TEXT)), '%')) " +
            "AND (UPPER(COALESCE(c.phone,''))     LIKE CONCAT('%', UPPER(CAST(:phone AS TEXT)), '%')) " +
            "AND (UPPER(COALESCE(c.location,''))  LIKE CONCAT('%', UPPER(CAST(:location AS TEXT)), '%')) ",
            countQuery =
            "SELECT COUNT(*) " +
            "FROM customer c " +
            "WHERE c.active IS TRUE " +
            "AND (CAST(:customerTypeId AS BIGINT) IS NULL " +
            "     OR c.customer_type_id = CAST(:customerTypeId AS BIGINT)) " +
            "AND (UPPER(COALESCE(c.full_name,'')) LIKE CONCAT('%', UPPER(CAST(:fullName AS TEXT)), '%')) " +
            "AND (UPPER(COALESCE(c.email,''))     LIKE CONCAT('%', UPPER(CAST(:email AS TEXT)), '%')) " +
            "AND (UPPER(COALESCE(c.phone,''))     LIKE CONCAT('%', UPPER(CAST(:phone AS TEXT)), '%')) " +
            "AND (UPPER(COALESCE(c.location,''))  LIKE CONCAT('%', UPPER(CAST(:location AS TEXT)), '%')) ",
            nativeQuery = true)
    Page<CustomerProjection> getPaging(Pageable pageable,
                                       @Param("fullName") String fullName,
                                       @Param("email") String email,
                                       @Param("phone") String phone,
                                       @Param("location") String location,
                                       @Param("customerTypeId") Long customerTypeId);
}
