package com.atwang.user.controller;

import com.atwang.product.bean.Address;
import com.atwang.user.common.R;
import com.atwang.user.dto.AddressDTO;
import com.atwang.user.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {

    @Autowired
    private AddressService addressService;

    @GetMapping
    public R<List<Address>> getAddresses(@RequestParam Long userId) {
        List<Address> addresses = addressService.getAddresses(userId);
        return R.success(addresses);
    }

    @GetMapping("/{id}")
    public R<Address> getAddressById(@RequestParam Long userId, @PathVariable Long id) {
        Address address = addressService.getAddress(userId, id);
        if (address == null) {
            return R.error("地址不存在");
        }
        return R.success(address);
    }

    @PostMapping
    public R<Address> addAddress(@RequestParam Long userId, @RequestBody AddressDTO dto) {
        Address address = new Address();
        address.setReceiverName(dto.getReceiverName());
        address.setPhone(dto.getPhone());
        address.setProvince(dto.getProvince());
        address.setCity(dto.getCity());
        address.setDistrict(dto.getDistrict());
        address.setDetail(dto.getDetail());
        address.setIsDefault(dto.getIsDefault());
        
        Address saved = addressService.addAddress(userId, address);
        return R.success("添加地址成功", saved);
    }

    @PutMapping("/{id}")
    public R<Address> updateAddress(@RequestParam Long userId, @PathVariable Long id, @RequestBody AddressDTO dto) {
        Address address = new Address();
        address.setReceiverName(dto.getReceiverName());
        address.setPhone(dto.getPhone());
        address.setProvince(dto.getProvince());
        address.setCity(dto.getCity());
        address.setDistrict(dto.getDistrict());
        address.setDetail(dto.getDetail());
        address.setIsDefault(dto.getIsDefault());
        
        Address updated = addressService.updateAddress(userId, id, address);
        if (updated == null) {
            return R.error("地址不存在");
        }
        return R.success("更新成功", updated);
    }

    @DeleteMapping("/{id}")
    public R<Void> deleteAddress(@RequestParam Long userId, @PathVariable Long id) {
        addressService.deleteAddress(userId, id);
        return R.success("删除成功", null);
    }

    @PutMapping("/{id}/default")
    public R<Address> setDefaultAddress(@RequestParam Long userId, @PathVariable Long id) {
        Address address = addressService.setDefaultAddress(userId, id);
        if (address == null) {
            return R.error("地址不存在");
        }
        return R.success("设为默认地址成功", address);
    }
}