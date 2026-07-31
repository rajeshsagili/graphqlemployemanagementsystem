package com.company.ems.util;

import com.company.ems.dto.PageInfo;
import com.company.ems.dto.SortDirection;
import com.company.ems.dto.SortInput;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.util.StringUtils;

public final class GraphQlPageUtils {

    private GraphQlPageUtils() {
    }

    public static Pageable pageable(Integer page, Integer size, SortInput sortInput, Set<String> allowedFields, String defaultField) {
        int safePage = page == null || page < 0 ? 0 : page;
        int safeSize = size == null ? 20 : Math.max(1, Math.min(size, 100));
        String field = defaultField;
        if (sortInput != null && StringUtils.hasText(sortInput.field()) && allowedFields.contains(sortInput.field())) {
            field = sortInput.field();
        }
        Sort.Direction direction = sortInput != null && sortInput.direction() == SortDirection.DESC
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        return PageRequest.of(safePage, safeSize, Sort.by(direction, field));
    }

    public static PageInfo pageInfo(Page<?> page) {
        return new PageInfo(
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.hasNext(),
                page.hasPrevious()
        );
    }
}
