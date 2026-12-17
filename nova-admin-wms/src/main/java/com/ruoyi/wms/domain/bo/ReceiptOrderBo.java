package com.ruoyi.wms.domain.bo;

import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import com.ruoyi.wms.domain.entity.ReceiptOrder;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 业务字段说明
 *
 * @author zcc
 * @date 2024-07-19
 */

@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = ReceiptOrder.class, reverseConvertGenerate = false)
public class ReceiptOrderBo extends BaseOrderBo<ReceiptOrderDetailBo> {

    /**
     * 业务字段说明
     */
    private Long optType;

    /**
     * 业务字段说明
     */
    private String bizOrderNo;
    /**
     * 瀵规帴鍟嗘埛
     */
    private Long merchantId;
    /**
     * 浠撳簱id
     */
    @NotNull(message = "操作失败", groups = { AddGroup.class, EditGroup.class })
    private Long warehouseId;

    /**
     * 鍏ュ簱绫诲瀷 1閲囪喘鍏ュ簱 2棰嗘枡杩斿簱 3鍏朵粬鍏ュ簱
     */
    private Integer receiptType;

    /**
     * 鏉ユ簮鍗旾D
     */
    private Long sourceOrderId;

    /**
     * 鏉ユ簮鍗曞彿
     */
    private String sourceOrderNo;

    /**
     * 业务字段说明
     */
    private java.math.BigDecimal operatedQuantity;

    private Integer receiveStatus;

    private Integer qcStatus;

    private String logisticsNo;

}
