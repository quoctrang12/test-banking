package com.bank.customer.data.projection;

import java.time.Instant;

public interface CustomerProjection {

    Long getId();

    String getFullName();

    String getEmail();

    String getPhone();

    String getLocation();

    Long getCustomerTypeId();

    String getCustomerTypeName();

    Long getUserId();

    Instant getCreatedDate();

    Instant getUpdatedDate();
}
