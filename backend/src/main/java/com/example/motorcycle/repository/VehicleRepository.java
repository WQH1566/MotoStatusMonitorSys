package com.example.motorcycle.repository;

import com.example.motorcycle.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    Optional<Vehicle> findByVin(String vin);
    Optional<Vehicle> findByPlateNumber(String plateNumber);
    List<Vehicle> findByStatus(String status);
    List<Vehicle> findByOwnerNameContaining(String ownerName);
}
