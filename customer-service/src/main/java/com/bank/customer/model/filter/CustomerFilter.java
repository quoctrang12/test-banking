package com.bank.customer.model.filter;

import com.bank.common.model.ApiFilter;
import lombok.Getter;
import lombok.Setter;
import org.springframework.util.StringUtils;

@Getter
@Setter
public class CustomerFilter extends ApiFilter {

    private String fullName;

    private String email;

    private String phone;

    private String location;

    private Long customerTypeId;

    @Override
    public void beautifyPaging() {
        this.fullName = trimToNull(fullName);
        this.email = trimToNull(email);
        this.phone = trimToNull(phone);
        this.location = trimToNull(location);
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
