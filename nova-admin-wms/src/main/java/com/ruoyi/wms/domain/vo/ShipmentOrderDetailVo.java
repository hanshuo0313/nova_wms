package com.ruoyi.wms.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.wms.domain.entity.ShipmentOrderDetail;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 鍑哄簱鍗曡鎯呰鍥惧璞?wms_shipment_order_detail
 *
 * @author zcc
 * @date 2024-08-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ExcelIgnoreUnannotated
@AutoMapper(target = ShipmentOrderDetail.class)
public class ShipmentOrderDetailVo extends BaseOrderDetailVo{

    /**
     * 已拣选数量（操作数量）
     */
    @ExcelProperty(value = "已拣选数量")
    private java.math.BigDecimal operatedQuantity;

    /**
     * 计划数量
     */
    @ExcelProperty(value = "计划数量")
    private java.math.BigDecimal planQuantity;

    /**
     * 锁定库存行ID
     */
    private Long inventoryId;

}
