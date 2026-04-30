package com.fuint.common.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fuint.common.dto.table.TableResolveResult;
import com.fuint.repository.mapper.StoreTableQrcodeMapper;
import com.fuint.repository.model.MtStore;
import com.fuint.repository.model.MtTable;
import com.fuint.repository.model.StoreTableQrcode;
import com.fuint.utils.StringUtil;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@AllArgsConstructor(onConstructor_ = {@Lazy})
public class ScanTableService {

    private StoreTableQrcodeMapper qrcodeMapper;

    private TableService tableService;

    private StoreService storeService;

    public TableResolveResult resolve(String qrToken) {
        if (StringUtil.isEmpty(qrToken)) {
            return status("INVALID");
        }
        LambdaQueryWrapper<StoreTableQrcode> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(StoreTableQrcode::getQrToken, qrToken).last("limit 1");
        StoreTableQrcode qrcode = qrcodeMapper.selectOne(wrapper);
        if (qrcode == null || qrcode.getStatus() == null || qrcode.getStatus() != 1) {
            return status("DISABLED");
        }
        if (qrcode.getExpireTime() != null && qrcode.getExpireTime().before(new Date())) {
            return status("EXPIRED");
        }
        MtTable table = tableService.queryTableById(qrcode.getTableId());
        if (table == null) {
            return status("INVALID");
        }
        MtStore store = storeService.queryStoreById(qrcode.getStoreId());
        TableResolveResult result = new TableResolveResult();
        result.setStoreId(qrcode.getStoreId());
        result.setStoreName(store == null ? "" : store.getName());
        result.setTableId(qrcode.getTableId());
        result.setTableName(StringUtil.isEmpty(qrcode.getTableName()) ? table.getCode() : qrcode.getTableName());
        result.setStatus("AVAILABLE");
        return result;
    }

    private TableResolveResult status(String status) {
        TableResolveResult result = new TableResolveResult();
        result.setStatus(status);
        return result;
    }
}
