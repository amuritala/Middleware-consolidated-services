package com.banking.api.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class QueryManualStatusChangeRequest {
    private String custacno;
    private String branch;
    private String since;
    private BigDecimal seqno;
}
