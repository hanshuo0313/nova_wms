package com.ruoyi.wms.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.wms.domain.entity.Inventory;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 搴撳瓨瑙嗗浘瀵硅薄 wms_inventory
 *
 * @author zcc
 * @date 2024-07-19
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = Inventory.class)
public class InventoryVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     *
     */
    @ExcelProperty(value = "ID")
    private Long id;

    /**
     * 瑙勬牸ID
     */
    @ExcelProperty(value = "瑙勬牸ID")
    private Long skuId;

    private Long purchaseOrderId;

    /**
     * 鎵€灞炰粨搴?
     */
    @ExcelProperty(value = "鎵€灞炰粨搴?")
    private Long warehouseId;

    /**
     * 浠撳簱鍚嶇О
     */
    @ExcelProperty(value = "浠撳簱")
    private String warehouseName;

    /**
     * 搴撲綅缂栧彿
     */
    @ExcelProperty(value = "搴撲綅缂栧彿")
    private String stockCode;

    /**
     * 批次号
     */
    @ExcelProperty(value = "批次号")
    private String batchNo;

    /**
     * 质量状态：1合格 2质检不合格
     */
    @ExcelProperty(value = "质量状态", converter = com.ruoyi.common.excel.convert.ExcelDictConvert.class)
    @com.ruoyi.common.excel.annotation.ExcelDictFormat(readConverterExp = "1=合格,2=质检不合格")
    private Integer qualityStatus;

    /**
     * 不合格原因
     */
    @ExcelProperty(value = "不合格原因")
    private String defectReason;

    /**
     * 搴撳瓨
     */
    @ExcelProperty(value = "搴撳瓨")
    private BigDecimal quantity;

    /**
     * 閿佸畾搴撳瓨
     */
    @ExcelProperty(value = "锁定数量")
    private BigDecimal lockedQuantity;

    /**
     * 鍙敤搴撳瓨 = 搴撳瓨 - 閿佸畾
     */
    @ExcelProperty(value = "可用数量")
    private BigDecimal availableQuantity;

    /**
     * 鍔ㄧ娆℃暟
     */
    @ExcelProperty(value = "鍔ㄧ娆℃暟")
    private Integer moveCount;

    /**
     * 物料编码（导出展示用）
     */
    @ExcelProperty(value = "物料编码")
    private String itemCode;

    /**
     * 物料名称（导出展示用）
     */
    @ExcelProperty(value = "物料名称")
    private String itemName;

    /**
     * 型号（导出展示用）
     */
    @ExcelProperty(value = "型号")
    private String itemModel;

    /**
     * 规格名称（导出展示用）
     */
    @ExcelProperty(value = "规格名称")
    private String skuName;

    /**
     * 规格：长*宽*高（导出展示用）
     */
    @ExcelProperty(value = "规格")
    private String spec;

    /**
     * 体积（导出展示用）
     */
    @ExcelProperty(value = "体积(m³)")
    private BigDecimal volume;

    /**
     * 渚涘簲鍟嗗悕绉?
     */
    @ExcelProperty(value = "渚涘簲鍟?")
    private String supplierName;

    /**
     * 澶囨敞
     */
    @ExcelProperty(value = "澶囨敞")
    private String remark;

    private ItemSkuVo itemSku;

    private ItemVo item;

}
