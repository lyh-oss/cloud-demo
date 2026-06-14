package com.atwang.user.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddressDTO {

    private String receiverName;

    private String phone;

    private String province;

    private String city;

    private String district;

    private String detail;

    private Integer isDefault;
}