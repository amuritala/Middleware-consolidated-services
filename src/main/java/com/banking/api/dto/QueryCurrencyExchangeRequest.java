package com.banking.api.dto;

import lombok.Data;

@Data
public class QueryCurrencyExchangeRequest {
    private String brncd;
    private String ccy1;
    private String ccy2;
}
