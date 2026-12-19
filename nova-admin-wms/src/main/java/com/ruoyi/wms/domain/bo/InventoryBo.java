package com.ruoyi.wms.domain.bo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import com.ruoyi.common.mybatis.core.domain.BaseEntity;
import com.ruoyi.wms.domain.entity.Inventory;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 库存信息业务对象
 *
 * @author zcc
 * @date 2024-07-19
 */

@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = Inventory.class, reverseConvertGenerate = false)
public class InventoryBo extends BaseEntity {

    /**
     *
     */
    @NotNull(message = "ID不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 规格ID
     */
    @NotNull(message = "规格ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long skuId;

    private Long purchaseOrderId;

    /**
     * 仓库ID
     */
    @NotNull(message = "仓库ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long warehouseId;

    /**
     * 库存
     */
    @NotNull(message = "库存数量不能为空", groups = { AddGroup.class, EditGroup.class })
    private BigDecimal quantity;

    /**
     * 库位编码
     */
    @NotNull(message = "库位编码不能为空", groups = { AddGroup.class, EditGroup.class })
    private String stockCode;

    private String batchNo;

    /**
     * 备注
     */
    private String remark;

    /**
     * 最小数量
     */
    private BigDecimal minQuantity;

    private String itemName;
    private String itemCode;
    private String skuName;
    private String skuCode;
    private Long itemId;
    private Long itemCategory;
    private String unit;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 等级
     */
    private String itemLevel;

    /**
     * 型号
     */
    private String itemModel;

    /**
     * 仅查询低于安全库存水位的库存
     */
    private Boolean belowSafetyStock;

    /**
     * 最小移动次数
     */
    private Integer minMoveCount;
}
