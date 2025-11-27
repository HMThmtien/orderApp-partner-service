package com.orderapp.partnerservice.service.address;

import com.orderapp.partnerservice.dto.address.AddressRequest;
import com.orderapp.partnerservice.dto.address.AddressResponse;
import java.util.List;

public interface AddressService {
    List<AddressResponse> getMyAddresses();

    AddressResponse createAddress(AddressRequest request);

    AddressResponse updateAddress(String id, AddressRequest request);

    void deleteAddress(String id);
}