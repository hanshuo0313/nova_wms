package com.ruoyi.wms.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.excel.annotation.ExcelDictFormat;
import com.ruoyi.common.excel.convert.ExcelDictConvert;
import com.ruoyi.wms.domain.entity.InventoryHistory;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存记录视图对象 wms_inventory_history
 *
 * @author zcc
 * @date 2024-07-22
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = InventoryHistory.class)
public class InventoryHistoryVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     *
     */
    @ExcelProperty(value = "ID")
    private Long id;

    /**
     * 操作id（出库、入库、库存移动表单id）
     */
    @ExcelProperty(value = "操作ID")
    private Long orderId;

    /**
     * 操作单号（入库、出库、移库、盘库单号）
     */
    @ExcelProperty(value = "操作单号")
    private String orderNo;

    /**
     * 订单类型：1入库 2出库 3移库 4盘库
     */
    @ExcelProperty(value = "订单类型", converter = ExcelDictConvert.class)
    @ExcelDictFormat(readConverterExp = "1=入库,2=出库,3=移库,4=盘库")
    private Integer orderType;

    /**
     * 物料ID
     */
    @ExcelProperty(value = "物料ID")
    private Long skuId;

    /**
     * 金额
     */
    @ExcelProperty(value = "金额")
    private BigDecimal amount;

    /**
     * 库存变化
     */
    @ExcelProperty(value = "库存变化")
    private BigDecimal quantity;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

    /**
     * 所属仓库
     */
    @ExcelProperty(value = "所属仓库")
    private Long warehouseId;

    /**
     * 仓库名称（导出展示用）
     */
    @ExcelProperty(value = "仓库名称")
    private String warehouseName;

    /**
     * 库位编号
     */
    @ExcelProperty(value = "库位编号")
    private String stockCode;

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
     * 更新前数量
     */
    @ExcelProperty(value = "变更前数量")
    private BigDecimal beforeQuantity;
    /**
     * 更新后数量
     */
    @ExcelProperty(value = "变更后数量")
    private BigDecimal afterQuantity;

    private ItemSkuVo itemSku;

    private ItemVo item;

    @ExcelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

}
