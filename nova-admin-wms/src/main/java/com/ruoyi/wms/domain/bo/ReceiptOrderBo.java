package com.ruoyi.wms.domain.bo;

import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import com.ruoyi.wms.domain.entity.ReceiptOrder;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 入库单业务对象
 *
 * @author zcc
 * @date 2024-07-19
 */

@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = ReceiptOrder.class, reverseConvertGenerate = false)
public class ReceiptOrderBo extends BaseOrderBo<ReceiptOrderDetailBo> {

    /**
     * 操作类型
     */
    private Long optType;

    /**
     * 业务单号
     */
    private String bizOrderNo;
    /**
     * 对接商户
     */
    private Long merchantId;
    /**
     * 仓库id
     */
    @NotNull(message = "仓库ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long warehouseId;

    /**
     * 入库类型 1采购入库 2领料返库 3其他入库
     */
    private Integer receiptType;

    /**
     * 来源单ID
     */
    private Long sourceOrderId;

    /**
     * 来源单号
     */
    private String sourceOrderNo;

    /**
     * 操作数量
     */
    private java.math.BigDecimal operatedQuantity;

    private Integer receiveStatus;

    private Integer qcStatus;

    private String logisticsNo;

}
