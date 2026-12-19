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
 * 库存对象 wms_inventory
 *
 * @author zcc
 * @date 2024-07-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wms_inventory")
public class Inventory extends BaseEntity{

    @Serial
    private static final long serialVersionUID=1L;

    /**
     *
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 规格ID
     */
    private Long skuId;

    private Long purchaseOrderId;
    /**
     * 仓库ID
     */
    private Long warehouseId;
    /**
     * 库存数量
     */
    private BigDecimal quantity;

    /**
     * 锁定数量
     */
    private BigDecimal lockedQuantity;
    /**
     * 库位编码
     */
    private String stockCode;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 1合格 2质检不合格
     */
    private Integer qualityStatus;

    /**
     * 不合格原因
     */
    private String defectReason;

    /**
     * 移动次数
     */
    private Integer moveCount;
    /**
     * 备注
     */
    private String remark;

}
