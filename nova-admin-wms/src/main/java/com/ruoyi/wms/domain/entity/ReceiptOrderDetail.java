package com.ruoyi.wms.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 鍏ュ簱鍗曡鎯呭璞?wms_receipt_order_detail
 *
 * @author zcc
 * @date 2024-07-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wms_receipt_order_detail")
public class ReceiptOrderDetail extends BaseOrderDetail {

    /**
     * 鎵€灞炰粨搴?
     */
    private Long warehouseId;

    /**
     * 鎿嶄綔鏁伴噺锛堝凡鍏ュ簱/宸蹭笂鏋舵暟閲忥級
     */
    private java.math.BigDecimal operatedQuantity;

    private java.math.BigDecimal receivedQuantity;

    private java.math.BigDecimal qualifiedQuantity;

    private java.math.BigDecimal unqualifiedQuantity;

    private java.math.BigDecimal pendingPutawayQuantity;

    private String defectReason;

    private String batchNo;

}
