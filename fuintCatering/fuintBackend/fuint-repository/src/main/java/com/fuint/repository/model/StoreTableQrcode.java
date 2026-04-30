package com.fuint.repository.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
@TableName("store_table_qrcode")
@ApiModel(value = "StoreTableQrcode对象", description = "桌牌二维码表")
public class StoreTableQrcode implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("自增ID")
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    private Integer storeId;

    private Integer tableId;

    private String tableName;

    private String qrToken;

    private String qrUrl;

    private Integer status;

    private Date expireTime;

    private Date createTime;

    private Date updateTime;
}
