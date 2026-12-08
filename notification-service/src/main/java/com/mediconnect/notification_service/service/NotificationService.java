package com.mediconnect.notification_service.service;

import com.mediconnect.notification_service.entity.Notification;
import com.mediconnect.notification_service.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public void saveNotification(Long userId, Long appointmentId, String message) {
        Notification notification = new Notification();

        notification.setUserId(userId);
        notification.setAppointmentId(appointmentId);
        notification.setMessage(message);

        notificationRepository.save(notification);
    }
}