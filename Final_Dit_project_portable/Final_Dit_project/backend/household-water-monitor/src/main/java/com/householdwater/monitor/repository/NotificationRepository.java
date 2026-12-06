package com.householdwater.monitor.repository;

import com.householdwater.monitor.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByTankIdOrderByCreatedAtDesc(Long tankId);
}
