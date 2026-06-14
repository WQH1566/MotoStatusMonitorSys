package com.example.motorcycle.controller;

import com.example.motorcycle.entity.FaultCode;
import com.example.motorcycle.service.FaultCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fault-codes")
@CrossOrigin(origins = "*")
public class FaultCodeController {

    private final FaultCodeService faultCodeService;

    @Autowired
    public FaultCodeController(FaultCodeService faultCodeService) {
        this.faultCodeService = faultCodeService;
    }

    @GetMapping("/vehicle/{vehicleId}")
    public List<FaultCode> getFaultCodesByVehicle(@PathVariable Long vehicleId) {
        return faultCodeService.getFaultCodesByVehicle(vehicleId);
    }

    @GetMapping("/vehicle/{vehicleId}/active")
    public List<FaultCode> getActiveFaultCodes(@PathVariable Long vehicleId) {
        return faultCodeService.getActiveFaultCodes(vehicleId);
    }

    @GetMapping("/active")
    public List<FaultCode> getAllActiveFaultCodes() {
        return faultCodeService.getAllActiveFaultCodes();
    }

    @PostMapping
    public FaultCode createFaultCode(@RequestBody FaultCode faultCode) {
        return faultCodeService.createFaultCode(faultCode);
    }

    @PutMapping("/{faultCodeId}/resolve")
    public ResponseEntity<FaultCode> resolveFaultCode(@PathVariable Long faultCodeId) {
        FaultCode resolved = faultCodeService.resolveFaultCode(faultCodeId);
        return resolved != null ? ResponseEntity.ok(resolved) : ResponseEntity.notFound().build();
    }
}
