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
     * 鎵€灞炰粨搴?
     */
    private Long warehouseId;
    /**
     * 搴撳瓨
     */
    private BigDecimal quantity;

    /**
     * 閿佸畾搴撳瓨鏁伴噺
     */
    private BigDecimal lockedQuantity;
    /**
     * 搴撲綅缂栧彿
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
     * 鍔ㄧ娆℃暟锛堝嚭鍏ュ簱銆佺Щ搴?+1锛岀洏鐐瑰悗娓呴浂锛?
     */
    private Integer moveCount;
    /**
     * 澶囨敞
     */
    private String remark;

}
