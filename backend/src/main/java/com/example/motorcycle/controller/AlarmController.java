package com.example.motorcycle.controller;

import com.example.motorcycle.entity.Alarm;
import com.example.motorcycle.service.AlarmService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alarms")
@CrossOrigin(origins = "*")
public class AlarmController {

    private final AlarmService alarmService;

    @Autowired
    public AlarmController(AlarmService alarmService) {
        this.alarmService = alarmService;
    }

    @GetMapping
public List<Alarm> getAllAlarms() {
    return alarmService.getAllAlarms();
}

    @GetMapping("/vehicle/{vehicleId}")
    public List<Alarm> getAlarmsByVehicle(@PathVariable Long vehicleId) {
        return alarmService.getAlarmsByVehicle(vehicleId);
    }

    @PutMapping("/{alarmId}/resolve")
    public ResponseEntity<Alarm> resolveAlarm(@PathVariable Long alarmId) {
        Alarm resolved = alarmService.resolveAlarm(alarmId);
        return resolved != null ? ResponseEntity.ok(resolved) : ResponseEntity.notFound().build();
    }
}
