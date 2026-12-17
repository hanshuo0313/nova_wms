package com.ruoyi.wms.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.mybatis.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.math.BigDecimal;

/**
 * 商品 SKU 一体化实体
 * <p>
 * 一行 = 一个 SKU；商品级字段在同一行冗余存放，item_id 相同的多行属于同一个商品。
 * 原 wms_item / wms_item_sku 已合并到 wms_basic_sku，旧表仅保留重命名备份。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wms_basic_sku")
public class BasicSku extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键，沿用原 sku.id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 商品ID，兼容原 item.id
     */
    private Long itemId;

    /**
     * 商品编号
     */
    private String itemCode;

    /**
     * 商品名称
     */
    private String itemName;

    private String itemModel;

    /**
     * 商品分类
     */
    private String itemCategory;

    /**
     * 品牌
     */
    private Long itemBrand;

    /**
     * 商品级别
     */
    private String itemLevel;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 单位类别
     */
    private String unit;

    /**
     * 商品图片(ossId,逗号分隔)
     */
    private String itemImage;

    /**
     * 售价(元)
     */
    private BigDecimal sellingPrice;

    /**
     * 交货期(天)
     */
    private Integer deliveryDays;

    /**
     * 安全库存水位
     */
    private BigDecimal safetyStock;

    /**
     * 备注
     */
    private String remark;

    /**
     * SKU编码
     */
    private String skuCode;

    /**
     * 条码
     */
    private String barcode;

    /**
     * 规格(长*宽*高, cm)
     */
    private String spec;

    /**
     * 长，单位cm
     */
    private BigDecimal length;

    /**
     * 宽，单位cm
     */
    private BigDecimal width;

    /**
     * 高，单位cm
     */
    private BigDecimal height;

    /**
     * 体积(m³)
     */
    private BigDecimal volume;

    /**
     * 净重，单位kg
     */
    private BigDecimal netWeight;
}
