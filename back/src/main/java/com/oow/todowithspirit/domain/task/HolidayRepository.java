package com.oow.todowithspirit.domain.task;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface HolidayRepository extends JpaRepository<Holiday, Long> {

    // 특정 날짜가 공휴일 테이블에 존재하는지 확인
    boolean existsByHolidayDate(LocalDate date);

    // 시작일과 종료일 사이(Between)에 존재하는 모든 공휴일 목록 조회 (성능 최적화용)
    List<Holiday> findAllByHolidayDateBetween(LocalDate start, LocalDate end);

    // 검색: 이름에 검색어가 들어간 공휴일 (Containing은 %, _ 를 자동으로 이스케이프)
    List<Holiday> findAllByHolidayDateBetweenAndNameContainingIgnoreCase(LocalDate start, LocalDate end, String keyword);

    // 검색 범위 밖에서 가장 가까운 공휴일 (빈 구간을 건너뛰는 데 사용)
    Optional<Holiday> findFirstByHolidayDateAfterAndNameContainingIgnoreCaseOrderByHolidayDateAsc(LocalDate after, String keyword);

    Optional<Holiday> findFirstByHolidayDateBeforeAndNameContainingIgnoreCaseOrderByHolidayDateDesc(LocalDate before, String keyword);
}