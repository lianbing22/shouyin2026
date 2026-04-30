package com.fuint.module.openApi.controller;

import com.fuint.common.dto.order.ScanOrderCreateRequest;
import com.fuint.common.enums.OrderModeEnum;
import com.fuint.common.enums.OrderTypeEnum;
import com.fuint.common.enums.PayTypeEnum;
import com.fuint.common.enums.YesOrNoEnum;
import com.fuint.common.service.OrderService;
import com.fuint.common.service.ScanPayService;
import com.fuint.framework.exception.BusinessCheckException;
import com.fuint.framework.web.BaseController;
import com.fuint.framework.web.ResponseObject;
import com.fuint.utils.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@Api(tags="扫码点单-订单接口")
@RestController
@AllArgsConstructor(onConstructor_ = {@Lazy})
@RequestMapping(value = "/api/order")
public class ScanOrderController extends BaseController {

    private OrderService orderService;

    private ScanPayService scanPayService;

    @ApiOperation(value = "创建扫码点单订单")
    @RequestMapping(value = "/create", method = RequestMethod.POST)
    @CrossOrigin
    public ResponseObject create(HttpServletRequest request, @RequestBody ScanOrderCreateRequest param) throws BusinessCheckException {
        if (param.getTableId() == null || param.getTableId() <= 0) {
            return getFailureResult(201, "桌台不能为空");
        }
        if (StringUtil.isEmpty(param.getType())) {
            param.setType(OrderTypeEnum.GOODS.getKey());
        }
        if (StringUtil.isEmpty(param.getPayType())) {
            param.setPayType(PayTypeEnum.JSAPI.getKey());
        }
        if (StringUtil.isEmpty(param.getOrderMode())) {
            param.setOrderMode(OrderModeEnum.ONESELF.getKey());
        }
        if (StringUtil.isEmpty(param.getIsWechat())) {
            param.setIsWechat(YesOrNoEnum.YES.getKey());
        }
        Map<String, Object> result = orderService.doSettle(request, param);
        return getSuccessResult(result);
    }

    @ApiOperation(value = "查询订单支付状态")
    @RequestMapping(value = "/pay-status", method = RequestMethod.GET)
    @CrossOrigin
    public ResponseObject payStatus(@RequestParam("orderId") Integer orderId) {
        return getSuccessResult(scanPayService.getPayStatus(orderId));
    }
}
