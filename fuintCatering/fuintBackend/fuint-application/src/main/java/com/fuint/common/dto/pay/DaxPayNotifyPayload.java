package com.fuint.common.dto.pay;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class DaxPayNotifyPayload {
    private String paySn;
    private String bizOrderNo;
    private String daxTradeNo;
    private String channelTradeNo;
    private BigDecimal amount;
    private String status;
    private Date paidTime;
}
