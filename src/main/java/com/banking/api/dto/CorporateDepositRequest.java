package com.banking.api.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CorporateDepositRequest {
    private BigDecimal versionno;
    private BigDecimal eventseqno;
    private String brncde;
    private String prodcd;
    private String customernum;
    private String currency;
    private BigDecimal amount;
    private String contrefno;
    private String rolloverallowed;
    private String userrefno;
    private BigDecimal lcyamount;
    private String maturitytype;
    private String maincomp;
    private String cracc;
    private String crbrn;
    private BigDecimal tenor;
    private BigDecimal amtsttlacy;
    private String dbtacc;
    private String dbtbrn;
    /** ISO date/date-time string forwarded to the corporate deposit service. */
    private String originalstartdate;
    private String bookingdate;
    private String valuedate;
    private String maturitydate;
}
