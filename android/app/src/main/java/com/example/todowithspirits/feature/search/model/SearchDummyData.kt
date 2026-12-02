package com.example.todowithspirits.feature.search.model

import com.example.todowithspirits.feature.calendar.model.PlanItemData
import java.time.LocalDate

// TODO: 일정 검색 API가 생기면 그 응답으로 바꾸고 이 파일은 지운다.
//  지금은 피그마 가이드의 검색 결과를 그대로 옮긴 더미이며, 검색어와 상관없이 전부 보여 준다.
val DummySearchResults: List<PlanItemData> = listOf(
    dummy(1, "케이크 픽업", LocalDate.of(2026, 11, 25)),
    dummy(2, "세탁물 수거", LocalDate.of(2026, 11, 25)),
    dummy(3, "[일본 출장] A법인 방문 미팅", LocalDate.of(2026, 11, 26), isImportant = true),
    dummy(4, "‘가’ 기업 미팅 준비", LocalDate.of(2026, 11, 27), isImportant = true),
    dummy(5, "은진이랑 저녁", LocalDate.of(2026, 11, 27)),
    dummy(6, "연말 보고서 작성", LocalDate.of(2026, 11, 27)),
    dummy(7, "보험 갱신", LocalDate.of(2026, 11, 30)),
    dummy(8, "A법인 1차 샘플 평가", LocalDate.of(2026, 11, 30)),
    dummy(9, "크리스마스", LocalDate.of(2026, 12, 25)),
    dummy(10, "새해 첫날", LocalDate.of(2027, 1, 1)),
    dummy(11, "엄마 생신", LocalDate.of(2027, 1, 15)),
    dummy(12, "경아 테스트 시료 가져다주기", LocalDate.of(2027, 1, 15))
)

private fun dummy(id: Int, title: String, date: LocalDate, isImportant: Boolean = false) = PlanItemData(
    id = id,
    title = title,
    isImportant = isImportant,
    isDone = false,
    endDate = date,
    endTime = null,
    isAllDay = true
)
