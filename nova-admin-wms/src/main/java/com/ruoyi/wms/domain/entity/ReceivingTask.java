package com.ruoyi.wms.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.mybatis.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 收货任务
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wms_receiving_task")
public class ReceivingTask extends BaseEntity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String taskNo;

    private Long purchaseOrderId;

    private String purchaseOrderNo;

    private Long receiptOrderId;

    private String logisticsNo;

    private Integer status;

    private LocalDateTime receiveTime;
}
