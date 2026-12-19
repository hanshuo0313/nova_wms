package com.ruoyi.wms.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 库存移动详情对象 wms_movement_order_detail
 *
 * @author zcc
 * @date 2024-08-09
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wms_movement_order_detail")
public class MovementOrderDetail extends BaseOrderDetail {

    /**
     * 源仓库ID
     */
    private Long sourceWarehouseId;
    /**
     * 目标仓库
     */
    private Long targetWarehouseId;

    /**
     * 操作数量
     */
    private java.math.BigDecimal operatedQuantity;

    /**
     * 1出库 2入库
     */
    private Integer direction;

    /**
     * 计划数量
     */
    private java.math.BigDecimal planQuantity;

    /**
     * 锁定库存行ID
     */
    private Long inventoryId;

    /**
     * 已上架数量
     */
    private java.math.BigDecimal putawayQuantity;

    /**
     * 目标货位
     */
    private String targetStockCode;

}
