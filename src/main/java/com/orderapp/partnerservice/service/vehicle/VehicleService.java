package com.orderapp.partnerservice.service.vehicle;

import com.orderapp.partnerservice.dto.vehicle.VehicleRequest;
import com.orderapp.partnerservice.dto.vehicle.VehicleResponse;
import java.util.List;

public interface VehicleService {
    List<VehicleResponse> getMyVehicles();
    VehicleResponse createVehicle(VehicleRequest request);
    VehicleResponse updateVehicle(String id, VehicleRequest request);
    void deleteVehicle(String id);
}