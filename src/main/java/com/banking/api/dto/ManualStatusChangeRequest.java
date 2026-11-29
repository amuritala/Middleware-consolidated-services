package com.banking.api.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ManualStatusChangeRequest {
    private String custacno;
    private String branch;
    private String since;
    private BigDecimal seqno;
    private String newstat;
    private String acstatndr1;
    private String acstatnocr;
    private String acstatfrozen;
    private String acstatdepost;
    private String acstatchgauto;
    private String dormant;
    private String fromstatus;
    private String nodr;
    private String acstatncr;
    private String acstatfrzn;
    private String acstatdepst;
}
