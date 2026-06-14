package com.example.motorcycle.service;

import com.example.motorcycle.entity.Alarm;
import com.example.motorcycle.entity.Vehicle;
import com.example.motorcycle.repository.AlarmRepository;
import com.example.motorcycle.repository.VehicleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AlarmService {

    private static final Logger logger = LoggerFactory.getLogger(AlarmService.class);

    private static final BigDecimal SPEED_THRESHOLD = BigDecimal.valueOf(120);
    private static final BigDecimal TEMP_THRESHOLD = BigDecimal.valueOf(100);
    private static final BigDecimal BATTERY_THRESHOLD = BigDecimal.valueOf(20);
    private static final BigDecimal FUEL_THRESHOLD = BigDecimal.valueOf(10);

    private final AlarmRepository alarmRepository;
    private final VehicleRepository vehicleRepository;

    @Autowired
    public AlarmService(AlarmRepository alarmRepository, VehicleRepository vehicleRepository) {
        this.alarmRepository = alarmRepository;
        this.vehicleRepository = vehicleRepository;
    }

    public void checkAndCreateAlarms(Long vehicleId, BigDecimal speed, BigDecimal batteryLevel, 
                                     BigDecimal waterTemperature, BigDecimal fuelLevel) {
        checkSpeedAlarm(vehicleId, speed);
        checkTemperatureAlarm(vehicleId, waterTemperature);
        checkBatteryAlarm(vehicleId, batteryLevel);
        checkFuelAlarm(vehicleId, fuelLevel);
    }

    private void checkSpeedAlarm(Long vehicleId, BigDecimal speed) {
        if (speed != null && speed.compareTo(SPEED_THRESHOLD) > 0) {
            createAlarm(vehicleId, "OVERSPEED", 
                    String.format("超速报警: 当前车速 %.2f km/h，超过阈值 %s km/h", speed, SPEED_THRESHOLD),
                    "CRITICAL");
        }
    }

    private void checkTemperatureAlarm(Long vehicleId, BigDecimal waterTemperature) {
        if (waterTemperature != null && waterTemperature.compareTo(TEMP_THRESHOLD) > 0) {
            createAlarm(vehicleId, "HIGH_TEMPERATURE",
                    String.format("高温报警: 当前水温 %.2f°C，超过阈值 %s°C", waterTemperature, TEMP_THRESHOLD),
                    "CRITICAL");
        }
    }

    private void checkBatteryAlarm(Long vehicleId, BigDecimal batteryLevel) {
        if (batteryLevel != null && batteryLevel.compareTo(BATTERY_THRESHOLD) < 0) {
            createAlarm(vehicleId, "LOW_BATTERY",
                    String.format("低电量报警: 当前电量 %.2f%%，低于阈值 %s%%", batteryLevel, BATTERY_THRESHOLD),
                    "WARNING");
        }
    }

    private void checkFuelAlarm(Long vehicleId, BigDecimal fuelLevel) {
        if (fuelLevel != null && fuelLevel.compareTo(FUEL_THRESHOLD) < 0) {
            createAlarm(vehicleId, "LOW_FUEL",
                    String.format("低油量报警: 当前油量 %.2f%%，低于阈值 %s%%", fuelLevel, FUEL_THRESHOLD),
                    "WARNING");
        }
    }

    private void createAlarm(Long vehicleId, String type, String message, String level) {
        List<Alarm> activeAlarms = alarmRepository.findByVehicleIdAndStatus(vehicleId, "ACTIVE");
        boolean exists = activeAlarms.stream()
                .anyMatch(a -> a.getType().equals(type) && a.getStatus().equals("ACTIVE"));
        
        if (!exists) {
            Alarm alarm = new Alarm();
            alarm.setVehicleId(vehicleId);
            alarm.setType(type);
            alarm.setMessage(message);
            alarm.setLevel(level);
            alarm.setStatus("ACTIVE");
            alarmRepository.save(alarm);
            logger.warn("创建报警: {} - {}", type, message);
        }
    }

    public List<Alarm> getAlarmsByVehicle(Long vehicleId) {
        return alarmRepository.findByVehicleId(vehicleId);
    }

    public List<Alarm> getAllAlarms() {
    return alarmRepository.findAll();
}

public List<Alarm> getActiveAlarms() {
    return alarmRepository.findByStatus("ACTIVE");
}

    public Alarm resolveAlarm(Long alarmId) {
        return alarmRepository.findById(alarmId).map(alarm -> {
            alarm.setStatus("RESOLVED");
            alarm.setResolvedAt(LocalDateTime.now());
            return alarmRepository.save(alarm);
        }).orElse(null);
    }
}
