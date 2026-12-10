package com.oow.todowithspirit.dto.search;

/**
 * 일정 검색 방향.
 * NEXT: from 날짜(포함)부터 미래로, 날짜 오름차순
 * PREV: from 날짜 전날부터 과거로, 날짜 내림차순
 */
public enum SearchDirection {
    NEXT, PREV
}
