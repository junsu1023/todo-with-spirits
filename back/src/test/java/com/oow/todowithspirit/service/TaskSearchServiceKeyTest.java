package com.oow.todowithspirit.service;

import com.oow.todowithspirit.common.exception.ApiException;
import com.oow.todowithspirit.dto.search.SearchDirection;
import com.oow.todowithspirit.service.TaskSearchService.Cursor;
import com.oow.todowithspirit.service.TaskSearchService.SearchKey;
import com.oow.todowithspirit.service.TaskSearchService.Window;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TaskSearchServiceKeyTest {

    private static final LocalDate D = LocalDate.of(2026, 12, 25);

    private static String b64(String raw) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void cursor_roundTrips_withDirection() {
        Cursor next = new Cursor(SearchDirection.NEXT, new SearchKey(D, 1, 42L));
        Cursor prev = new Cursor(SearchDirection.PREV, new SearchKey(D, 0, 7L));
        assertThat(Cursor.decode(next.encode())).isEqualTo(next);
        assertThat(Cursor.decode(prev.encode())).isEqualTo(prev);
    }

    @Test
    void invalidCursor_isRejected() {
        assertThatThrownBy(() -> Cursor.decode("not-a-cursor")).isInstanceOf(ApiException.class);
        assertThatThrownBy(() -> Cursor.decode(b64("NEXT|2026-12-25|9|1"))).isInstanceOf(ApiException.class); // kind
        assertThatThrownBy(() -> Cursor.decode(b64("UP|2026-12-25|1|1"))).isInstanceOf(ApiException.class);   // direction
        assertThatThrownBy(() -> Cursor.decode(b64("2026-12-25|1|1"))).isInstanceOf(ApiException.class);     // 예전 형식
    }

    @Test
    void nextOrder_dateAscThenHolidayFirstThenId() {
        List<SearchKey> keys = new ArrayList<>(List.of(
                new SearchKey(D.plusDays(1), 0, 1),
                new SearchKey(D, 1, 9),
                new SearchKey(D, 1, 3),
                new SearchKey(D, 0, 7)));
        keys.sort(SearchKey.order(SearchDirection.NEXT));
        assertThat(keys).extracting(k -> k.date().getDayOfMonth() + ":" + k.kind() + ":" + k.id())
                .containsExactly("25:0:7", "25:1:3", "25:1:9", "26:0:1");
    }

    @Test
    void prevOrder_dateDescButSameDayKeepsHolidayFirstThenId() {
        List<SearchKey> keys = new ArrayList<>(List.of(
                new SearchKey(D.minusDays(1), 1, 1),
                new SearchKey(D, 1, 9),
                new SearchKey(D, 1, 3),
                new SearchKey(D, 0, 7)));
        keys.sort(SearchKey.order(SearchDirection.PREV));
        assertThat(keys).extracting(k -> k.date().getDayOfMonth() + ":" + k.kind() + ":" + k.id())
                .containsExactly("25:0:7", "25:1:3", "25:1:9", "24:1:1");
    }

    @Test
    void startCursor_next_includesFromDate() {
        SearchKey start = Cursor.start(SearchDirection.NEXT, D).key();
        var order = SearchKey.order(SearchDirection.NEXT);
        assertThat(order.compare(new SearchKey(D, 0, 0), start)).isPositive();
        assertThat(order.compare(new SearchKey(D.minusDays(1), 1, Long.MAX_VALUE), start)).isNegative();
    }

    @Test
    void startCursor_prev_excludesFromDate() {
        SearchKey start = Cursor.start(SearchDirection.PREV, D).key();
        var order = SearchKey.order(SearchDirection.PREV);
        assertThat(order.compare(new SearchKey(D, 0, 0), start)).isNegative();
        assertThat(order.compare(new SearchKey(D.minusDays(1), 0, 0), start)).isPositive();
    }

    @Test
    void window_coversOneYearInSearchDirection() {
        assertThat(Window.of(SearchDirection.NEXT, D)).isEqualTo(new Window(D, D.plusDays(364)));
        assertThat(Window.of(SearchDirection.PREV, D)).isEqualTo(new Window(D.minusDays(364), D));
    }

    @Test
    void escapeLike_escapesWildcards() {
        assertThat(TaskSearchService.escapeLike("50%_off\\")).isEqualTo("50\\%\\_off\\\\");
    }
}
