package com.ruoyi.wms.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 出库单详情对象 wms_shipment_order_detail
 *
 * @author zcc
 * @date 2024-08-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wms_shipment_order_detail")
public class ShipmentOrderDetail extends BaseOrderDetail {

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 操作数量
     */
    private java.math.BigDecimal operatedQuantity;

    /**
     * 计划数量
     */
    private java.math.BigDecimal planQuantity;

    /**
     * 库存ID
     */
    private Long inventoryId;
}

