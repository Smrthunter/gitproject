package com.householdwater.monitor.service;

import com.householdwater.monitor.entity.Notification;
import com.householdwater.monitor.entity.Tank;
import com.householdwater.monitor.repository.NotificationRepository;
import com.householdwater.monitor.repository.TankRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final TankRepository tankRepository;

    public NotificationService(NotificationRepository notificationRepository,
                               TankRepository tankRepository) {
        this.notificationRepository = notificationRepository;
        this.tankRepository = tankRepository;
    }

    public void checkWaterLevel(Tank tank) {
        double percentage = tank.getWaterPercentage();

        if (percentage <= 15) {
            createAlert(tank, "CRITICAL",
                    "CRITICAL: " + tank.getTankName()
                    + " has only " + String.format("%.1f", percentage)
                    + "% water remaining. Immediate refill required.");

        } else if (percentage <= 30) {
            createAlert(tank, "LOW",
                    "LOW WATER ALERT: " + tank.getTankName()
                    + " has only " + String.format("%.1f", percentage)
                    + "% water remaining. Please plan a refill.");
        }
    }

    private void createAlert(Tank tank, String type, String message) {
        List<Notification> recent =
                notificationRepository.findByTankIdOrderByCreatedAtDesc(
                        tank.getId());

        if (!recent.isEmpty() &&
                recent.get(0).getNotificationType().equals(type) &&
                recent.get(0).getStatus().equals("SIMULATED_SENT")) {
            return;
        }

        Notification notification = new Notification();
        notification.setTankId(tank.getId());
        notification.setRecipient("SIMULATED_RECIPIENT");
        notification.setMessage(message);
        notification.setNotificationType(type);
        notification.setStatus("SIMULATED_SENT");

        notificationRepository.save(notification);

        System.out.println("[SIMULATED SMS] " + message);
    }

    public List<Notification> getNotifications(Long tankId) {
        return notificationRepository
                .findByTankIdOrderByCreatedAtDesc(tankId);
    }
}
