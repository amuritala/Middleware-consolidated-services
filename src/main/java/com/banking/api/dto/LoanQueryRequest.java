package com.banking.api.dto;

import lombok.Data;

@Data
public class LoanQueryRequest {
    private String accno;
    private String brn;
    private String userrefno;
}
