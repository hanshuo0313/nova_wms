package com.ruoyi.wms.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 入库单对象 wms_receipt_order
 *
 * @author zcc
 * @date 2024-07-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wms_receipt_order")
public class ReceiptOrder extends BaseOrder {
    /**
     * 仓库id
     */
    private Long warehouseId;

    /**
     * 入库类型
     */
    private Long optType;
    /**
     * 业务单号
     */
    private String bizOrderNo;
    /**
     * 供应商ID
     */
    private Long merchantId;

    /**
     * 入库类型 1采购入库 2领料返库 3其他入库
     */
    private Integer receiptType;

    /**
     * 来源单ID
     */
    private Long sourceOrderId;

    /**
     * 来源单号
     */
    private String sourceOrderNo;

    /**
     * 操作数量
     */
    private java.math.BigDecimal operatedQuantity;

    /**
     * 0待收货 1待质检 2待入库 3已入库
     */
    private Integer receiveStatus;

    /**
     * 0未质检 1质检中 2质检完成
     */
    private Integer qcStatus;

    /**
     * 物流单号
     */
    private String logisticsNo;

}
