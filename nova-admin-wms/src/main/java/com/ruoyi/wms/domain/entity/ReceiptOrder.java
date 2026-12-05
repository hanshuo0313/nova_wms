package com.ruoyi.wms.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 鍏ュ簱鍗曞璞?wms_receipt_order
 *
 * @author zcc
 * @date 2024-07-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wms_receipt_order")
public class ReceiptOrder extends BaseOrder {
    /**
     * 浠撳簱id
     */
    private Long warehouseId;

    /**
     * 鍏ュ簱绫诲瀷
     */
    private Long optType;
    /**
     * 涓氬姟璁㈠崟鍙?
     */
    private String bizOrderNo;
    /**
     * 渚涘簲鍟?
     */
    private Long merchantId;

    /**
     * 鍏ュ簱绫诲瀷 1閲囪喘鍏ュ簱 2棰嗘枡杩斿簱 3鍏朵粬鍏ュ簱
     */
    private Integer receiptType;

    /**
     * 鏉ユ簮鍗旾D锛堥噰璐崟/棰嗘枡鍑哄簱鍗曪級
     */
    private Long sourceOrderId;

    /**
     * 鏉ユ簮鍗曞彿
     */
    private String sourceOrderNo;

    /**
     * 鎿嶄綔鏁伴噺锛堝疄闄呭叆搴撴暟閲忥級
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
