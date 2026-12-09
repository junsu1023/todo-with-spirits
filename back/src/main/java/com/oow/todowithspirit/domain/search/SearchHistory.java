package com.oow.todowithspirit.domain.search;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 최근 검색어. 계정 단위로 저장해 안드로이드·데스크톱·웹에서 같은 목록을 본다.
 * 같은 검색어는 한 줄만 두고 검색 시각만 갱신하며, 사용자당 최근 10개만 유지한다.
 */
@Entity
@Table(name = "search_histories")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SearchHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false, length = 50)
    private String keyword;

    @Column(name = "searched_at", nullable = false)
    private LocalDateTime searchedAt;
}
