package com.ruoyi.wms.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.excel.annotation.ExcelDictFormat;
import com.ruoyi.common.excel.convert.ExcelDictConvert;
import com.ruoyi.wms.domain.entity.ShipmentOrder;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 出库单视图对象 wms_shipment_order
 *
 * @author zcc
 * @date 2024-08-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ExcelIgnoreUnannotated
@AutoMapper(target = ShipmentOrder.class)
public class ShipmentOrderVo extends BaseOrderVo<ShipmentOrderDetailVo>{

    /**
     * 入库类型
     */
    @ExcelProperty(value = "操作类型")
    private Long optType;

    /**
     * 供应商
     */
    @ExcelProperty(value = "对接商家id")
    private Long merchantId;

    /**
     * 订单号
     */
    @ExcelProperty(value = "业务订单号")
    private String bizOrderNo;

    /**
     * 出库类型 1领料出库 2紧急领料出库 3退货出库 4其他出库
     */
    @ExcelProperty(value = "出库类型", converter = ExcelDictConvert.class)
    @ExcelDictFormat(readConverterExp = "1=领料出库,2=紧急领料出库,3=退货出库,4=其他出库")
    private Integer shipmentType;

    /**
     * 退货类型（退货出库时取关联退货单：1不良品退货 2其他退货）
     */
    @ExcelProperty(value = "退货类型", converter = ExcelDictConvert.class)
    @ExcelDictFormat(readConverterExp = "1=不良品退货,2=其他退货")
    private Integer returnType;

    /**
     * 来源单ID
     */
    private Long sourceOrderId;

    /**
     * 来源单号
     */
    @ExcelProperty(value = "来源单号")
    private String sourceOrderNo;
}
