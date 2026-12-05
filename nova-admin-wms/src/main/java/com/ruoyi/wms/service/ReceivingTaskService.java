package com.ruoyi.wms.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ruoyi.common.core.constant.ServiceConstants;
import com.ruoyi.common.core.exception.base.BaseException;
import com.ruoyi.wms.domain.entity.Inventory;
import com.ruoyi.wms.domain.entity.PurchaseOrder;
import com.ruoyi.wms.domain.entity.ReceiptOrder;
import com.ruoyi.wms.domain.entity.ReceiptOrderDetail;
import com.ruoyi.wms.domain.entity.ReceivingTask;
import com.ruoyi.wms.mapper.PurchaseOrderMapper;
import com.ruoyi.wms.mapper.ReceiptOrderDetailMapper;
import com.ruoyi.wms.mapper.ReceiptOrderMapper;
import com.ruoyi.wms.mapper.ReceivingTaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * 收货任务 + 收货 + 质检
 */
@RequiredArgsConstructor
@Service
public class ReceivingTaskService {

    private final ReceivingTaskMapper receivingTaskMapper;
    private final ReceiptOrderMapper receiptOrderMapper;
    private final ReceiptOrderDetailMapper receiptOrderDetailMapper;
    private final PurchaseOrderMapper purchaseOrderMapper;
    private final InventoryService inventoryService;
    private final com.ruoyi.wms.mapper.ItemSkuMapper itemSkuMapper;
    private final com.ruoyi.wms.mapper.ItemMapper itemMapper;
    private final com.ruoyi.wms.mapper.PurchaseOrderDetailMapper purchaseOrderDetailMapper;
    private final com.ruoyi.wms.mapper.InventoryLocationMapper inventoryLocationMapper;

    public void ensureTask(Long purchaseOrderId, Long receiptOrderId) {
        Long exists = receivingTaskMapper.selectCount(Wrappers.<ReceivingTask>lambdaQuery()
            .eq(ReceivingTask::getReceiptOrderId, receiptOrderId));
        if (exists != null && exists > 0) {
            return;
        }
        PurchaseOrder po = purchaseOrderMapper.selectById(purchaseOrderId);
        ReceivingTask task = new ReceivingTask();
        task.setTaskNo("SH" + (po == null ? receiptOrderId : po.getOrderNo()));
        task.setPurchaseOrderId(purchaseOrderId);
        task.setPurchaseOrderNo(po == null ? null : po.getOrderNo());
        task.setReceiptOrderId(receiptOrderId);
        task.setStatus(0);
        receivingTaskMapper.insert(task);
    }

    /**
     * 扫描物流单号登记
     */
    @Transactional
    public void registerLogistics(Long receiptOrderId, String logisticsNo) {
        if (logisticsNo == null || logisticsNo.trim().isEmpty()) {
            throw new BaseException("物流单号不能为空");
        }
        ReceiptOrder receipt = receiptOrderMapper.selectById(receiptOrderId);
        if (receipt == null) {
            throw new BaseException("入库单不存在");
        }
        if (receipt.getReceiveStatus() != null && receipt.getReceiveStatus() > 0) {
            throw new BaseException("该入库单已收货，不能重复登记物流单号");
        }
        receiptOrderMapper.update(null, Wrappers.<ReceiptOrder>lambdaUpdate()
            .eq(ReceiptOrder::getId, receiptOrderId)
            .set(ReceiptOrder::getLogisticsNo, logisticsNo.trim()));
        receivingTaskMapper.update(null, Wrappers.<ReceivingTask>lambdaUpdate()
            .eq(ReceivingTask::getReceiptOrderId, receiptOrderId)
            .set(ReceivingTask::getLogisticsNo, logisticsNo.trim()));
    }

    /**
     * 收货完成：入库单/明细 -> 待质检；收货数量=计划数量
     */
    @Transactional
    public void completeReceive(Long receiptOrderId) {
        completeReceive(receiptOrderId, null);
    }

