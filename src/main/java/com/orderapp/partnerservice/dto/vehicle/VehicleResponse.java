package com.orderapp.partnerservice.dto.vehicle;

import lombok.Data;

@Data
public class VehicleResponse {
    private String id;
    private String licensePlate;
    private String brand;
    private String model;
    private Integer year;
    private String color;
    private Integer seat;
    private String type;   // Trả về String của Enum
    private String status; // Trả về String của Enum
    private String licenseImage;
    private String licenseImageBack;
    private String image;
}