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
 * 业务字段说明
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
    @NotNull(message = "操作失败", groups = { EditGroup.class })
    private Long id;

    /**
     * 瑙勬牸ID
     */
    @NotNull(message = "操作失败", groups = { AddGroup.class, EditGroup.class })
    private Long skuId;

    private Long purchaseOrderId;

    /**
     * 业务字段说明
     */
    @NotNull(message = "操作失败", groups = { AddGroup.class, EditGroup.class })
    private Long warehouseId;

    /**
     * 搴撳瓨
     */
    @NotNull(message = "操作失败", groups = { AddGroup.class, EditGroup.class })
    private BigDecimal quantity;

    /**
     * 业务字段说明
     */
    @NotNull(message = "操作失败", groups = { AddGroup.class, EditGroup.class })
    private String stockCode;

    private String batchNo;

    /**
     * 澶囨敞
     */
    private String remark;

    /**
     * 鏈€灏忔暟閲?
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
     * 渚涘簲鍟咺D
     */
    private Long supplierId;

    /**
     * 绛夌骇
     */
    private String itemLevel;

    /**
     * 鍨嬪彿
     */
    private String itemModel;

    /**
     * 浠呮煡璇綆浜庡畨鍏ㄥ簱瀛樻按浣嶇殑搴撳瓨
     */
    private Boolean belowSafetyStock;

    /**
     * 业务字段说明
     */
    private Integer minMoveCount;
}
