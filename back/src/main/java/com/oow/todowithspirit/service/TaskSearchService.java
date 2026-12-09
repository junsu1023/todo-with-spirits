package com.oow.todowithspirit.service;

import com.oow.todowithspirit.common.exception.ApiException;
import com.oow.todowithspirit.common.exception.ErrorCode;
import com.oow.todowithspirit.domain.task.*;
import com.oow.todowithspirit.dto.search.SearchDirection;
import com.oow.todowithspirit.dto.search.TaskSearchItemResponse;
import com.oow.todowithspirit.dto.search.TaskSearchResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Stream;

/**
 * 일정 검색.
 * 제목에 검색어가 들어간 할 일(단발성 + 반복 일정의 각 회차)과 이름에 검색어가 들어간 공휴일을 날짜순으로 돌려준다.
 * - NEXT: from(포함)부터 미래로, 날짜 오름차순
 * - PREV: from 전날부터 과거로, 날짜 내림차순
 * 같은 날짜 안에서는 두 방향 모두 공휴일 → 할 일 id 오름차순.
 *
 * 서버 부담을 막는 장치
 * - 커서 기반 페이지네이션 (기본 20건, 최대 50건)
 * - 1년 단위 구간으로 나눠 보고, 결과가 없는 구간은 다음 결과가 있는 날짜로 건너뛴다. 요청 1번에 최대 5구간까지만 본다
 * - DB에서 검색어로 먼저 걸러, 검색어와 맞는 할 일만 메모리에 올린다
 */
@Service
@RequiredArgsConstructor
public class TaskSearchService {

    public static final int DEFAULT_SIZE = 20;
    public static final int MAX_SIZE = 50;
    public static final int MAX_KEYWORD_LENGTH = 50;
    static final int WINDOW_DAYS = 365;
    static final int MAX_WINDOWS_PER_REQUEST = 5;
    private static final ZoneId ZONE = ZoneId.of("Asia/Seoul");

    // 같은 날짜 안의 순서: 공휴일(0) → 할 일(1). END(2)는 "그 날짜를 모두 본 뒤"를 뜻하는 커서 전용 값
    static final int KIND_HOLIDAY = 0;
    static final int KIND_TASK = 1;
    static final int KIND_END = 2;

    private final TaskRepository taskRepository;
    private final HolidayRepository holidayRepository;
    private final TaskService taskService;
    private final SearchHistoryService searchHistoryService;

    @Transactional
    public TaskSearchResponse search(Long userId, String rawKeyword, LocalDate from, SearchDirection direction,
                                     String cursor, Integer size) {
        String keyword = normalizeKeyword(rawKeyword);
        int pageSize = resolveSize(size);

        // 커서가 있으면 커서의 방향·위치를 따르고(from, direction 무시), 없으면 from(기본 오늘) 기준으로 시작
        Cursor position = cursor != null
                ? Cursor.decode(cursor)
                : Cursor.start(direction != null ? direction : SearchDirection.NEXT,
                        from != null ? from : LocalDate.now(ZONE));

        // 첫 페이지 요청일 때만 최근 검색어에 저장 (다음 페이지 요청마다 저장하지 않음)
        if (cursor == null) {
            searchHistoryService.record(userId, keyword);
        }

        SearchContext ctx = new SearchContext(userId, keyword,
                "%" + escapeLike(keyword.toLowerCase(Locale.ROOT)) + "%", position.direction());
        ctx.loadRepeating(position.key().date());

        List<Candidate> collected = new ArrayList<>();
        for (int i = 0; i < MAX_WINDOWS_PER_REQUEST; i++) {
            Window window = Window.of(ctx.direction, position.key().date());
            collected.addAll(scanWindow(ctx, position.key(), window, pageSize - collected.size()));

            if (collected.size() > pageSize) {
                List<Candidate> page = collected.subList(0, pageSize);
                Cursor next = new Cursor(ctx.direction, page.get(pageSize - 1).key());
                return new TaskSearchResponse(toItems(page), next.encode(), true);
            }

            // 이 구간은 다 봤음. 구간 밖에서 가장 가까운 결과 날짜로 건너뜀 (빈 구간을 반복해서 보지 않도록)
            Optional<LocalDate> nextDate = findNearestDateOutside(ctx, window);
            if (nextDate.isEmpty()) {
                return new TaskSearchResponse(toItems(collected), null, false);
            }
            position = Cursor.start(ctx.direction,
                    ctx.direction == SearchDirection.NEXT ? nextDate.get() : nextDate.get().plusDays(1));
        }
        // 이번 요청에서 볼 수 있는 구간 수를 다 씀: 결과가 페이지보다 적거나 비어 있어도 hasNext=true
        return new TaskSearchResponse(toItems(collected), position.encode(), true);
    }