    public void completeReceive(Long receiptOrderId, java.util.Map<Long, BigDecimal> receivedMap) {
        ReceiptOrder receipt = receiptOrderMapper.selectById(receiptOrderId);
        if (receipt == null) {
            throw new BaseException("入库单不存在");
        }
        if (receipt.getReceiveStatus() != null && receipt.getReceiveStatus() > 0) {
            throw new BaseException("该入库单已收货");
        }
        List<ReceiptOrderDetail> details = receiptOrderDetailMapper.selectList(
            Wrappers.<ReceiptOrderDetail>lambdaQuery().eq(ReceiptOrderDetail::getOrderId, receiptOrderId));
        for (ReceiptOrderDetail detail : details) {
            BigDecimal received = receivedMap == null ? null : receivedMap.get(detail.getSkuId());
            detail.setReceivedQuantity(received == null ? detail.getQuantity() : received);
            receiptOrderDetailMapper.updateById(detail);
        }
        receiptOrderMapper.update(null, Wrappers.<ReceiptOrder>lambdaUpdate()
            .eq(ReceiptOrder::getId, receiptOrderId)
            .set(ReceiptOrder::getReceiveStatus, 1)
            .set(ReceiptOrder::getQcStatus, 0));
        receivingTaskMapper.update(null, Wrappers.<ReceivingTask>lambdaUpdate()
            .eq(ReceivingTask::getReceiptOrderId, receiptOrderId)
            .set(ReceivingTask::getStatus, 1)
            .set(ReceivingTask::getReceiveTime, LocalDateTime.now()));
    }

    /**
     * 质检提交：合格数量进入待上架；不合格数量自动上架到不良品区并登记批次
     */
    @Transactional
    public void submitQc(Long receiptOrderId, List<Map<String, Object>> detailList) {
        ReceiptOrder receipt = receiptOrderMapper.selectById(receiptOrderId);
        if (receipt == null) {
            throw new BaseException("入库单不存在");
        }
        if (receipt.getReceiveStatus() == null || receipt.getReceiveStatus() != 1) {
            throw new BaseException("请先完成收货后再质检");
        }
        if (detailList == null || detailList.isEmpty()) {
            throw new BaseException("质检明细不能为空");
        }
        java.util.List<ReceiptOrderDetail> allDetails = receiptOrderDetailMapper.selectList(
            Wrappers.<ReceiptOrderDetail>lambdaQuery().eq(ReceiptOrderDetail::getOrderId, receiptOrderId));
        java.util.Set<Long> providedIds = new java.util.HashSet<>();
        for (Map<String, Object> item : detailList) {
            providedIds.add(Long.valueOf(String.valueOf(item.get("id"))));
        }
        for (ReceiptOrderDetail detail : allDetails) {
            if (!providedIds.contains(detail.getId())) {
                throw new BaseException("请完成所有入库明细的质检");
            }
        }
        String batchNo = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        for (Map<String, Object> item : detailList) {
            Long detailId = Long.valueOf(String.valueOf(item.get("id")));
            BigDecimal qualified = toDecimal(item.get("qualifiedQuantity"));
            BigDecimal unqualified = toDecimal(item.get("unqualifiedQuantity"));
            String defectReason = item.get("defectReason") == null ? null : String.valueOf(item.get("defectReason"));
            ReceiptOrderDetail detail = receiptOrderDetailMapper.selectById(detailId);
            if (detail == null) {
                continue;
            }
            BigDecimal received = detail.getReceivedQuantity() == null ? BigDecimal.ZERO : detail.getReceivedQuantity();
            if (qualified.add(unqualified).compareTo(received) != 0) {
                throw new BaseException("合格数量与不合格数量之和必须等于收货数量");
            }
            if (unqualified.signum() > 0 && (defectReason == null || defectReason.trim().isEmpty())) {
                throw new BaseException("存在不合格数量时必须填写不合格原因");
            }
            detail.setQualifiedQuantity(qualified);
            detail.setUnqualifiedQuantity(unqualified);
            detail.setPendingPutawayQuantity(qualified);
            detail.setDefectReason(defectReason);
            detail.setBatchNo(batchNo);
            receiptOrderDetailMapper.updateById(detail);

            if (unqualified.signum() > 0) {
                // 不合格品自动上架到该仓库的不良品区货位
                com.ruoyi.wms.domain.entity.InventoryLocation defectLocation = inventoryLocationMapper.selectOne(
                    Wrappers.<com.ruoyi.wms.domain.entity.InventoryLocation>lambdaQuery()
                        .eq(com.ruoyi.wms.domain.entity.InventoryLocation::getWarehouseId, detail.getWarehouseId())
                        .eq(com.ruoyi.wms.domain.entity.InventoryLocation::getAreaType, 2)
                        .orderByAsc(com.ruoyi.wms.domain.entity.InventoryLocation::getStockCode)
                        .last("limit 1"));
                String defectCode = defectLocation == null ? "DEFECT-01" : defectLocation.getStockCode();
                Inventory defective = new Inventory();
                defective.setWarehouseId(detail.getWarehouseId());
                defective.setSkuId(detail.getSkuId());
                defective.setStockCode(defectCode);
                defective.setQuantity(unqualified);
                defective.setLockedQuantity(BigDecimal.ZERO);
                defective.setBatchNo(batchNo);
                defective.setQualityStatus(2);
                defective.setDefectReason(defectReason);
                defective.setPurchaseOrderId(receipt.getSourceOrderId());
                defective.setMoveCount(0);
                inventoryService.save(defective);
                inventoryService.refreshLocationVolume(detail.getWarehouseId(), defectCode);
            }
        }
        List<ReceiptOrderDetail> all = receiptOrderDetailMapper.selectList(
            Wrappers.<ReceiptOrderDetail>lambdaQuery().eq(ReceiptOrderDetail::getOrderId, receiptOrderId));
        boolean noPending = all.stream().allMatch(d -> d.getPendingPutawayQuantity() == null
            || d.getPendingPutawayQuantity().signum() <= 0);
        receiptOrderMapper.update(null, Wrappers.<ReceiptOrder>lambdaUpdate()
            .eq(ReceiptOrder::getId, receiptOrderId)
            .set(ReceiptOrder::getQcStatus, 2)
            .set(ReceiptOrder::getReceiveStatus, noPending ? 3 : 2)
            .set(ReceiptOrder::getOrderStatus, noPending ? ServiceConstants.ReceiptOrderStatus.FINISH : ServiceConstants.ReceiptOrderStatus.PENDING));
        syncPurchaseQuantities(receipt.getSourceOrderId());
    }

