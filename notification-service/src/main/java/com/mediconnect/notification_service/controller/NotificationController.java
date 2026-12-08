package com.mediconnect.notification_service.controller;

import com.mediconnect.notification_service.entity.Notification;
import com.mediconnect.notification_service.repository.NotificationRepository;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationRepository notificationRepository;

    public NotificationController(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @GetMapping("/me")
    public Mono<List<Notification>> getMyNotifications(
            @RequestParam Long userId
    ) {
        return Mono.fromCallable(() ->
                notificationRepository.findByUserIdOrderByCreatedAtDesc(userId)
        ).subscribeOn(Schedulers.boundedElastic());
        /*return Mono.fromCallable(() ->
                notificationRepository.findByUserIdOrderByCreatedAtDesc(userId)
        );*/
    }
}