package com.example.motorcycle.repository;

import com.example.motorcycle.entity.VehicleData;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VehicleDataRepository extends JpaRepository<VehicleData, Long> {
    List<VehicleData> findByVehicleIdOrderByTimestampDesc(Long vehicleId);
    
    Page<VehicleData> findByVehicleIdOrderByTimestampDesc(Long vehicleId, Pageable pageable);
    
    List<VehicleData> findByVehicleIdAndTimestampBetweenOrderByTimestampDesc(
            Long vehicleId, LocalDateTime startTime, LocalDateTime endTime);
    
    @Query("SELECT v FROM VehicleData v WHERE v.vehicleId = :vehicleId ORDER BY v.timestamp DESC LIMIT 1")
    VehicleData findLatestByVehicleId(@Param("vehicleId") Long vehicleId);
}