    /**
     * PAD 待收货任务列表
     */
    public java.util.List<java.util.Map<String, Object>> listPending() {
        java.util.List<ReceivingTask> tasks = receivingTaskMapper.selectList(
            Wrappers.<ReceivingTask>lambdaQuery().eq(ReceivingTask::getStatus, 0)
                .orderByDesc(ReceivingTask::getId));
        // 兼容历史数据：已生成待收货入库单但尚无收货任务的，自动补建任务
        java.util.List<ReceiptOrder> orphanReceipts = receiptOrderMapper.selectList(
            Wrappers.<ReceiptOrder>lambdaQuery()
                .eq(ReceiptOrder::getReceiptType, ServiceConstants.ReceiptType.PURCHASE)
                .eq(ReceiptOrder::getReceiveStatus, 0));
        for (ReceiptOrder receipt : orphanReceipts) {
            boolean exists = tasks.stream().anyMatch(t -> java.util.Objects.equals(t.getReceiptOrderId(), receipt.getId()));
            if (!exists && receipt.getSourceOrderId() != null) {
                ensureTask(receipt.getSourceOrderId(), receipt.getId());
                ReceivingTask created = receivingTaskMapper.selectOne(Wrappers.<ReceivingTask>lambdaQuery()
                    .eq(ReceivingTask::getReceiptOrderId, receipt.getId()).last("limit 1"));
                if (created != null) {
                    tasks.add(created);
                }
            }
        }
        java.util.List<java.util.Map<String, Object>> result = new java.util.ArrayList<>();
        for (ReceivingTask task : tasks) {
            ReceiptOrder receipt = receiptOrderMapper.selectById(task.getReceiptOrderId());
            if (receipt != null && receipt.getReceiveStatus() != null && receipt.getReceiveStatus() > 0) {
                continue;
            }
            if (receipt != null && !com.ruoyi.wms.utils.WarehouseScopeUtils.contains(receipt.getWarehouseId())) {
                continue;
            }
            java.util.Map<String, Object> item = new java.util.LinkedHashMap<>();
            item.put("taskId", task.getId());
            item.put("taskNo", task.getTaskNo());
            item.put("purchaseOrderId", task.getPurchaseOrderId());
            item.put("purchaseOrderNo", task.getPurchaseOrderNo());
            item.put("receiptOrderId", task.getReceiptOrderId());
            item.put("receiptOrderNo", receipt == null ? null : receipt.getOrderNo());
            item.put("logisticsNo", task.getLogisticsNo());
            result.add(item);
        }
        return result;
    }

