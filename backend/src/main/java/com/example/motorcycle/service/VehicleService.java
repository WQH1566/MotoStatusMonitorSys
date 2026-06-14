package com.example.motorcycle.service;

import com.example.motorcycle.entity.Vehicle;
import com.example.motorcycle.repository.VehicleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;

    @Autowired
    public VehicleService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    public List<Vehicle> getAllVehicles() {
        return vehicleRepository.findAll();
    }

    public Optional<Vehicle> getVehicleById(Long id) {
        return vehicleRepository.findById(id);
    }

    public Optional<Vehicle> getVehicleByVin(String vin) {
        return vehicleRepository.findByVin(vin);
    }

    public Vehicle createVehicle(Vehicle vehicle) {
        return vehicleRepository.save(vehicle);
    }

    public Vehicle updateVehicle(Long id, Vehicle vehicleDetails) {
        return vehicleRepository.findById(id).map(vehicle -> {
            if (vehicleDetails.getPlateNumber() != null) {
                vehicle.setPlateNumber(vehicleDetails.getPlateNumber());
            }
            if (vehicleDetails.getModel() != null) {
                vehicle.setModel(vehicleDetails.getModel());
            }
            if (vehicleDetails.getBrand() != null) {
                vehicle.setBrand(vehicleDetails.getBrand());
            }
            if (vehicleDetails.getImageUrl() != null) {
                vehicle.setImageUrl(vehicleDetails.getImageUrl());
            }
            if (vehicleDetails.getOwnerName() != null) {
                vehicle.setOwnerName(vehicleDetails.getOwnerName());
            }
            if (vehicleDetails.getOwnerPhone() != null) {
                vehicle.setOwnerPhone(vehicleDetails.getOwnerPhone());
            }
            if (vehicleDetails.getStatus() != null) {
                vehicle.setStatus(vehicleDetails.getStatus());
            }
            return vehicleRepository.save(vehicle);
        }).orElse(null);
    }

    public void deleteVehicle(Long id) {
        vehicleRepository.deleteById(id);
    }

    public List<Vehicle> getActiveVehicles() {
        return vehicleRepository.findByStatus("ACTIVE");
    }
}
