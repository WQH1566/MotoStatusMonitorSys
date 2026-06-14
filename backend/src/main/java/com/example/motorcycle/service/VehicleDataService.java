package com.example.motorcycle.service;

import com.example.motorcycle.dto.VehicleDataDTO;
import com.example.motorcycle.entity.Vehicle;
import com.example.motorcycle.entity.VehicleData;
import com.example.motorcycle.repository.VehicleDataRepository;
import com.example.motorcycle.repository.VehicleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class VehicleDataService {

    private static final Logger logger = LoggerFactory.getLogger(VehicleDataService.class);

    private final VehicleDataRepository vehicleDataRepository;
    private final VehicleRepository vehicleRepository;
    private final AlarmService alarmService;

    @Autowired
    public VehicleDataService(VehicleDataRepository vehicleDataRepository, 
                              VehicleRepository vehicleRepository,
                              AlarmService alarmService) {
        this.vehicleDataRepository = vehicleDataRepository;
        this.vehicleRepository = vehicleRepository;
        this.alarmService = alarmService;
    }

    public void processVehicleData(VehicleDataDTO dto) {
        vehicleRepository.findByVin(dto.getVin()).ifPresent(vehicle -> {
            VehicleData data = new VehicleData();
            data.setVehicleId(vehicle.getId());
            data.setSpeed(dto.getSpeed());
            data.setRpm(dto.getRpm());
            data.setBatteryLevel(dto.getBatteryLevel());
            data.setWaterTemperature(dto.getWaterTemperature());
            data.setFuelLevel(dto.getFuelLevel());
            data.setLatitude(dto.getLatitude());
            data.setLongitude(dto.getLongitude());
            data.setTimestamp(LocalDateTime.now());
            
            vehicleDataRepository.save(data);
            logger.debug("保存车辆数据: VIN={}, Speed={}", dto.getVin(), dto.getSpeed());
            
            alarmService.checkAndCreateAlarms(vehicle.getId(), dto.getSpeed(), 
                    dto.getBatteryLevel(), dto.getWaterTemperature(), dto.getFuelLevel());
        });
    }

    public VehicleData getLatestData(Long vehicleId) {
        return vehicleDataRepository.findLatestByVehicleId(vehicleId);
    }

    public List<VehicleData> getHistoryData(Long vehicleId, LocalDateTime startTime, LocalDateTime endTime) {
        return vehicleDataRepository.findByVehicleIdAndTimestampBetweenOrderByTimestampDesc(vehicleId, startTime, endTime);
    }

    public Page<VehicleData> getHistoryDataPaged(Long vehicleId, Pageable pageable) {
        return vehicleDataRepository.findByVehicleIdOrderByTimestampDesc(vehicleId, pageable);
    }
}
