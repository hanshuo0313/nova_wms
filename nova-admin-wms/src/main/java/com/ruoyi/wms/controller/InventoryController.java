package com.ruoyi.wms.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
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
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.wms.domain.bo.InventoryBo;
import com.ruoyi.wms.domain.vo.InventoryVo;
import com.ruoyi.wms.service.InventoryService;

import java.util.List;

/**
 * 库存
 *
 * @author zcc
 * @date 2024-07-19
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/wms/inventory")
public class InventoryController extends BaseController {

    private final InventoryService inventoryService;
    private final com.ruoyi.wms.service.InventoryImportService inventoryImportService;

    /**
     * 下载初始库存导入模版
     */
    @SaCheckPermission("wms:inventory:all")
    @GetMapping("/import/template")
    public void importTemplate(HttpServletResponse response) throws java.io.IOException {
        List<List<String>> head = new java.util.ArrayList<>();
        for (String title : new String[]{"仓库", "物料编码", "货位", "数量"}) {
            head.add(java.util.Collections.singletonList(title));
        }
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = java.net.URLEncoder.encode("初始库存导入模版.xlsx", "UTF-8").replace("+", "%20");
        response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + fileName);
        com.alibaba.excel.EasyExcel.write(response.getOutputStream())
            .head(head).sheet("初始库存").doWrite(new java.util.ArrayList<>());
    }

    /**
     * 上传模版并预览（校验仓库权限、物料、货位、数量）
     */
    @SaCheckPermission("wms:inventory:all")
    @PostMapping("/import/preview")
    public R<List<java.util.Map<String, Object>>> importPreview(
        @RequestParam("file") org.springframework.web.multipart.MultipartFile file) throws java.io.IOException {
        List<java.util.Map<Integer, String>> rows = com.alibaba.excel.EasyExcel.read(file.getInputStream())
            .headRowNumber(1).sheet().doReadSync();
        return R.ok(inventoryImportService.preview(rows));
    }

    /**
     * 确认导入初始库存
     */
    @SaCheckPermission("wms:inventory:import")
    @Log(title = "初始库存导入", businessType = BusinessType.INSERT)
    @PostMapping("/import/confirm")
    public R<Integer> importConfirm(@RequestBody List<java.util.Map<String, Object>> rows) {
        return R.ok(inventoryImportService.confirm(rows));
    }

    /**
     * 查询库存列表商品维度
     */
    @SaCheckPermission("wms:inventory:all")
    @GetMapping(value = {"/boardList/item"})
    public TableDataInfo<InventoryVo> queryItemBoardList(InventoryBo bo, PageQuery pageQuery) {
        return inventoryService.queryItemBoardList(bo, pageQuery);
    }

    /**
     * 查询库存列表仓库维度
     */
    @SaCheckPermission("wms:inventory:all")
    @GetMapping("/boardList/warehouse")
    public TableDataInfo<InventoryVo> queryWarehouseBoardList(InventoryBo bo, PageQuery pageQuery) {
        return inventoryService.queryWarehouseBoardList(bo, pageQuery);
    }

    /**
     * 库存查询（含供应商、分类、等级、型号、规格、动碰次数）
     */
    @SaCheckPermission("wms:inventory:all")
    @GetMapping("/page")
    public TableDataInfo<InventoryVo> queryPageList(InventoryBo bo, PageQuery pageQuery) {
        return inventoryService.queryPageList(bo, pageQuery);
    }

    /**
     * 查询仓库+SKU的可用库存（库存-锁定）
     */
    @SaCheckPermission("wms:inventory:all")
    @GetMapping("/available")
    public R<java.math.BigDecimal> available(Long warehouseId, Long skuId) {
        return R.ok(inventoryService.availableQuantity(warehouseId, skuId));
    }

    /**
     * 库存按仓库+SKU汇总（选择商品时显示总库存）
     */
    @SaCheckPermission("wms:inventory:all")
    @GetMapping("/summary")
    public TableDataInfo<InventoryVo> summary(InventoryBo bo, PageQuery pageQuery) {
        return inventoryService.querySummaryPage(bo, pageQuery);
    }

    /**
     * 安全库存预警
     */
    @SaCheckPermission("wms:inventory:all")
    @GetMapping("/alert")
    public TableDataInfo<InventoryVo> querySafetyStockAlert(InventoryBo bo, PageQuery pageQuery) {
        return inventoryService.querySafetyStockAlert(bo, pageQuery);
    }

    /**
     * 查询库存列表商品维度
     */
    @SaCheckPermission("wms:inventory:all")
    @GetMapping(value = {"/listNoPage"})
    public R<List<InventoryVo>> listNoPage(InventoryBo bo) {
        return R.ok(inventoryService.queryList(bo));
    }

    /**
     * 导出库存列表
     */
    @SaCheckPermission("wms:inventory:all")
    @Log(title = "库存", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(InventoryBo bo, HttpServletResponse response) {
        List<InventoryVo> list = inventoryService.queryList(bo);
        ExcelUtil.exportExcel(list, "库存", InventoryVo.class, response);
    }

    /**
     * 获取库存详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("wms:inventory:all")
    @GetMapping("/{id}")
    public R<InventoryVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(inventoryService.queryById(id));
    }

    /**
     * 新增库存
     */
    @SaCheckPermission("wms:inventory:all")
    @Log(title = "库存", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody InventoryBo bo) {
        inventoryService.insertByBo(bo);
        return R.ok();
    }

    /**
     * 修改库存
     */
    @SaCheckPermission("wms:inventory:all")
    @Log(title = "库存", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody InventoryBo bo) {
        inventoryService.updateByBo(bo);
        return R.ok();
    }

    /**
     * 删除库存
     *
     * @param ids 主键串
     */
    @SaCheckPermission("wms:inventory:all")
    @Log(title = "库存", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        inventoryService.deleteByIds(List.of(ids));
        return R.ok();
    }
}
