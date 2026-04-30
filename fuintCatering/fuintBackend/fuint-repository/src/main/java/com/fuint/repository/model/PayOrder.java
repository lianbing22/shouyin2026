package com.fuint.repository.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("pay_order")
@ApiModel(value = "PayOrder对象", description = "DaxPay支付订单表")
public class PayOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("自增ID")
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    private Integer orderId;

    private String orderSn;

    private String paySn;

    private String daxTradeNo;

    private String channelTradeNo;

    private String payChannel;

    private String payScene;

    private BigDecimal amount;

    private String status;

    private Integer notifyStatus;

    private String rawNotify;

    private Date paidTime;

    private Date createTime;

    private Date updateTime;
}