    /**
     * PAD：按采购单号 + 物流单号确认收货
     */
    @Transactional
    public Long confirmReceiveByPurchaseNo(String purchaseOrderNo, String logisticsNo) {
        if (purchaseOrderNo == null || purchaseOrderNo.trim().isEmpty()) {
            throw new BaseException("请扫描或输入采购单号");
        }
        PurchaseOrder po = purchaseOrderMapper.selectOne(Wrappers.<PurchaseOrder>lambdaQuery()
            .eq(PurchaseOrder::getOrderNo, purchaseOrderNo.trim()).last("limit 1"));
        if (po == null) {
            throw new BaseException("采购单不存在：" + purchaseOrderNo);
        }
        ReceivingTask task = receivingTaskMapper.selectOne(Wrappers.<ReceivingTask>lambdaQuery()
            .eq(ReceivingTask::getPurchaseOrderId, po.getId())
            .eq(ReceivingTask::getStatus, 0)
            .orderByDesc(ReceivingTask::getId).last("limit 1"));
        if (task == null) {
            // 历史数据：按采购单找待收货入库单补建任务
            ReceiptOrder pendingReceipt = receiptOrderMapper.selectOne(Wrappers.<ReceiptOrder>lambdaQuery()
                .eq(ReceiptOrder::getSourceOrderId, po.getId())
                .eq(ReceiptOrder::getReceiptType, ServiceConstants.ReceiptType.PURCHASE)
                .eq(ReceiptOrder::getReceiveStatus, 0)
                .orderByDesc(ReceiptOrder::getId).last("limit 1"));
            if (pendingReceipt != null) {
                ensureTask(po.getId(), pendingReceipt.getId());
                task = receivingTaskMapper.selectOne(Wrappers.<ReceivingTask>lambdaQuery()
                    .eq(ReceivingTask::getReceiptOrderId, pendingReceipt.getId()).last("limit 1"));
            }
        }
        if (task == null) {
            throw new BaseException("该采购单没有待收货任务");
        }
        ReceiptOrder receipt = receiptOrderMapper.selectById(task.getReceiptOrderId());
        if (receipt == null) {
            throw new BaseException("收货任务关联的入库单不存在");
        }
        if (receipt.getReceiveStatus() != null && receipt.getReceiveStatus() > 0) {
            throw new BaseException("该采购单已收货，不能重复收货");
        }
        registerLogistics(receipt.getId(), logisticsNo);
        completeReceive(receipt.getId());
        return receipt.getId();
    }

    /**
     * PAD 待质检入库单（含明细物料信息）
     */
    public java.util.List<java.util.Map<String, Object>> listQcOrders() {
        java.util.List<ReceiptOrder> receipts = receiptOrderMapper.selectList(
            Wrappers.<ReceiptOrder>lambdaQuery()
                .eq(ReceiptOrder::getReceiptType, ServiceConstants.ReceiptType.PURCHASE)
                .eq(ReceiptOrder::getReceiveStatus, 1)
                .in(!com.ruoyi.wms.utils.WarehouseScopeUtils.getWarehouseIds().isEmpty(),
                    ReceiptOrder::getWarehouseId, com.ruoyi.wms.utils.WarehouseScopeUtils.getWarehouseIds())
                .orderByDesc(ReceiptOrder::getId));
        java.util.List<java.util.Map<String, Object>> result = new java.util.ArrayList<>();
        for (ReceiptOrder receipt : receipts) {
            java.util.List<ReceiptOrderDetail> details = receiptOrderDetailMapper.selectList(
                Wrappers.<ReceiptOrderDetail>lambdaQuery().eq(ReceiptOrderDetail::getOrderId, receipt.getId()));
            java.util.List<java.util.Map<String, Object>> detailList = new java.util.ArrayList<>();
            for (ReceiptOrderDetail detail : details) {
                java.util.Map<String, Object> item = new java.util.LinkedHashMap<>();
                item.put("detailId", detail.getId());
                item.put("skuId", detail.getSkuId());
                com.ruoyi.wms.domain.entity.ItemSku sku = detail.getSkuId() == null ? null : itemSkuMapper.selectById(detail.getSkuId());
                com.ruoyi.wms.domain.entity.Item material = sku == null || sku.getItemId() == null ? null : itemMapper.selectById(sku.getItemId());
                item.put("skuCode", sku == null ? null : sku.getSkuCode());
                item.put("itemCode", material == null ? null : material.getItemCode());
                item.put("itemName", material == null ? null : material.getItemName());
                item.put("itemModel", material == null ? null : material.getItemModel());
                item.put("spec", sku == null ? null : sku.getSpec());
                item.put("length", sku == null ? null : sku.getLength());
                item.put("width", sku == null ? null : sku.getWidth());
                item.put("height", sku == null ? null : sku.getHeight());
                item.put("volume", sku == null ? null : sku.getVolume());
                item.put("netWeight", sku == null ? null : sku.getNetWeight());
                item.put("receivedQuantity", detail.getReceivedQuantity());
                item.put("qualifiedQuantity", detail.getQualifiedQuantity());
                item.put("unqualifiedQuantity", detail.getUnqualifiedQuantity());
                item.put("defectReason", detail.getDefectReason());
                detailList.add(item);
            }
            java.util.Map<String, Object> order = new java.util.LinkedHashMap<>();
            order.put("receiptId", receipt.getId());
            order.put("receiptNo", receipt.getOrderNo());
            order.put("warehouseId", receipt.getWarehouseId());
            order.put("logisticsNo", receipt.getLogisticsNo());
            order.put("details", detailList);
            result.add(order);
        }
        return result;
    }

