package com.ruoyi.wms.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.excel.annotation.ExcelDictFormat;
import com.ruoyi.common.excel.convert.ExcelDictConvert;
import com.ruoyi.wms.domain.entity.ReceiptOrder;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 鍏ュ簱鍗曡鍥惧璞?wms_receipt_order
 *
 * @author zcc
 * @date 2024-07-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ExcelIgnoreUnannotated
@AutoMapper(target = ReceiptOrder.class)
public class ReceiptOrderVo extends BaseOrderVo<ReceiptOrderDetailVo> {

    /**
     * 鍏ュ簱绫诲瀷
     */
    @ExcelProperty(value = "鎿嶄綔绫诲瀷")
    private Long optType;

    /**
     * 渚涘簲鍟?
     */
    @ExcelProperty(value = "瀵规帴鍟嗗id")
    private Long merchantId;

    /**
     * 璁㈠崟鍙?
     */
    @ExcelProperty(value = "涓氬姟璁㈠崟鍙?")
    private String bizOrderNo;

    /**
     * 鍏ュ簱绫诲瀷 1閲囪喘鍏ュ簱 2棰嗘枡杩斿簱 3鍏朵粬鍏ュ簱
     */
    @ExcelProperty(value = "入库类型", converter = ExcelDictConvert.class)
    @ExcelDictFormat(readConverterExp = "1=采购入库,2=领料返库,3=其他入库")
    private Integer receiptType;

    /**
     * 来源单ID
     */
    private Long sourceOrderId;

    /**
     * 来源单号
     */
    @ExcelProperty(value = "来源单号")
    private String sourceOrderNo;

    /**
     * 操作数量（实际入库数量）
     */
    @ExcelProperty(value = "操作数量")
    private java.math.BigDecimal operatedQuantity;

    /**
     * 收货状态：0待收货 1待质检 2待入库 3已入库
     */
    @ExcelProperty(value = "收货状态", converter = ExcelDictConvert.class)
    @ExcelDictFormat(readConverterExp = "0=待收货,1=待质检,2=待入库,3=已入库")
    private Integer receiveStatus;

    /**
     * 质检状态：0未质检 1质检中 2质检完成
     */
    @ExcelProperty(value = "质检状态", converter = ExcelDictConvert.class)
    @ExcelDictFormat(readConverterExp = "0=未质检,1=质检中,2=质检完成")
    private Integer qcStatus;

    /**
     * 物流单号
     */
    @ExcelProperty(value = "物流单号")
    private String logisticsNo;
}
