package com.orderapp.partnerservice.controller.address;

import com.orderapp.partnerservice.dto.address.AddressRequest;
import com.orderapp.partnerservice.dto.address.AddressResponse;
import com.orderapp.partnerservice.service.address.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/address")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    // 3.1. Lấy danh sách địa chỉ
    @GetMapping
    public ResponseEntity<List<AddressResponse>> getAddresses() {
        return ResponseEntity.ok(addressService.getMyAddresses());
    }

    // 3.2. Tạo địa chỉ mới
    @PostMapping
    public ResponseEntity<AddressResponse> createAddress(@RequestBody AddressRequest request) {
        return ResponseEntity.ok(addressService.createAddress(request));
    }

    // 3.3. Cập nhật địa chỉ
    @PatchMapping("/{id}")
    public ResponseEntity<AddressResponse> updateAddress(
            @PathVariable String id,
            @RequestBody AddressRequest request
    ) {
        return ResponseEntity.ok(addressService.updateAddress(id, request));
    }

    // 3.4. Xóa địa chỉ
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAddress(@PathVariable String id) {
        addressService.deleteAddress(id);
        return ResponseEntity.ok("Xóa địa chỉ thành công");
    }
}