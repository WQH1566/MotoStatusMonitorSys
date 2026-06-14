package com.example.motorcycle.config;

import com.example.motorcycle.entity.Alarm;
import com.example.motorcycle.entity.Vehicle;
import com.example.motorcycle.entity.VehicleData;
import com.example.motorcycle.repository.AlarmRepository;
import com.example.motorcycle.repository.VehicleRepository;
import com.example.motorcycle.repository.VehicleDataRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Random;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    private final VehicleRepository vehicleRepository;
    private final VehicleDataRepository vehicleDataRepository;
    private final AlarmRepository alarmRepository;
    private final Random random = new Random();

    public DataInitializer(VehicleRepository vehicleRepository, VehicleDataRepository vehicleDataRepository, AlarmRepository alarmRepository) {
        this.vehicleRepository = vehicleRepository;
        this.vehicleDataRepository = vehicleDataRepository;
        this.alarmRepository = alarmRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (vehicleRepository.count() == 0) {
            logger.info("初始化测试车辆数据...");
            
            Vehicle vehicle1 = new Vehicle();
            vehicle1.setVin("CFMOTO001");
            vehicle1.setPlateNumber("京A12345");
            vehicle1.setModel("450SR");
            vehicle1.setBrand("春风动力");
            vehicle1.setImageUrl("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 300 200'%3E%3Crect fill='%232a2a2a' width='300' height='200'/%3E%3Ctext x='150' y='100' text-anchor='middle' fill='%23ff6b6b' font-size='24' font-family='Arial'%3E%F0%9F%9B%B2 450SR%3C/text%3E%3Ctext x='150' y='130' text-anchor='middle' fill='%23888' font-size='14' font-family='Arial'%3E%E6%98%A5%E9%A3%8E%E5%8A%A8%E5%8A%9B%3C/text%3E%3C/svg%3E");
            vehicle1.setOwnerName("张三");
            vehicle1.setOwnerPhone("13800138001");
            vehicle1.setStatus("ACTIVE");
            vehicleRepository.save(vehicle1);

            Vehicle vehicle2 = new Vehicle();
            vehicle2.setVin("CFMOTO002");
            vehicle2.setPlateNumber("京B67890");
            vehicle2.setModel("800MT");
            vehicle2.setBrand("春风动力");
            vehicle2.setImageUrl("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 300 200'%3E%3Crect fill='%232a2a2a' width='300' height='200'/%3E%3Ctext x='150' y='100' text-anchor='middle' fill='%234ecdc4' font-size='24' font-family='Arial'%3E%F0%9F%9B%B2 800MT%3C/text%3E%3Ctext x='150' y='130' text-anchor='middle' fill='%23888' font-size='14' font-family='Arial'%3E%E6%98%A5%E9%A3%8E%E5%8A%A8%E5%8A%9B%3C/text%3E%3C/svg%3E");
            vehicle2.setOwnerName("李四");
            vehicle2.setOwnerPhone("13800138002");
            vehicle2.setStatus("ACTIVE");
            vehicleRepository.save(vehicle2);

            Vehicle vehicle3 = new Vehicle();
            vehicle3.setVin("CFMOTO003");
            vehicle3.setPlateNumber("京C11111");
            vehicle3.setModel("250NK");
            vehicle3.setBrand("春风动力");
            vehicle3.setImageUrl("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 300 200'%3E%3Crect fill='%232a2a2a' width='300' height='200'/%3E%3Ctext x='150' y='100' text-anchor='middle' fill='%23ffe66d' font-size='24' font-family='Arial'%3E%F0%9F%9B%B2 250NK%3C/text%3E%3Ctext x='150' y='130' text-anchor='middle' fill='%23888' font-size='14' font-family='Arial'%3E%E6%98%A5%E9%A3%8E%E5%8A%A8%E5%8A%9B%3C/text%3E%3C/svg%3E");
            vehicle3.setOwnerName("王五");
            vehicle3.setOwnerPhone("13800138003");
            vehicle3.setStatus("ACTIVE");
            vehicleRepository.save(vehicle3);

            Vehicle vehicle4 = new Vehicle();
            vehicle4.setVin("CFMOTO004");
            vehicle4.setPlateNumber("京D22222");
            vehicle4.setModel("650GT");
            vehicle4.setBrand("春风动力");
            vehicle4.setImageUrl("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 300 200'%3E%3Crect fill='%232a2a2a' width='300' height='200'/%3E%3Ctext x='150' y='100' text-anchor='middle' fill='%23a29bfe' font-size='24' font-family='Arial'%3E%F0%9F%9B%B2 650GT%3C/text%3E%3Ctext x='150' y='130' text-anchor='middle' fill='%23888' font-size='14' font-family='Arial'%3E%E6%98%A5%E9%A3%8E%E5%8A%A8%E5%8A%9B%3C/text%3E%3C/svg%3E");
            vehicle4.setOwnerName("赵六");
            vehicle4.setOwnerPhone("13800138004");
            vehicle4.setStatus("ACTIVE");
            vehicleRepository.save(vehicle4);

            logger.info("已初始化4辆测试车辆");
            
            // 为每辆车添加随机历史数据
            logger.info("正在生成随机历史数据...");
            generateRandomHistoryData(vehicle1, 20);
            generateRandomHistoryData(vehicle2, 15);
            generateRandomHistoryData(vehicle3, 25);
            generateRandomHistoryData(vehicle4, 18);
            logger.info("历史数据生成完成");
            
            // 为每辆车添加随机报警数据
            logger.info("正在生成随机报警数据...");
            generateRandomAlarms(vehicle1, 3);
            generateRandomAlarms(vehicle2, 5);
            generateRandomAlarms(vehicle3, 2);
            generateRandomAlarms(vehicle4, 4);
            logger.info("报警数据生成完成");
        }
    }
    
    private void generateRandomHistoryData(Vehicle vehicle, int count) {
        LocalDateTime now = LocalDateTime.now();
        for (int i = 0; i < count; i++) {
            VehicleData data = new VehicleData();
            data.setVehicleId(vehicle.getId());
            data.setSpeed(BigDecimal.valueOf(Math.round(random.nextDouble() * 120 * 100.0) / 100.0));  // 0-120 km/h
            data.setRpm(random.nextInt(8000) + 1000);  // 1000-9000 RPM
            data.setBatteryLevel(BigDecimal.valueOf(Math.round(random.nextDouble() * 100 * 100.0) / 100.0));  // 0-100%
            data.setWaterTemperature(BigDecimal.valueOf(Math.round((random.nextDouble() * 40 + 60) * 100.0) / 100.0));  // 60-100°C
            data.setFuelLevel(BigDecimal.valueOf(Math.round(random.nextDouble() * 100 * 100.0) / 100.0));  // 0-100%
            data.setLatitude(BigDecimal.valueOf(Math.round((39.9 + random.nextDouble() * 0.2) * 1000000.0) / 1000000.0));
            data.setLongitude(BigDecimal.valueOf(Math.round((116.3 + random.nextDouble() * 0.2) * 1000000.0) / 1000000.0));
            data.setTimestamp(now.minusMinutes(i * 5));  // 每5分钟一条数据
            
            vehicleDataRepository.save(data);
        }
    }
    
    private void generateRandomAlarms(Vehicle vehicle, int count) {
        String[] alarmTypes = {"SPEED_EXCEED", "LOW_BATTERY", "HIGH_TEMPERATURE", "LOW_FUEL", "OVER_RPM", "FAULT_CODE"};
        String[] alarmMessages = {
            "车速超过安全限制",
            "电量过低，请及时充电",
            "水温过高，建议停车检查",
            "油量不足，请及时加油",
            "发动机转速过高",
            "检测到故障代码"
        };
        String[] alarmLevels = {"WARNING", "CRITICAL", "INFO"};
        String[] alarmStatuses = {"ACTIVE", "RESOLVED"};
        
        LocalDateTime now = LocalDateTime.now();
        for (int i = 0; i < count; i++) {
            Alarm alarm = new Alarm();
            alarm.setVehicleId(vehicle.getId());
            
            int typeIndex = random.nextInt(alarmTypes.length);
            alarm.setType(alarmTypes[typeIndex]);
            alarm.setMessage(alarmMessages[typeIndex]);
            alarm.setLevel(alarmLevels[random.nextInt(alarmLevels.length)]);
            
            String status = alarmStatuses[random.nextInt(alarmStatuses.length)];
            alarm.setStatus(status);
            
            alarm.setCreatedAt(now.minusHours(random.nextInt(24)).minusMinutes(random.nextInt(60)));
            
            if ("RESOLVED".equals(status)) {
                alarm.setResolvedAt(alarm.getCreatedAt().plusMinutes(random.nextInt(60) + 5));
            }
            
            alarmRepository.save(alarm);
        }
    }
}
