package com.ruoyi.wms.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import com.ruoyi.wms.domain.entity.ItemSku;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;



@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = ItemSku.class)
public class ItemSkuVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     *
     */
    @ExcelProperty(value = "")
    private Long id;

    /**
     * 瑙勬牸鍚嶇О
     */
    @ExcelProperty(value = "瑙勬牸鍚嶇О")
    private String skuName;

    /**
     *
     */
    @ExcelProperty(value = "")
    private Long itemId;

    /**
     * sku鏉＄爜
     */
    @ExcelProperty(value = "sku鏉＄爜")
    private String barcode;

    /**
     * sku缂栫爜
     */
    @ExcelProperty(value = "sku缂栫爜")
    private String skuCode;

    /**
     * 规格：长*宽*高
     */
    @ExcelProperty(value = "规格")
    private String spec;

    /**
     * 闀?cm)
     */
    @ExcelProperty(value = "闀?cm)")
    private BigDecimal length;

    /**
     * 瀹?cm)
     */
    @ExcelProperty(value = "瀹?cm)")
    private BigDecimal width;

    /**
     * 楂?cm)
     */
    @ExcelProperty(value = "楂?cm)")
    private BigDecimal height;

    /**
     * 浣撶Н(cm鲁锛岃嚜鍔ㄨ绠?
     */
    @ExcelProperty(value = "浣撶Н(cm鲁)")
    private BigDecimal volume;

    /**
     * 姣涢噸(kg)
     */
    @ExcelProperty(value = "姣涢噸(kg)")
    private BigDecimal grossWeight;

    /**
     * 鍑€閲?kg)
     */
    @ExcelProperty(value = "鍑€閲?kg)")
    private BigDecimal netWeight;

    /**
     * 鎴愭湰浠?鍏?
     */
    @ExcelProperty(value = "鎴愭湰浠?鍏?")
    private BigDecimal costPrice;

    /**
     * 閿€鍞环(鍏?
     */
    @ExcelProperty(value = "閿€鍞环(鍏?")
    private BigDecimal sellingPrice;
}