    /**
     * 汇总采购单实收/入库数量：实收数量=所有已收货数量（含质检不合格），入库数量=质检合格数量
     */
    public void syncPurchaseQuantities(Long purchaseOrderId) {
        if (purchaseOrderId == null) {
            return;
        }
        java.util.List<ReceiptOrder> receipts = receiptOrderMapper.selectList(Wrappers.<ReceiptOrder>lambdaQuery()
            .eq(ReceiptOrder::getSourceOrderId, purchaseOrderId)
            .eq(ReceiptOrder::getReceiptType, ServiceConstants.ReceiptType.PURCHASE));
        java.util.Map<Long, BigDecimal> receivedMap = new java.util.HashMap<>();
        java.util.Map<Long, BigDecimal> qualifiedMap = new java.util.HashMap<>();
        for (ReceiptOrder receipt : receipts) {
            java.util.List<ReceiptOrderDetail> details = receiptOrderDetailMapper.selectList(
                Wrappers.<ReceiptOrderDetail>lambdaQuery().eq(ReceiptOrderDetail::getOrderId, receipt.getId()));
            for (ReceiptOrderDetail detail : details) {
                BigDecimal received = detail.getReceivedQuantity() == null ? BigDecimal.ZERO : detail.getReceivedQuantity();
                BigDecimal qualified = detail.getQualifiedQuantity() == null ? BigDecimal.ZERO : detail.getQualifiedQuantity();
                receivedMap.merge(detail.getSkuId(), received, BigDecimal::add);
                qualifiedMap.merge(detail.getSkuId(), qualified, BigDecimal::add);
            }
        }
        java.util.List<com.ruoyi.wms.domain.entity.PurchaseOrderDetail> poDetails = purchaseOrderDetailMapper.selectList(
            Wrappers.<com.ruoyi.wms.domain.entity.PurchaseOrderDetail>lambdaQuery()
                .eq(com.ruoyi.wms.domain.entity.PurchaseOrderDetail::getOrderId, purchaseOrderId));
        for (com.ruoyi.wms.domain.entity.PurchaseOrderDetail poDetail : poDetails) {
            BigDecimal received = receivedMap.getOrDefault(poDetail.getSkuId(), BigDecimal.ZERO);
            BigDecimal qualified = qualifiedMap.getOrDefault(poDetail.getSkuId(), BigDecimal.ZERO);
            BigDecimal returnQty = poDetail.getReturnQuantity() == null ? BigDecimal.ZERO : poDetail.getReturnQuantity();
            poDetail.setInboundQuantity(qualified);
            poDetail.setActualQuantity(received.subtract(returnQty));
            purchaseOrderDetailMapper.updateById(poDetail);
        }
    }

