package com.householdwater.monitor.controller;

import com.householdwater.monitor.entity.Notification;
import com.householdwater.monitor.service.NotificationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/tank/{tankId}")
    public List<Notification> getNotifications(@PathVariable Long tankId) {
        return notificationService.getNotifications(tankId);
    }
}
