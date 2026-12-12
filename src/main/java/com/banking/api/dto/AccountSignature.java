package com.banking.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.math.BigDecimal;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AccountSignature {
    private String branch;
    private String accNo;
    private String sigMsg;
    private String sigType;
    private BigDecimal approvalLimit;
    private String soloSufficient;
    private String recordStat;
}