    /**
     * 한 구간 안에서 커서 이후 결과를 정렬해 최대 remaining+1건 돌려준다.
     */
    private List<Candidate> scanWindow(SearchContext ctx, SearchKey after, Window window, int remaining) {
        int limit = remaining + 1;
        boolean forward = ctx.direction == SearchDirection.NEXT;

        // 1. 단발성: DB에서 커서 이후 limit건만
        long afterTaskId = after.kind() < KIND_TASK ? -1L : after.kind() == KIND_TASK ? after.id() : Long.MAX_VALUE;
        List<Task> oneOffs = forward
                ? taskRepository.searchOneOffForward(ctx.userId, ctx.pattern, after.date(), afterTaskId, window.end(),
                        PageRequest.of(0, limit))
                : taskRepository.searchOneOffBackward(ctx.userId, ctx.pattern, after.date(), afterTaskId, window.start(),
                        PageRequest.of(0, limit));

        // 단발성만으로 limit을 채우면, 그 마지막 날짜 너머의 반복 일정·공휴일은 볼 필요 없음
        LocalDate scanStart = window.start();
        LocalDate scanEnd = window.end();
        if (oneOffs.size() >= limit) {
            LocalDate lastDate = oneOffs.get(oneOffs.size() - 1).getStartDate();
            if (forward) scanEnd = lastDate;
            else scanStart = lastDate;
        }

        List<Candidate> candidates = new ArrayList<>();
        oneOffs.forEach(task -> candidates.add(new Candidate(
                new SearchKey(task.getStartDate(), KIND_TASK, task.getId()),
                TaskSearchItemResponse.ofTask(task, task.getStartDate(), task.getEndTime(), task.isCompleted()))));

        // 2. 반복 일정: [scanStart, scanEnd] 회차로 전개 (미루기·완료 반영)
        candidates.addAll(expandRepeating(ctx, scanStart, scanEnd));

        // 3. 공휴일
        holidayRepository.findAllByHolidayDateBetweenAndNameContainingIgnoreCase(scanStart, scanEnd, ctx.keyword)
                .forEach(holiday -> candidates.add(new Candidate(
                        new SearchKey(holiday.getHolidayDate(), KIND_HOLIDAY, holiday.getId()),
                        TaskSearchItemResponse.ofHoliday(holiday))));

        Comparator<SearchKey> order = SearchKey.order(ctx.direction);
        return candidates.stream()
                .filter(candidate -> order.compare(candidate.key(), after) > 0)
                .sorted(Comparator.comparing(Candidate::key, order))
                .limit(limit)
                .toList();
    }

