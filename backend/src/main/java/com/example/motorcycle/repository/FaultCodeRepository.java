package com.example.motorcycle.repository;

import com.example.motorcycle.entity.FaultCode;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FaultCodeRepository extends JpaRepository<FaultCode, Long> {
    List<FaultCode> findByVehicleId(Long vehicleId);
    List<FaultCode> findByVehicleIdAndStatus(Long vehicleId, String status);
    Page<FaultCode> findByVehicleIdOrderByCreatedAtDesc(Long vehicleId, Pageable pageable);
    List<FaultCode> findByStatus(String status);
}
