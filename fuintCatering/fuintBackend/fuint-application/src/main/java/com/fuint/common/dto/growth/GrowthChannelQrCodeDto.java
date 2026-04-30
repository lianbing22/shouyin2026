package com.fuint.common.dto.growth;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class GrowthChannelQrCodeDto implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("渠道名称")
    private String channelName;

    @ApiModelProperty("渠道编码")
    private String channelCode;

    @ApiModelProperty("小程序页面")
    private String path;

    @ApiModelProperty("启动参数")
    private String query;

    @ApiModelProperty("H5/URL Link")
    private String urlLink;

    @ApiModelProperty("海报二维码URL")
    private String posterQrUrl;

    @ApiModelProperty("二维码图片URL")
    private String qrCodeUrl;

    @ApiModelProperty("小程序链接")
    private String miniProgramUrl;

    @ApiModelProperty("过期时间")
    private Date expireTime;
}
