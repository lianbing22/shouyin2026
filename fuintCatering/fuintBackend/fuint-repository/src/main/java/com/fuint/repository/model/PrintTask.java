package com.fuint.repository.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
@TableName("print_task")
@ApiModel(value = "PrintTask对象", description = "支付后打印任务表")
public class PrintTask implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    private Integer orderId;

    private String printType;

    private String status;

    private Integer retryCount;

    private String lastError;

    private Date createTime;

    private Date updateTime;
}
