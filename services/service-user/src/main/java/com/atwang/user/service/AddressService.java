package com.atwang.user.service;

import com.atwang.product.bean.Address;

import java.util.List;

public interface AddressService {

    List<Address> getAddresses(Long userId);

    Address getAddress(Long userId, Long addressId);

    Address addAddress(Long userId, Address address);

    Address updateAddress(Long userId, Long addressId, Address address);

    void deleteAddress(Long userId, Long addressId);

    Address setDefaultAddress(Long userId, Long addressId);
}