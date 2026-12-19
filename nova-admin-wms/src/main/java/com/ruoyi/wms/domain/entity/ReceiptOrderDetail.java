package com.ruoyi.wms.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 入库单详情对象 wms_receipt_order_detail
 *
 * @author zcc
 * @date 2024-07-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wms_receipt_order_detail")
public class ReceiptOrderDetail extends BaseOrderDetail {

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 操作数量
     */
    private java.math.BigDecimal operatedQuantity;

    private java.math.BigDecimal receivedQuantity;

    private java.math.BigDecimal qualifiedQuantity;

    private java.math.BigDecimal unqualifiedQuantity;

    private java.math.BigDecimal pendingPutawayQuantity;

    private String defectReason;

    private String batchNo;

}
