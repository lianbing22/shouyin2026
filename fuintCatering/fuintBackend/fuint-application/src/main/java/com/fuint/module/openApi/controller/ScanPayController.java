package com.fuint.module.openApi.controller;

import com.fuint.common.dto.pay.PayCreateRequest;
import com.fuint.common.service.ScanPayService;
import com.fuint.framework.exception.BusinessCheckException;
import com.fuint.framework.web.BaseController;
import com.fuint.framework.web.ResponseObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

@Api(tags="扫码点单-支付接口")
@RestController
@AllArgsConstructor(onConstructor_ = {@Lazy})
@RequestMapping(value = "/api/pay")
public class ScanPayController extends BaseController {

    private ScanPayService scanPayService;

    @ApiOperation(value = "创建微信支付单")
    @RequestMapping(value = "/create", method = RequestMethod.POST)
    @CrossOrigin
    public ResponseObject create(@RequestBody PayCreateRequest request) throws BusinessCheckException {
        return getSuccessResult(scanPayService.createWechatPay(request));
    }

    @ApiOperation(value = "DaxPay支付回调")
    @RequestMapping(value = "/notify/daxpay", method = RequestMethod.POST)
    @CrossOrigin
    public String notify(@RequestBody String body, HttpServletRequest request) throws Exception {
        return scanPayService.handleDaxPayNotify(body, headers(request));
    }

    private Map<String, String> headers(HttpServletRequest request) {
        Map<String, String> headers = new HashMap<>();
        Enumeration<String> names = request.getHeaderNames();
        for (String name : Collections.list(names)) {
            headers.put(name, request.getHeader(name));
        }
        return headers;
    }
}
