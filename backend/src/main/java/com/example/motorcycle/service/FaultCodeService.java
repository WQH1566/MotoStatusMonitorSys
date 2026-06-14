package com.example.motorcycle.service;

import com.example.motorcycle.entity.FaultCode;
import com.example.motorcycle.repository.FaultCodeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FaultCodeService {

    private final FaultCodeRepository faultCodeRepository;

    @Autowired
    public FaultCodeService(FaultCodeRepository faultCodeRepository) {
        this.faultCodeRepository = faultCodeRepository;
    }

    public List<FaultCode> getFaultCodesByVehicle(Long vehicleId) {
        return faultCodeRepository.findByVehicleId(vehicleId);
    }

    public List<FaultCode> getActiveFaultCodes(Long vehicleId) {
        return faultCodeRepository.findByVehicleIdAndStatus(vehicleId, "ACTIVE");
    }

    public FaultCode createFaultCode(FaultCode faultCode) {
        return faultCodeRepository.save(faultCode);
    }

    public FaultCode resolveFaultCode(Long faultCodeId) {
        return faultCodeRepository.findById(faultCodeId).map(faultCode -> {
            faultCode.setStatus("RESOLVED");
            faultCode.setResolvedAt(LocalDateTime.now());
            return faultCodeRepository.save(faultCode);
        }).orElse(null);
    }

    public Page<FaultCode> getFaultCodesPaged(Long vehicleId, Pageable pageable) {
        return faultCodeRepository.findByVehicleIdOrderByCreatedAtDesc(vehicleId, pageable);
    }

    public List<FaultCode> getAllActiveFaultCodes() {
        return faultCodeRepository.findByStatus("ACTIVE");
    }
}
