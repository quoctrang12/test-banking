package com.bank.common.model;

import com.bank.common.util.QueryUtils;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.util.StringUtils;

import java.util.Map;
import java.util.regex.Pattern;

@Getter
@Setter
public abstract class ApiFilter {

    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 20;
    private static final int MAX_SIZE = 200;

    private static final Map<String, String> COLUMN_ALIASES = Map.of(
            "created_date", "created_datetime",
            "updated_date", "updated_datetime");

    private static final Pattern SAFE_COLUMN = Pattern.compile("^[a-z_][a-z0-9_]{0,62}$");

    private Integer page;
    private Integer size;
    private String sortBy;
    private String sortDirection;

    public void beautifyPaging() {
    }

    public Pageable toPageable(String defaultSort) {
        String field = StringUtils.hasText(sortBy) ? sortBy : defaultSort;
        return PageRequest.of(page(), size(), Sort.by(direction(), field));
    }

    public Pageable toPageableSnake(String defaultColumn) {
        return PageRequest.of(page(), size(), Sort.by(direction(), sortColumn(defaultColumn)));
    }

    private String sortColumn(String defaultColumn) {
        if (!StringUtils.hasText(sortBy)) {
            return defaultColumn;
        }
        String column = QueryUtils.camelToSnake(sortBy.trim());
        column = COLUMN_ALIASES.getOrDefault(column, column);
        return SAFE_COLUMN.matcher(column).matches() ? column : defaultColumn;
    }

    private int page() {
        return (page == null || page < 0) ? DEFAULT_PAGE : page;
    }

    private int size() {
        return (size == null || size <= 0) ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
    }

    private Sort.Direction direction() {
        return "asc".equalsIgnoreCase(sortDirection) ? Sort.Direction.ASC : Sort.Direction.DESC;
    }
}
