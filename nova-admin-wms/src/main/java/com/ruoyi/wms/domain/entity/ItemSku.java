package com.ruoyi.wms.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.mybatis.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wms_item_sku")
public class ItemSku extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     *
     */
    @TableId(value = "id",  type = IdType.AUTO)
    private Long id;

    /**
     * 瑙勬牸鍚嶇О
     */
    private String skuName;

    /**
     *
     */
    private Long itemId;

    /**
     * 鏉＄爜
     */
    private String barcode;

    /**
     * 缂栫爜
     */
    private String skuCode;

    /**
     * 规格：长*宽*高（m）
     */
    private String spec;


    /**
     * 闀?cm)
     */
    private BigDecimal length;

    /**
     * 瀹?cm)
     */
    private BigDecimal width;

    /**
     * 楂?cm)
     */
    private BigDecimal height;

    /**
     * 浣撶Н(cm鲁锛岄暱*瀹?楂?
     */
    private BigDecimal volume;

    /**
     * 姣涢噸(kg)
     */
    private BigDecimal grossWeight;

    /**
     * 鍑€閲?kg)
     */
    private BigDecimal netWeight;

    /**
     * 鎴愭湰浠?鍏?
     */
    private BigDecimal costPrice;

    /**
     * 閿€鍞环(鍏?
     */
    private BigDecimal sellingPrice;
}