    /**
     * 구간 밖(진행 방향 쪽)에서 결과가 있을 수 있는 가장 가까운 날짜. 없으면 검색 끝.
     * 반복 일정은 정확한 회차 대신 "이 날짜부터 1년 안에는 회차가 있다"고 볼 수 있는 날짜를 쓴다.
     */
    private Optional<LocalDate> findNearestDateOutside(SearchContext ctx, Window window) {
        int lookback = TaskService.POSTPONE_LOOKBACK_DAYS;
        if (ctx.direction == SearchDirection.NEXT) {
            LocalDate after = window.end();
            Stream<LocalDate> repeatingDates = ctx.repeating.stream()
                    // 종료일 뒤로 미룬 회차가 있을 수 있어 종료일 + 미루기 가능 기간까지 본다
                    .filter(task -> task.getRepeatEndDate() == null
                            || task.getRepeatEndDate().plusDays(lookback).isAfter(after))
                    .map(task -> later(after.plusDays(1), task.getStartDate()));
            return Stream.of(
                            taskRepository.findFirstOneOffDateAfter(ctx.userId, ctx.pattern, after).stream(),
                            holidayRepository.findFirstByHolidayDateAfterAndNameContainingIgnoreCaseOrderByHolidayDateAsc(
                                    after, ctx.keyword).map(Holiday::getHolidayDate).stream(),
                            repeatingDates)
                    .flatMap(s -> s)
                    .min(Comparator.naturalOrder());
        }

        LocalDate before = window.start();
        Stream<LocalDate> repeatingDates = ctx.repeating.stream()
                .filter(task -> task.getStartDate().isBefore(before))
                .map(task -> task.getRepeatEndDate() == null
                        ? before.minusDays(1)
                        : earlier(before.minusDays(1), task.getRepeatEndDate().plusDays(lookback)));
        return Stream.of(
                        taskRepository.findLastOneOffDateBefore(ctx.userId, ctx.pattern, before).stream(),
                        holidayRepository.findFirstByHolidayDateBeforeAndNameContainingIgnoreCaseOrderByHolidayDateDesc(
                                before, ctx.keyword).map(Holiday::getHolidayDate).stream(),
                        repeatingDates)
                .flatMap(s -> s)
                .max(Comparator.naturalOrder());
    }

    private List<Candidate> expandRepeating(SearchContext ctx, LocalDate start, LocalDate end) {
        if (ctx.repeating.isEmpty() || start.isAfter(end)) {
            return List.of();
        }
        Map<Long, Map<LocalDate, RoutineCompletion>> completions = taskService.loadCompletionMap(
                ctx.repeatingIds, start.minusDays(TaskService.POSTPONE_LOOKBACK_DAYS), end);

        return ctx.repeating.stream()
                .flatMap(task -> {
                    Map<LocalDate, RoutineCompletion> taskCompletions = completions.getOrDefault(task.getId(), Map.of());
                    return taskService.expandEffectiveOccurrences(task, start, end,
                                    ctx.postponements.getOrDefault(task.getId(), Map.of())).stream()
                            .map(occurrence -> new Candidate(
                                    new SearchKey(occurrence.date(), KIND_TASK, task.getId()),
                                    TaskSearchItemResponse.ofTask(task, occurrence.date(), occurrence.endTime(),
                                            taskCompletions.containsKey(occurrence.originalDate()))));
                })
                .toList();
    }

    private static LocalDate later(LocalDate a, LocalDate b) {
        return a.isAfter(b) ? a : b;
    }

    private static LocalDate earlier(LocalDate a, LocalDate b) {
        return a.isBefore(b) ? a : b;
    }

    private static List<TaskSearchItemResponse> toItems(List<Candidate> candidates) {
        return candidates.stream().map(Candidate::item).toList();
    }

    private static String normalizeKeyword(String rawKeyword) {
        String keyword = rawKeyword == null ? "" : rawKeyword.trim();
        if (keyword.isEmpty()) {
            throw new ApiException(ErrorCode.INVALID_PARAMETER, "keyword", "Keyword is required");
        }
        if (keyword.length() > MAX_KEYWORD_LENGTH) {
            throw new ApiException(ErrorCode.INVALID_PARAMETER, "keyword", "Keyword must be 50 characters or less");
        }
        return keyword;
    }

    private static int resolveSize(Integer size) {
        if (size == null) {
            return DEFAULT_SIZE;
        }
        if (size < 1 || size > MAX_SIZE) {
            throw new ApiException(ErrorCode.INVALID_PARAMETER, "size", "Size must be between 1 and 50");
        }
        return size;
    }

