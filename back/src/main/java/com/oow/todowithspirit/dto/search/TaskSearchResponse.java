package com.oow.todowithspirit.dto.search;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class TaskSearchResponse {

    private final List<TaskSearchItemResponse> items;
    private final String nextCursor;
    private final Boolean hasNext;
}
