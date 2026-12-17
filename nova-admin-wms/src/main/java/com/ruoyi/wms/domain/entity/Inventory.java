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
 * 搴撳瓨瀵硅薄 wms_inventory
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
     * 瑙勬牸ID
     */
    private Long skuId;

    private Long purchaseOrderId;
    /**
     * 业务字段说明
     */
    private Long warehouseId;
    /**
     * 搴撳瓨
     */
    private BigDecimal quantity;

    /**
     * 业务字段说明
     */
    private BigDecimal lockedQuantity;
    /**
     * 业务字段说明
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
     * 业务字段说明
     */
    private Integer moveCount;
    /**
     * 澶囨敞
     */
    private String remark;

}