    /**
     * PAD 收货：按采购单号返回采购明细（供人工核对到货数量）
     */
    public java.util.Map<String, Object> getReceiveDetail(String purchaseOrderNo) {
        PurchaseOrder po = purchaseOrderMapper.selectOne(Wrappers.<PurchaseOrder>lambdaQuery()
            .eq(PurchaseOrder::getOrderNo, purchaseOrderNo == null ? null : purchaseOrderNo.trim()).last("limit 1"));
        if (po == null) {
            throw new BaseException("采购单不存在：" + purchaseOrderNo);
        }
        ReceivingTask task = receivingTaskMapper.selectOne(Wrappers.<ReceivingTask>lambdaQuery()
            .eq(ReceivingTask::getPurchaseOrderId, po.getId())
            .eq(ReceivingTask::getStatus, 0)
            .orderByDesc(ReceivingTask::getId).last("limit 1"));
        if (task == null) {
            throw new BaseException("该采购单没有待收货任务");
        }
        ReceiptOrder receipt = receiptOrderMapper.selectById(task.getReceiptOrderId());
        if (receipt != null) {
            org.springframework.util.Assert.isTrue(com.ruoyi.wms.utils.WarehouseScopeUtils.contains(receipt.getWarehouseId()), "无权操作该仓库的入库单");
        }
        java.util.Map<Long, BigDecimal> receivedMap = new java.util.HashMap<>();
        if (receipt != null) {
            java.util.List<ReceiptOrderDetail> receiptDetails = receiptOrderDetailMapper.selectList(
                Wrappers.<ReceiptOrderDetail>lambdaQuery().eq(ReceiptOrderDetail::getOrderId, receipt.getId()));
            for (ReceiptOrderDetail detail : receiptDetails) {
                receivedMap.put(detail.getSkuId(), detail.getReceivedQuantity() == null
                    ? BigDecimal.ZERO : detail.getReceivedQuantity());
            }
        }
        java.util.List<com.ruoyi.wms.domain.entity.PurchaseOrderDetail> poDetails = purchaseOrderDetailMapper.selectList(
            Wrappers.<com.ruoyi.wms.domain.entity.PurchaseOrderDetail>lambdaQuery()
                .eq(com.ruoyi.wms.domain.entity.PurchaseOrderDetail::getOrderId, po.getId()));
        java.util.List<java.util.Map<String, Object>> details = new java.util.ArrayList<>();
        for (com.ruoyi.wms.domain.entity.PurchaseOrderDetail poDetail : poDetails) {
            com.ruoyi.wms.domain.entity.ItemSku sku = poDetail.getSkuId() == null ? null : itemSkuMapper.selectById(poDetail.getSkuId());
            com.ruoyi.wms.domain.entity.Item item = sku == null || sku.getItemId() == null ? null : itemMapper.selectById(sku.getItemId());
            java.util.Map<String, Object> detail = new java.util.LinkedHashMap<>();
            detail.put("purchaseDetailId", poDetail.getId());
            detail.put("skuId", poDetail.getSkuId());
            detail.put("itemCode", item == null ? null : item.getItemCode());
            detail.put("itemName", item == null ? null : item.getItemName());
            detail.put("itemModel", item == null ? null : item.getItemModel());
            detail.put("spec", sku == null ? null : sku.getSpec());
            detail.put("length", sku == null ? null : sku.getLength());
            detail.put("width", sku == null ? null : sku.getWidth());
            detail.put("height", sku == null ? null : sku.getHeight());
            detail.put("volume", sku == null ? null : sku.getVolume());
            detail.put("netWeight", sku == null ? null : sku.getNetWeight());
            detail.put("purchaseQuantity", poDetail.getPurchaseQuantity());
            detail.put("receivedQuantity", receivedMap.getOrDefault(poDetail.getSkuId(), BigDecimal.ZERO));
            details.add(detail);
        }
        java.util.Map<String, Object> result = new java.util.LinkedHashMap<>();
        result.put("purchaseOrderId", po.getId());
        result.put("purchaseOrderNo", po.getOrderNo());
        result.put("receiptOrderId", task.getReceiptOrderId());
        result.put("receiptOrderNo", receipt == null ? null : receipt.getOrderNo());
        result.put("details", details);
        return result;
    }

