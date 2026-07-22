package com.taskmanagement.dto;

import lombok.*;
import java.util.List;

/**
 * Generic wrapper for paginated API responses.
 *
 * @param <T> the type of items in the page content
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PagedResponse<T> {
    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean last;
}
