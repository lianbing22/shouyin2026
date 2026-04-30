package com.fuint.module.openApi.controller;

import com.fuint.common.service.ScanTableService;
import com.fuint.framework.web.BaseController;
import com.fuint.framework.web.ResponseObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.web.bind.annotation.*;

@Api(tags="扫码点单-桌码接口")
@RestController
@AllArgsConstructor(onConstructor_ = {@Lazy})
@RequestMapping(value = "/api/table")
public class ScanTableController extends BaseController {

    private ScanTableService scanTableService;

    @ApiOperation(value = "解析桌牌二维码")
    @RequestMapping(value = "/resolve", method = RequestMethod.GET)
    @CrossOrigin
    public ResponseObject resolve(@RequestParam("qrToken") String qrToken) {
        return getSuccessResult(scanTableService.resolve(qrToken));
    }
}
