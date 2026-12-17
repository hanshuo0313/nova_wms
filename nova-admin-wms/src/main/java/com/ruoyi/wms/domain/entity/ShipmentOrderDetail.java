package com.ruoyi.wms.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 鍑哄簱鍗曡鎯呭璞?wms_shipment_order_detail
 *
 * @author zcc
 * @date 2024-08-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wms_shipment_order_detail")
public class ShipmentOrderDetail extends BaseOrderDetail {

    /**
     * 业务字段说明
     */
    private Long warehouseId;

    /**
     * 业务字段说明
     */
    private java.math.BigDecimal operatedQuantity;

    /**
     * 计划数量
     */
    private java.math.BigDecimal planQuantity;

    /**
     * 业务字段说明
     */
    private Long inventoryId;
}

