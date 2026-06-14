package com.example.motorcycle.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VehicleDataDTO {
    private String vin;
    private BigDecimal speed;
    private Integer rpm;
    private BigDecimal batteryLevel;
    private BigDecimal waterTemperature;
    private BigDecimal fuelLevel;
    private BigDecimal latitude;
    private BigDecimal longitude;
}
