package com.banking.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CustomerSignatureRequest {
    private String cifId;
    private String branch;
    private String cifSigName;
    private List<SignatureDetail> signatures;
    private List<AccountSignature> accounts;
}
