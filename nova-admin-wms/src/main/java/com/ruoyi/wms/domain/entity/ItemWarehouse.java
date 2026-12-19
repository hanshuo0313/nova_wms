package com.ruoyi.wms.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 物料仓库权限及安全库存
 */
@Data
@TableName("wms_item_warehouse")
public class ItemWarehouse implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** SKU ID（wms_basic_sku.id） */
    private Long skuId;

    /** 物料编码 */
    private String itemCode;

    /** 仓库 ID */
    private Long warehouseId;

    /** 仓库编码 */
    private String warehouseCode;

    /** 安全库存水位 */
    private BigDecimal saftyStock;

    /** 备注 */
    private String remark;

    /** 创建人（数据库字段名按需求保留 create_uesr） */
    private String createUesr;

    private Date createTime;

    private String updateUser;

    private Date updateTime;
}
