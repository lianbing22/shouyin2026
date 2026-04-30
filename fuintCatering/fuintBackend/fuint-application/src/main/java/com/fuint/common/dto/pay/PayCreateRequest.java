package com.fuint.common.dto.pay;

import lombok.Data;

@Data
public class PayCreateRequest {
    private Integer orderId;
    private String payChannel;
    private String payScene;
    private String openId;
}