    // LIKE 특수문자(%, _)를 검색어 그대로 찾도록 이스케이프
    static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    /**
     * 요청 1번 동안 구간이 바뀌어도 그대로 쓰는 값들. 검색어와 맞는 반복 할 일·미루기 기록은 한 번만 불러온다.
     */
    private final class SearchContext {
        final Long userId;
        final String keyword;
        final String pattern;
        final SearchDirection direction;
        List<Task> repeating = List.of();
        List<Long> repeatingIds = List.of();
        Map<Long, Map<LocalDate, TaskPostponement>> postponements = Map.of();

        SearchContext(Long userId, String keyword, String pattern, SearchDirection direction) {
            this.userId = userId;
            this.keyword = keyword;
            this.pattern = pattern;
            this.direction = direction;
        }

        void loadRepeating(LocalDate startDate) {
            repeating = direction == SearchDirection.NEXT
                    ? taskRepository.searchRepeatingActiveFrom(userId, pattern,
                            startDate.minusDays(TaskService.POSTPONE_LOOKBACK_DAYS))
                    : taskRepository.searchRepeatingStartedBy(userId, pattern, startDate);
            repeatingIds = repeating.stream().map(Task::getId).toList();
            postponements = taskService.loadLatestPostponements(repeatingIds);
        }
    }

    private record Candidate(SearchKey key, TaskSearchItemResponse item) {
    }

    /**
     * 한 번에 보는 날짜 구간 [start, end].
     * NEXT는 커서 날짜부터 1년 뒤까지, PREV는 커서 날짜부터 1년 전까지.
     */
    record Window(LocalDate start, LocalDate end) {
        static Window of(SearchDirection direction, LocalDate from) {
            return direction == SearchDirection.NEXT
                    ? new Window(from, from.plusDays(WINDOW_DAYS - 1))
                    : new Window(from.minusDays(WINDOW_DAYS - 1), from);
        }
    }

    /**
     * 정렬·커서 키: (날짜, 종류, id).
     */
    record SearchKey(LocalDate date, int kind, long id) {

        // NEXT: 날짜 오름차순, PREV: 날짜 내림차순. 같은 날짜 안에서는 두 방향 모두 공휴일 → 할 일 id 오름차순
        static Comparator<SearchKey> order(SearchDirection direction) {
            Comparator<SearchKey> byDate = Comparator.comparing(SearchKey::date);
            if (direction == SearchDirection.PREV) {
                byDate = byDate.reversed();
            }
            return byDate.thenComparingInt(SearchKey::kind).thenComparingLong(SearchKey::id);
        }
    }

    /**
     * 커서 = 방향 + 마지막으로 돌려준 위치. 클라이언트에게는 의미 없는 문자열(Base64)로 전달한다.
     */
    record Cursor(SearchDirection direction, SearchKey key) {

        /**
         * date부터(NEXT) 또는 date 전날부터(PREV) 보도록 하는 시작 커서.
         * NEXT: (date - 1, END) → date 이후 전부 / PREV: (date, END) → date 전날 이전 전부
         */
        static Cursor start(SearchDirection direction, LocalDate date) {
            LocalDate keyDate = direction == SearchDirection.NEXT ? date.minusDays(1) : date;
            return new Cursor(direction, new SearchKey(keyDate, KIND_END, 0L));
        }

        String encode() {
            String raw = direction.name() + "|" + key.date() + "|" + key.kind() + "|" + key.id();
            return Base64.getUrlEncoder().withoutPadding().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
        }

        static Cursor decode(String cursor) {
            try {
                String raw = new String(Base64.getUrlDecoder().decode(cursor), StandardCharsets.UTF_8);
                String[] parts = raw.split("\\|");
                if (parts.length != 4) {
                    throw new IllegalArgumentException();
                }
                SearchDirection direction = SearchDirection.valueOf(parts[0]);
                int kind = Integer.parseInt(parts[2]);
                if (kind < KIND_HOLIDAY || kind > KIND_END) {
                    throw new IllegalArgumentException();
                }
                return new Cursor(direction, new SearchKey(LocalDate.parse(parts[1]), kind, Long.parseLong(parts[3])));
            } catch (RuntimeException e) {
                throw new ApiException(ErrorCode.INVALID_PARAMETER, "cursor", "Invalid cursor");
            }
        }
    }
}
