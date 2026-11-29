package com.banking.api.dto;

import lombok.Data;

@Data
public class TelephoneUpdateRequest {
    private String customer_no;
    private String telephone;
}
