package com.atwang.user.service.impl;

import com.atwang.product.bean.Address;
import com.atwang.user.repository.AddressRepository;
import com.atwang.user.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class AddressServiceImpl implements AddressService {

    @Autowired
    private AddressRepository addressRepository;

    @Override
    public List<Address> getAddresses(Long userId) {
        return addressRepository.findByUserIdOrderByIsDefaultDescCreatedAtDesc(userId);
    }

    @Override
    public Address getAddress(Long userId, Long addressId) {
        return addressRepository.findByUserIdAndId(userId, addressId).orElse(null);
    }

    @Override
    @Transactional
    public Address addAddress(Long userId, Address address) {
        address.setUserId(userId);
        
        if (address.getIsDefault() == null) {
            address.setIsDefault(0);
        }
        
        if (address.getIsDefault() == 1) {
            clearDefaultAddress(userId);
        } else {
            long count = addressRepository.countByUserId(userId);
            if (count == 0) {
                address.setIsDefault(1);
            }
        }
        
        return addressRepository.save(address);
    }

    @Override
    @Transactional
    public Address updateAddress(Long userId, Long addressId, Address address) {
        Optional<Address> existingOpt = addressRepository.findByUserIdAndId(userId, addressId);
        if (existingOpt.isEmpty()) {
            return null;
        }
        
        Address existing = existingOpt.get();
        
        if (address.getReceiverName() != null) {
            existing.setReceiverName(address.getReceiverName());
        }
        if (address.getPhone() != null) {
            existing.setPhone(address.getPhone());
        }
        if (address.getProvince() != null) {
            existing.setProvince(address.getProvince());
        }
        if (address.getCity() != null) {
            existing.setCity(address.getCity());
        }
        if (address.getDistrict() != null) {
            existing.setDistrict(address.getDistrict());
        }
        if (address.getDetail() != null) {
            existing.setDetail(address.getDetail());
        }
        if (address.getIsDefault() != null) {
            if (address.getIsDefault() == 1 && existing.getIsDefault() != 1) {
                clearDefaultAddress(userId);
            }
            existing.setIsDefault(address.getIsDefault());
        }
        
        return addressRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteAddress(Long userId, Long addressId) {
        addressRepository.deleteByUserIdAndId(userId, addressId);
    }

    @Override
    @Transactional
    public Address setDefaultAddress(Long userId, Long addressId) {
        clearDefaultAddress(userId);
        
        Optional<Address> addressOpt = addressRepository.findByUserIdAndId(userId, addressId);
        if (addressOpt.isEmpty()) {
            return null;
        }
        
        Address address = addressOpt.get();
        address.setIsDefault(1);
        return addressRepository.save(address);
    }

    private void clearDefaultAddress(Long userId) {
        Optional<Address> defaultAddress = addressRepository.findByUserIdAndIsDefault(userId, 1);
        defaultAddress.ifPresent(address -> {
            address.setIsDefault(0);
            addressRepository.save(address);
        });
    }
}