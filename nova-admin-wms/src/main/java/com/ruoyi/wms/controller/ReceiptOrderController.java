package com.ruoyi.wms.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.ruoyi.common.core.constant.ServiceConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import com.ruoyi.common.excel.utils.ExcelUtil;
import com.ruoyi.common.idempotent.annotation.RepeatSubmit;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.mybatis.core.page.PageQuery;
import com.ruoyi.common.mybatis.core.page.TableDataInfo;
import com.ruoyi.common.web.core.BaseController;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.wms.domain.bo.ReceiptOrderBo;
import com.ruoyi.wms.domain.vo.ReceiptOrderVo;
import com.ruoyi.wms.service.ReceiptOrderService;

import java.util.List;

/**
 * 入库单
 *
 * @author zcc
 * @date 2024-07-19
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/wms/receiptOrder")
public class ReceiptOrderController extends BaseController {

    private final ReceiptOrderService receiptOrderService;
    private final com.ruoyi.wms.service.ReceivingTaskService receivingTaskService;

    /**
     * 查询入库单列表
     */
    @SaCheckPermission("wms:receipt:all")
    @GetMapping("/list")
    public TableDataInfo<ReceiptOrderVo> list(ReceiptOrderBo bo, PageQuery pageQuery) {
        return receiptOrderService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出入库单列表
     */
    @SaCheckPermission("wms:receipt:all")
    @Log(title = "入库单", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(ReceiptOrderBo bo, HttpServletResponse response) {
        List<ReceiptOrderVo> list = receiptOrderService.queryList(bo);
        ExcelUtil.exportExcel(list, "入库单", ReceiptOrderVo.class, response);
    }

    /**
     * 获取入库单详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("wms:receipt:all")
    @GetMapping("/{id}")
    public R<ReceiptOrderVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(receiptOrderService.queryById(id));
    }

    @SaCheckPermission("wms:receipt:all")
    @GetMapping("/getIdByNo")
    public R<Long> getId(@RequestParam String orderNo) {
        return R.ok(receiptOrderService.queryIdByOrderNo(orderNo));
    }

    /**
     * 暂存入库单
     */
    @SaCheckPermission("wms:receipt:add")
    @Log(title = "入库单", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Long> add(@Validated(AddGroup.class) @RequestBody ReceiptOrderBo bo) {
        // 采购入库单只能由采购单自动生成，不允许手工创建
        if (ServiceConstants.ReceiptType.PURCHASE.equals(bo.getReceiptType())) {
            return R.fail("采购入库单由采购单自动生成，不能手工创建");
        }
        if (bo.getReceiptType() == null) {
            bo.setReceiptType(ServiceConstants.ReceiptType.OTHER);
        }
        bo.setOrderStatus(ServiceConstants.ReceiptOrderStatus.PENDING);
        Long id = receiptOrderService.insertByBo(bo);
        return R.ok(id);
    }

    /**
     * 入库
     */
    @SaCheckPermission("wms:receipt:all")
    @Log(title = "入库单", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    /**
     * 扫描物流单号登记收货任务
     */
    @PostMapping("/receive/register")
    public R<Void> registerLogistics(@RequestBody java.util.Map<String, Object> body) {
        Long id = Long.valueOf(String.valueOf(body.get("id")));
        receivingTaskService.registerLogistics(id, body.get("logisticsNo") == null ? null : String.valueOf(body.get("logisticsNo")));
        return R.ok();
    }

    /**
     * 收货完成 -> 待质检
     */
    @PostMapping("/receive/complete/{id}")
    public R<Void> completeReceive(@PathVariable Long id) {
        receivingTaskService.completeReceive(id);
        return R.ok();
    }

    /**
     * 质检提交 -> 待入库
     */
    @PostMapping("/qc/submit")
    public R<Void> submitQc(@RequestBody java.util.Map<String, Object> body) {
        Long id = Long.valueOf(String.valueOf(body.get("id")));
        java.util.List<java.util.Map<String, Object>> details =
            (java.util.List<java.util.Map<String, Object>>) body.get("details");
        receivingTaskService.submitQc(id, details);
        return R.ok();
    }

    @PostMapping("/warehousing")
    public R<Void> doWarehousing(@Validated(AddGroup.class) @RequestBody ReceiptOrderBo bo) {
        // 状态由服务层根据明细操作数量决定：未全部上架完成时保持未入库
        receiptOrderService.receive(bo);
        return R.ok();
    }

    /**
     * 修改入库单
     */
    @SaCheckPermission("wms:receipt:edit")
    @Log(title = "入库单", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody ReceiptOrderBo bo) {
        receiptOrderService.updateByBo(bo);
        return R.ok();
    }

    /**
     * 删除入库单
     *
     * @param id 主键串
     */
    @SaCheckPermission("wms:receipt:remove")
    @Log(title = "入库单", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public R<Void> remove(@NotNull(message = "主键不能为空")
                          @PathVariable Long id) {
        receiptOrderService.deleteById(id);
        return R.ok();
    }
}
