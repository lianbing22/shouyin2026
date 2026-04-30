package com.fuint.common.dto.table;

import lombok.Data;

@Data
public class TableResolveResult {
    private Integer storeId;
    private String storeName;
    private Integer tableId;
    private String tableName;
    private String status;
}
