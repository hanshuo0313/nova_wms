package com.ruoyi.wms.domain.bo;

import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import com.ruoyi.common.mybatis.core.domain.BaseEntity;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.ruoyi.wms.domain.entity.ItemSku;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = ItemSku.class, reverseConvertGenerate = false)
public class ItemSkuBo extends BaseEntity {

    /**
     *
     */
    @NotNull(message = "涓嶈兘涓虹┖", groups = { EditGroup.class })
    private Long id;

    /**
     * 瑙勬牸鍚嶇О
     */
    private String skuName;

    /**
     *
     */
    @NotNull(message = "涓嶈兘涓虹┖", groups = { AddGroup.class, EditGroup.class })
    private Long itemId;

    /**
     * 鍗曚綅
     */
    private String unit;

    /**
     * sku鏉＄爜
     */
    private String barcode;

    /**
     * 缂栫爜
     */
    private String skuCode;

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
     * 浣撶Н(cm鲁锛岄暱*瀹?楂橈紝鑷姩璁＄畻)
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

    /**
     * 鍟嗗搧鍚嶇О
     */
    private String itemName;

    /**
     * 鍟嗗搧缂栫爜
     */
    private String itemCode;

    /**
     * 鍟嗗搧鍒嗙被
     */
    private String itemCategory;

    private Long itemBrand;

    /**
     * 鎵€灞炰粨搴?
     */
    private Long warehouseId;
}