    /**
     * PAD 收货：按采购单号 + 物流单号确认收货，可传入人工核对的到货数量
     */
    @Transactional
    public Long confirmReceiveByPurchaseNo(String purchaseOrderNo, String logisticsNo,
                                           java.util.List<java.util.Map<String, Object>> arrivedDetails) {
        if (purchaseOrderNo == null || purchaseOrderNo.trim().isEmpty()) {
            throw new BaseException("请扫描或输入采购单号");
        }
        PurchaseOrder po = purchaseOrderMapper.selectOne(Wrappers.<PurchaseOrder>lambdaQuery()
            .eq(PurchaseOrder::getOrderNo, purchaseOrderNo.trim()).last("limit 1"));
        if (po == null) {
            throw new BaseException("采购单不存在：" + purchaseOrderNo);
        }
        ReceivingTask task = receivingTaskMapper.selectOne(Wrappers.<ReceivingTask>lambdaQuery()
            .eq(ReceivingTask::getPurchaseOrderId, po.getId())
            .eq(ReceivingTask::getStatus, 0)
            .orderByDesc(ReceivingTask::getId).last("limit 1"));
        if (task == null) {
            throw new BaseException("该采购单没有待收货任务");
        }
        ReceiptOrder receipt = receiptOrderMapper.selectById(task.getReceiptOrderId());
        if (receipt == null) {
            throw new BaseException("收货任务关联的入库单不存在");
        }
        org.springframework.util.Assert.isTrue(com.ruoyi.wms.utils.WarehouseScopeUtils.contains(receipt.getWarehouseId()), "无权操作该仓库的入库单");
        if (receipt.getReceiveStatus() != null && receipt.getReceiveStatus() > 0) {
            throw new BaseException("该采购单已收货，不能重复收货");
        }
        registerLogistics(receipt.getId(), logisticsNo);
        java.util.Map<Long, BigDecimal> receivedMap = new java.util.HashMap<>();
        if (arrivedDetails != null) {
            for (java.util.Map<String, Object> item : arrivedDetails) {
                Object skuIdValue = item.get("skuId");
                if (skuIdValue == null) {
                    continue;
                }
                Long skuId = Long.valueOf(String.valueOf(skuIdValue));
                receivedMap.merge(skuId, toDecimal(item.get("receivedQuantity")), BigDecimal::add);
            }
        }
        completeReceive(receipt.getId(), receivedMap.isEmpty() ? null : receivedMap);
        return receipt.getId();
    }

    /**
     * PAD 拒绝收货：收货任务置为拒收，入库单作废
     */
    @Transactional
    public void rejectReceive(String purchaseOrderNo, String reason) {
        if (purchaseOrderNo == null || purchaseOrderNo.trim().isEmpty()) {
            throw new BaseException("请扫描或输入采购单号");
        }
        PurchaseOrder po = purchaseOrderMapper.selectOne(Wrappers.<PurchaseOrder>lambdaQuery()
            .eq(PurchaseOrder::getOrderNo, purchaseOrderNo.trim()).last("limit 1"));
        if (po == null) {
            throw new BaseException("采购单不存在：" + purchaseOrderNo);
        }
        ReceivingTask task = receivingTaskMapper.selectOne(Wrappers.<ReceivingTask>lambdaQuery()
            .eq(ReceivingTask::getPurchaseOrderId, po.getId())
            .eq(ReceivingTask::getStatus, 0)
            .orderByDesc(ReceivingTask::getId).last("limit 1"));
        if (task == null) {
            throw new BaseException("该采购单没有待收货任务");
        }
        ReceiptOrder rejectReceipt = receiptOrderMapper.selectById(task.getReceiptOrderId());
        if (rejectReceipt != null) {
            org.springframework.util.Assert.isTrue(com.ruoyi.wms.utils.WarehouseScopeUtils.contains(rejectReceipt.getWarehouseId()), "无权操作该仓库的入库单");
        }
        receivingTaskMapper.update(null, Wrappers.<ReceivingTask>lambdaUpdate()
            .eq(ReceivingTask::getId, task.getId())
            .set(ReceivingTask::getStatus, 2)
            .set(ReceivingTask::getReceiveTime, LocalDateTime.now()));
        ReceiptOrder receipt = receiptOrderMapper.selectById(task.getReceiptOrderId());
        if (receipt != null) {
            String remark = receipt.getRemark() == null ? "" : receipt.getRemark();
            remark = remark + "；拒收原因：" + (reason == null || reason.trim().isEmpty() ? "未填写" : reason.trim());
            receiptOrderMapper.update(null, Wrappers.<ReceiptOrder>lambdaUpdate()
                .eq(ReceiptOrder::getId, receipt.getId())
                .set(ReceiptOrder::getReceiveStatus, 4)
                .set(ReceiptOrder::getOrderStatus, ServiceConstants.ReceiptOrderStatus.INVALID)
                .set(ReceiptOrder::getRemark, remark));
        }
    }

    private BigDecimal toDecimal(Object value) {
        if (value == null || String.valueOf(value).trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(String.valueOf(value));
    }
}
