package com.oow.todowithspirit.controller;

import com.oow.todowithspirit.common.response.ApiResponse;
import com.oow.todowithspirit.dto.search.SearchDirection;
import com.oow.todowithspirit.dto.search.TaskSearchResponse;
import com.oow.todowithspirit.dto.task.*;
import com.oow.todowithspirit.service.TaskSearchService;
import com.oow.todowithspirit.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/task")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;
    private final TaskSearchService taskSearchService;

    // ==============================================
    // 생성 / 수정 (단발성 · 반복 공통, repeatType으로 구분)
    // ==============================================

    @PostMapping
    public ResponseEntity<ApiResponse<TaskResponse>> createTask(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody TaskRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(taskService.createTask(userId, request)));
    }

    @PatchMapping("/{taskId}")
    public ResponseEntity<ApiResponse<TaskResponse>> updateTask(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long taskId,
            @Valid @RequestBody TaskRequest request) {
        return ResponseEntity.ok(ApiResponse.success(taskService.updateTask(userId, taskId, request)));
    }

    // ==============================================
    // 삭제 (단건 · 다건 공통)
    // ==============================================

    @DeleteMapping
    public ResponseEntity<ApiResponse<TaskDeleteResponse>> deleteTasks(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody TaskDeleteRequest request) {
        return ResponseEntity.ok(ApiResponse.success(taskService.deleteTasks(userId, request)));
    }

    // ==============================================
    // 조회
    // ==============================================

    // 일정 목록 (occurrence 목록 + 완료 집계)
    @GetMapping()
    public ResponseEntity<ApiResponse<CalendarTasksResponse>> getCalendarTasks(
            @AuthenticationPrincipal Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(ApiResponse.success(taskService.getCalendarTasks(userId, from, to)));
    }

    // 일정 검색: 제목에 검색어가 들어간 일정(반복 일정은 회차별)과 공휴일을 날짜순으로, 커서 페이지 단위로 조회
    // direction=NEXT(기본): from부터 미래로 / PREV: from 전날부터 과거로. 첫 페이지 요청 시 최근 검색어에 자동 저장
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<TaskSearchResponse>> searchTasks(
            @AuthenticationPrincipal Long userId,
            @RequestParam String keyword,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) SearchDirection direction,
            @RequestParam(required = false) String cursor,
            @RequestParam(required = false) Integer size) {
        return ResponseEntity.ok(ApiResponse.success(
                taskSearchService.search(userId, keyword, from, direction, cursor, size)));
    }

    @GetMapping("/{taskId}")
    public ResponseEntity<ApiResponse<TaskOccurrenceResponse>> getTask(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long taskId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate targetDate = (date != null) ? date : LocalDate.now();
        return ResponseEntity.ok(ApiResponse.success(taskService.getTaskDetail(userId, taskId, targetDate)));
    }

    // ==============================================
    // 미루기
    // ==============================================

    @PatchMapping("/{taskId}/postpone")
    public ResponseEntity<ApiResponse<TaskPostponeResponse>> postponeTask(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long taskId,
            @Valid @RequestBody TaskPostponeRequest request) {
        return ResponseEntity.ok(ApiResponse.success(taskService.postponeTask(userId, taskId, request)));
    }

    // ==============================================
    // 완료 / 완료 취소
    // ==============================================

    @PostMapping("/{taskId}/complete")
    public ResponseEntity<ApiResponse<TaskCompleteResponse>> completeTask(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long taskId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(ApiResponse.success(taskService.completeTask(userId, taskId, date)));
    }

    @DeleteMapping("/{taskId}/complete")
    public ResponseEntity<ApiResponse<Void>> undoCompleteTask(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long taskId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        taskService.undoCompleteTask(userId, taskId, date);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
