package com.fuint.common.dto.order;

import com.fuint.common.param.SettlementParam;
import lombok.Data;

@Data
public class ScanOrderCreateRequest extends SettlementParam {
    private Integer storeId;
    private Integer tableId;
    private String dineType;
}
