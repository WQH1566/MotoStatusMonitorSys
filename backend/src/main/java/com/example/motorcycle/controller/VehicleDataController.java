package com.example.motorcycle.controller;

import com.example.motorcycle.entity.VehicleData;
import com.example.motorcycle.service.VehicleDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/vehicle-data")
@CrossOrigin(origins = "*")
public class VehicleDataController {

    private final VehicleDataService vehicleDataService;

    @Autowired
    public VehicleDataController(VehicleDataService vehicleDataService) {
        this.vehicleDataService = vehicleDataService;
    }

    @GetMapping("/{vehicleId}/latest")
    public ResponseEntity<VehicleData> getLatestData(@PathVariable Long vehicleId) {
        VehicleData data = vehicleDataService.getLatestData(vehicleId);
        return data != null ? ResponseEntity.ok(data) : ResponseEntity.notFound().build();
    }

    @GetMapping("/{vehicleId}/history")
    public List<VehicleData> getHistoryData(
            @PathVariable Long vehicleId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        return vehicleDataService.getHistoryData(vehicleId, startTime, endTime);
    }

    @GetMapping("/{vehicleId}/history/all")
    public List<VehicleData> getAllHistoryData(@PathVariable Long vehicleId) {
        return vehicleDataService.getHistoryData(vehicleId, 
                LocalDateTime.now().minusDays(7), LocalDateTime.now());
    }
}
