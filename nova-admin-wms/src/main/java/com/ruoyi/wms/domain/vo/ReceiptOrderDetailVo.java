package com.ruoyi.wms.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.wms.domain.entity.ReceiptOrderDetail;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 鍏ュ簱鍗曡鎯呰鍥惧璞?wms_receipt_order_detail
 *
 * @author zcc
 * @date 2024-07-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ExcelIgnoreUnannotated
@AutoMapper(target = ReceiptOrderDetail.class)
public class ReceiptOrderDetailVo extends BaseOrderDetailVo{

    /**
     * 操作数量（已入库/已上架数量）
     */
    @ExcelProperty(value = "已入库数量")
    private java.math.BigDecimal operatedQuantity;

    /**
     * 收货数量
     */
    @ExcelProperty(value = "收货数量")
    private java.math.BigDecimal receivedQuantity;

    /**
     * 合格数量
     */
    @ExcelProperty(value = "合格数量")
    private java.math.BigDecimal qualifiedQuantity;

    /**
     * 不合格数量
     */
    @ExcelProperty(value = "不合格数量")
    private java.math.BigDecimal unqualifiedQuantity;

    /**
     * 待上架数量
     */
    @ExcelProperty(value = "待上架数量")
    private java.math.BigDecimal pendingPutawayQuantity;

    /**
     * 不合格原因
     */
    @ExcelProperty(value = "不合格原因")
    private String defectReason;

    /**
     * 批次号
     */
    @ExcelProperty(value = "批次号")
    private String batchNo;
}
