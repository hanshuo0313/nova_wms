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
 * 搴撳瓨涓氬姟瀵硅薄 wms_inventory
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
    @NotNull(message = "涓嶈兘涓虹┖", groups = { EditGroup.class })
    private Long id;

    /**
     * 瑙勬牸ID
     */
    @NotNull(message = "瑙勬牸ID涓嶈兘涓虹┖", groups = { AddGroup.class, EditGroup.class })
    private Long skuId;

    private Long purchaseOrderId;

    /**
     * 鎵€灞炰粨搴?
     */
    @NotNull(message = "鎵€灞炰粨搴撲笉鑳戒负绌?", groups = { AddGroup.class, EditGroup.class })
    private Long warehouseId;

    /**
     * 搴撳瓨
     */
    @NotNull(message = "搴撳瓨涓嶈兘涓虹┖", groups = { AddGroup.class, EditGroup.class })
    private BigDecimal quantity;

    /**
     * 搴撲綅缂栧彿
     */
    @NotNull(message = "搴撲綅缂栧彿涓嶈兘涓虹┖", groups = { AddGroup.class, EditGroup.class })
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
     * 鏈€灏忓姩纰版鏁帮紙鍔ㄧ洏锛?=1锛?
     */
    private Integer minMoveCount;
}
