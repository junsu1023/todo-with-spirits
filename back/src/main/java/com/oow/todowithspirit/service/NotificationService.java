package com.oow.todowithspirit.service;

import com.oow.todowithspirit.common.exception.ApiException;
import com.oow.todowithspirit.common.exception.ErrorCode;
import com.oow.todowithspirit.domain.notification.Notification;
import com.oow.todowithspirit.domain.notification.NotificationCursor;
import com.oow.todowithspirit.domain.notification.NotificationRepository;
import com.oow.todowithspirit.dto.notification.NotificationPageResponse;
import com.oow.todowithspirit.dto.notification.NotificationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    @Transactional(readOnly = true)
    public NotificationPageResponse getNotifications(Long userId, int size, String cursor) {
        if (size < 1) {
            throw new ApiException(ErrorCode.INVALID_PARAMETER, "size", "size must be at least 1");
        }

        PageRequest pageRequest = PageRequest.of(0, size + 1);
        List<Notification> rows;
        if (cursor == null) {
            rows = notificationRepository.findFirstPage(userId, pageRequest);
        } else {
            NotificationCursor decoded = NotificationCursor.decode(cursor);
            rows = notificationRepository.findNextPage(userId, decoded.createdAt(), decoded.id(), pageRequest);
        }

        boolean hasNext = rows.size() > size;
        List<Notification> page = hasNext ? rows.subList(0, size) : rows;

        String nextCursor = hasNext
                ? NotificationCursor.of(page.get(page.size() - 1)).encode()
                : null;

        return NotificationPageResponse.builder()
                .content(page.stream().map(NotificationResponse::from).toList())
                .nextCursor(nextCursor)
                .hasNext(hasNext)
                .build();
    }

    @Transactional
    public void markAsRead(Long userId, Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Notification not found"));

        if (!notification.getUserId().equals(userId)) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "You do not own this notification");
        }

        notification.markAsRead();
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        notificationRepository.markAllAsRead(userId, LocalDateTime.now());
    }
}