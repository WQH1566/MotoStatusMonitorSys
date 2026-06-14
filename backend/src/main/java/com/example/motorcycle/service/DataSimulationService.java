package com.example.motorcycle.service;

import com.example.motorcycle.dto.VehicleDataDTO;
import com.example.motorcycle.entity.Vehicle;
import com.example.motorcycle.repository.VehicleRepository;
import com.example.motorcycle.service.VehicleDataService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
public class DataSimulationService {

    private static final Logger logger = LoggerFactory.getLogger(DataSimulationService.class);

    private final VehicleRepository vehicleRepository;
    private final MqttService mqttService;
    private final VehicleDataService vehicleDataService;
    
    private final Random random = new Random();
    private final Map<String, VehicleDataDTO> lastDataMap = new HashMap<>();

    @Autowired
    public DataSimulationService(VehicleRepository vehicleRepository, MqttService mqttService, 
                                  VehicleDataService vehicleDataService) {
        this.vehicleRepository = vehicleRepository;
        this.mqttService = mqttService;
        this.vehicleDataService = vehicleDataService;
    }

    @PostConstruct
    public void init() {
        List<Vehicle> vehicles = vehicleRepository.findAll();
        for (Vehicle vehicle : vehicles) {
            VehicleDataDTO initialData = createInitialData(vehicle.getVin());
            lastDataMap.put(vehicle.getVin(), initialData);
            // 保存初始数据到数据库
            try {
                vehicleDataService.processVehicleData(initialData);
            } catch (Exception e) {
                logger.warn("保存初始数据失败: {}", e.getMessage());
            }
        }
        logger.info("已初始化 {} 辆车的模拟数据", vehicles.size());
    }

    private VehicleDataDTO createInitialData(String vin) {
        VehicleDataDTO dto = new VehicleDataDTO();
        dto.setVin(vin);
        dto.setSpeed(BigDecimal.valueOf(random.nextDouble() * 120).setScale(2, RoundingMode.HALF_UP));
        dto.setRpm(random.nextInt(8000) + 1000);
        dto.setBatteryLevel(BigDecimal.valueOf(60 + random.nextDouble() * 40).setScale(2, RoundingMode.HALF_UP));
        dto.setWaterTemperature(BigDecimal.valueOf(60 + random.nextDouble() * 30).setScale(2, RoundingMode.HALF_UP));
        dto.setFuelLevel(BigDecimal.valueOf(30 + random.nextDouble() * 70).setScale(2, RoundingMode.HALF_UP));
        dto.setLatitude(BigDecimal.valueOf(39.9042 + (random.nextDouble() - 0.5) * 0.1).setScale(6, RoundingMode.HALF_UP));
        dto.setLongitude(BigDecimal.valueOf(116.4074 + (random.nextDouble() - 0.5) * 0.1).setScale(6, RoundingMode.HALF_UP));
        return dto;
    }

    @Scheduled(fixedRate = 2000)
    public void simulateData() {
        List<Vehicle> vehicles = vehicleRepository.findByStatus("ACTIVE");
        for (Vehicle vehicle : vehicles) {
            VehicleDataDTO lastData = lastDataMap.get(vehicle.getVin());
            if (lastData == null) {
                lastData = createInitialData(vehicle.getVin());
            }
            
            VehicleDataDTO newData = generateNextData(lastData);
            lastDataMap.put(vehicle.getVin(), newData);
            
            try {
                mqttService.publish(newData);
            } catch (Exception e) {
                logger.warn("发布模拟数据失败，直接保存到数据库: {}", e.getMessage());
                vehicleDataService.processVehicleData(newData);
            }
        }
    }

    private VehicleDataDTO generateNextData(VehicleDataDTO lastData) {
        VehicleDataDTO newData = new VehicleDataDTO();
        newData.setVin(lastData.getVin());
        
        double speedChange = (random.nextDouble() - 0.5) * 10;
        double newSpeed = Math.max(0, Math.min(150, lastData.getSpeed().doubleValue() + speedChange));
        newData.setSpeed(BigDecimal.valueOf(newSpeed).setScale(2, RoundingMode.HALF_UP));
        
        int rpmChange = random.nextInt(500) - 250;
        int newRpm = Math.max(800, Math.min(12000, lastData.getRpm() + rpmChange));
        newData.setRpm(newRpm);
        
        double batteryChange = (random.nextDouble() - 0.5) * 2;
        double newBattery = Math.max(0, Math.min(100, lastData.getBatteryLevel().doubleValue() + batteryChange));
        newData.setBatteryLevel(BigDecimal.valueOf(newBattery).setScale(2, RoundingMode.HALF_UP));
        
        double tempChange = (random.nextDouble() - 0.5) * 5;
        double newTemp = Math.max(40, Math.min(120, lastData.getWaterTemperature().doubleValue() + tempChange));
        newData.setWaterTemperature(BigDecimal.valueOf(newTemp).setScale(2, RoundingMode.HALF_UP));
        
        double fuelChange = -random.nextDouble() * 0.5;
        double newFuel = Math.max(0, lastData.getFuelLevel().doubleValue() + fuelChange);
        newData.setFuelLevel(BigDecimal.valueOf(newFuel).setScale(2, RoundingMode.HALF_UP));
        
        double latChange = (random.nextDouble() - 0.5) * 0.0001;
        double newLat = Math.max(39.8, Math.min(40.0, lastData.getLatitude().doubleValue() + latChange));
        newData.setLatitude(BigDecimal.valueOf(newLat).setScale(6, RoundingMode.HALF_UP));
        
        double lngChange = (random.nextDouble() - 0.5) * 0.0001;
        double newLng = Math.max(116.3, Math.min(116.5, lastData.getLongitude().doubleValue() + lngChange));
        newData.setLongitude(BigDecimal.valueOf(newLng).setScale(6, RoundingMode.HALF_UP));
        
        return newData;
    }
}
