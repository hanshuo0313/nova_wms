package com.ruoyi.wms.domain.bo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 物料仓库分配保存参数
 */
@Data
public class ItemWarehouseBo {

    @NotNull(message = "SKU不能为空")
    private Long skuId;

    private String itemCode;

    private List<Row> rows;

    @Data
    public static class Row {
        private Long warehouseId;
        private String warehouseCode;
        private BigDecimal saftyStock;
        private String remark;
    }
}
