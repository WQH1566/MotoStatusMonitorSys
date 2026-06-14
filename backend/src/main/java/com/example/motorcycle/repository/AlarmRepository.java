package com.example.motorcycle.repository;

import com.example.motorcycle.entity.Alarm;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlarmRepository extends JpaRepository<Alarm, Long> {
    List<Alarm> findByVehicleId(Long vehicleId);
    List<Alarm> findByVehicleIdAndStatus(Long vehicleId, String status);
    Page<Alarm> findByVehicleIdOrderByCreatedAtDesc(Long vehicleId, Pageable pageable);
    List<Alarm> findByStatus(String status);
    List<Alarm> findByLevel(String level);
}
