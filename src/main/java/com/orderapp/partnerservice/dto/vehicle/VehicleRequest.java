package com.orderapp.partnerservice.dto.vehicle;

import lombok.Data;

@Data
public class VehicleRequest {
    private String licensePlate;
    private String brand;
    private String model;
    private Integer year;
    private String color;
    private Integer seat;
    private String type; // MOTORBIKE, CAR...

    // URL ảnh (Client upload lên S3 trước rồi gửi link về đây)
    private String licenseImage;
    private String licenseImageBack;
    private String image;
}