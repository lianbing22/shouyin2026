package com.fuint.common.dto.pay;

import lombok.Data;

import java.util.Map;

@Data
public class PayCreateResult {
    private String paySn;
    private String payChannel;
    private Map<String, Object> payParams;
}
