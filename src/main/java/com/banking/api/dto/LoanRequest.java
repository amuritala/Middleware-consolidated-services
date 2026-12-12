package com.banking.api.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class LoanRequest {
    private String accno;
    private String brn;
    private String prod;
    private String custid;
    private String ccy;
    private BigDecimal amtfinanced;
    private BigDecimal amtdsbr;
    private String userrefno;
    /** ISO date/date-time string forwarded to the flex loan service. */
    private String valdt;
    private String matdt;
    private String amortized;
    private String crprodac;
    private String drprodac;
}
