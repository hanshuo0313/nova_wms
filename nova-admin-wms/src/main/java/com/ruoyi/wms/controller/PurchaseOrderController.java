package com.ruoyi.wms.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaMode;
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
import com.ruoyi.wms.domain.bo.PurchaseOrderBo;
import com.ruoyi.wms.domain.vo.PurchaseOrderDetailVo;
import com.ruoyi.wms.domain.vo.PurchaseOrderVo;
import com.ruoyi.wms.service.PurchaseOrderService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 采购单
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/wms/purchaseOrder")
public class PurchaseOrderController extends BaseController {

    private final PurchaseOrderService purchaseOrderService;

    @SaCheckPermission("wms:purchase:list")
    @GetMapping("/list")
    public TableDataInfo<PurchaseOrderVo> list(PurchaseOrderBo bo, PageQuery pageQuery) {
        return purchaseOrderService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("wms:purchase:list")
    @GetMapping("/{id}")
    public R<PurchaseOrderVo> getInfo(@PathVariable Long id) {
        return R.ok(purchaseOrderService.queryById(id));
    }

    @SaCheckPermission("wms:purchase:list")
    @GetMapping("/generateNo")
    public R<String> generateNo() {
        R<String> result = R.ok();
        result.setData(purchaseOrderService.generateOrderNo());
        return result;
    }

    @SaCheckPermission("wms:purchase:list")
    @GetMapping("/byNo")
    public R<PurchaseOrderVo> byNo(@RequestParam String orderNo) {
        return R.ok(purchaseOrderService.queryByOrderNo(orderNo));
    }

    @SaCheckPermission(value = {"wms:purchase:add", "wms:inventory:generatePurchase"}, mode = SaMode.OR)
    @Log(title = "采购单", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Long> add(@Validated(AddGroup.class) @RequestBody PurchaseOrderBo bo) {
        return R.ok(purchaseOrderService.insertByBo(bo));
    }

    @SaCheckPermission("wms:purchase:edit")
    @Log(title = "采购单", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody PurchaseOrderBo bo) {
        purchaseOrderService.updateByBo(bo);
        return R.ok();
    }

    /**
     * 确认采购单并生成采购入库单
     */
    @SaCheckPermission("wms:purchase:confirm")
    @Log(title = "采购单", businessType = BusinessType.UPDATE)
    @PostMapping("/confirm/{id}")
    public R<Void> confirm(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        purchaseOrderService.confirm(id);
        return R.ok();
    }

    /**
     * 关闭采购单
     */
    @SaCheckPermission("wms:purchase:close")
    @Log(title = "采购单", businessType = BusinessType.UPDATE)
    @PostMapping("/close/{id}")
    public R<Void> close(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        purchaseOrderService.close(id);
        return R.ok();
    }

    @SaCheckPermission("wms:purchase:remove")
    @Log(title = "采购单", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public R<Void> remove(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        purchaseOrderService.deleteById(id);
        return R.ok();
    }

    /**
     * 导出采购单明细（Excel）
     */
    @SaCheckPermission("wms:purchase:export")
    @Log(title = "采购单", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(PurchaseOrderBo bo,
                       @org.springframework.web.bind.annotation.RequestParam(value = "id", required = false) Long exportId,
                       HttpServletResponse response) {
        if (exportId != null) {
            bo.setId(exportId);
        }
        if (bo.getId() == null) {
            throw new com.ruoyi.common.core.exception.ServiceException("请选择一个采购单导出");
        }
        com.ruoyi.wms.domain.vo.PurchaseOrderVo order = purchaseOrderService.queryById(bo.getId());
        List<PurchaseOrderDetailVo> details = order.getDetails() == null
            ? new java.util.ArrayList<>() : order.getDetails();
        java.util.Map<String, List<PurchaseOrderDetailVo>> grouped = new java.util.LinkedHashMap<>();
        for (PurchaseOrderDetailVo vo : details) {
            String supplier = vo.getSupplierName() == null || vo.getSupplierName().trim().isEmpty()
                ? "未指定供应商" : vo.getSupplierName().trim();
            grouped.computeIfAbsent(supplier, k -> new java.util.ArrayList<>()).add(vo);
        }
        try (org.apache.poi.xssf.usermodel.XSSFWorkbook workbook =
                 new org.apache.poi.xssf.usermodel.XSSFWorkbook()) {
            org.apache.poi.ss.usermodel.CellStyle titleStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 14);
            titleStyle.setFont(titleFont);
            titleStyle.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER);
            titleStyle.setVerticalAlignment(org.apache.poi.ss.usermodel.VerticalAlignment.CENTER);

            org.apache.poi.ss.usermodel.CellStyle headStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font headFont = workbook.createFont();
            headFont.setBold(true);
            headStyle.setFont(headFont);
            headStyle.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER);
            headStyle.setVerticalAlignment(org.apache.poi.ss.usermodel.VerticalAlignment.CENTER);
            headStyle.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            headStyle.setBorderBottom(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            headStyle.setBorderLeft(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            headStyle.setBorderRight(org.apache.poi.ss.usermodel.BorderStyle.THIN);

            org.apache.poi.ss.usermodel.CellStyle bodyStyle = workbook.createCellStyle();
            bodyStyle.setVerticalAlignment(org.apache.poi.ss.usermodel.VerticalAlignment.CENTER);
            bodyStyle.setWrapText(false);
            bodyStyle.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            bodyStyle.setBorderBottom(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            bodyStyle.setBorderLeft(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            bodyStyle.setBorderRight(org.apache.poi.ss.usermodel.BorderStyle.THIN);

            String[] headers = {"ID", "物料编码", "物料名称", "采购数量", "备注", "供应商"};
            int sheetIndex = 0;
            for (java.util.Map.Entry<String, List<PurchaseOrderDetailVo>> entry : grouped.entrySet()) {
                org.apache.poi.ss.usermodel.Sheet sheet = workbook.createSheet(sanitizeSheetName(entry.getKey(), sheetIndex));
                org.apache.poi.ss.usermodel.Row titleRow = sheet.createRow(0);
                titleRow.setHeightInPoints(26);
                org.apache.poi.ss.usermodel.Cell titleCell = titleRow.createCell(0);
                titleCell.setCellValue("采购单：" + order.getOrderNo());
                titleCell.setCellStyle(titleStyle);
                for (int i = 1; i < headers.length; i++) {
                    titleRow.createCell(i).setCellStyle(titleStyle);
                }
                sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, headers.length - 1));

                org.apache.poi.ss.usermodel.Row headRow = sheet.createRow(1);
                for (int i = 0; i < headers.length; i++) {
                    org.apache.poi.ss.usermodel.Cell cell = headRow.createCell(i);
                    cell.setCellValue(headers[i]);
                    cell.setCellStyle(headStyle);
                }
                int rowIndex = 2;
                int id = 1;
                for (PurchaseOrderDetailVo vo : entry.getValue()) {
                    org.apache.poi.ss.usermodel.Row row = sheet.createRow(rowIndex++);
                    setCell(row, 0, String.valueOf(id++), bodyStyle);
                    setCell(row, 1, vo.getItemCode(), bodyStyle);
                    setCell(row, 2, vo.getItemName(), bodyStyle);
                    setCell(row, 3, vo.getPurchaseQuantity() == null ? "" : vo.getPurchaseQuantity().stripTrailingZeros().toPlainString(), bodyStyle);
                    setCell(row, 4, oneLine(vo.getRemark()), bodyStyle);
                    setCell(row, 5, vo.getSupplierName(), bodyStyle);
                }
                for (int i = 0; i < headers.length; i++) {
                    sheet.autoSizeColumn(i);
                    int width = sheet.getColumnWidth(i) + 1200;
                    sheet.setColumnWidth(i, Math.min(Math.max(width, 2600), 16000));
                }
                sheetIndex++;
            }
            if (grouped.isEmpty()) {
                org.apache.poi.ss.usermodel.Sheet sheet = workbook.createSheet("采购单");
                org.apache.poi.ss.usermodel.Row titleRow = sheet.createRow(0);
                org.apache.poi.ss.usermodel.Cell titleCell = titleRow.createCell(0);
                titleCell.setCellValue("采购单：" + order.getOrderNo());
                titleCell.setCellStyle(titleStyle);
                sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, headers.length - 1));
                org.apache.poi.ss.usermodel.Row headRow = sheet.createRow(1);
                for (int i = 0; i < headers.length; i++) {
                    org.apache.poi.ss.usermodel.Cell cell = headRow.createCell(i);
                    cell.setCellValue(headers[i]);
                    cell.setCellStyle(headStyle);
                }
                for (int i = 0; i < headers.length; i++) {
                    sheet.autoSizeColumn(i);
                    sheet.setColumnWidth(i, Math.max(sheet.getColumnWidth(i), 2600));
                }
            }
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = java.net.URLEncoder.encode("采购单_" + order.getOrderNo() + ".xlsx", "UTF-8").replace("+", "%20");
            response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + fileName);
            workbook.write(response.getOutputStream());
        } catch (java.io.IOException e) {
            throw new RuntimeException("导出采购单失败", e);
        }
    }

    private void setCell(org.apache.poi.ss.usermodel.Row row, int col, String value,
                         org.apache.poi.ss.usermodel.CellStyle style) {
        org.apache.poi.ss.usermodel.Cell cell = row.createCell(col);
        cell.setCellValue(value == null ? "" : value);
        cell.setCellStyle(style);
    }

    private String oneLine(String value) {
        return value == null ? "" : value.replace("\r", " ").replace("\n", " ").trim();
    }

    private String sanitizeSheetName(String name, int index) {
        String result = name.replaceAll("[\\\\/:*?\\[\\]]", "_");
        if (result.length() > 31) {
            result = result.substring(0, 31);
        }
        return result.isEmpty() ? "供应商" + (index + 1) : result;
    }
}
