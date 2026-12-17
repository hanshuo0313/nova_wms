package com.ruoyi.wms.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ruoyi.common.core.exception.base.BaseException;
import com.ruoyi.wms.domain.bo.ReceiptOrderDetailBo;
import com.ruoyi.wms.domain.entity.InventoryLocation;
import com.ruoyi.wms.domain.entity.Item;
import com.ruoyi.wms.domain.entity.ItemSku;
import com.ruoyi.wms.domain.entity.Warehouse;
import com.ruoyi.wms.mapper.InventoryLocationMapper;
import com.ruoyi.wms.mapper.ItemMapper;
import com.ruoyi.wms.mapper.ItemSkuMapper;
import com.ruoyi.wms.mapper.WarehouseMapper;
import com.ruoyi.wms.utils.WarehouseScopeUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 初始库存导入：解析模版、校验、预览与确认导入
 */
@RequiredArgsConstructor
@Service
public class InventoryImportService {

    private final WarehouseMapper warehouseMapper;
    private final ItemMapper itemMapper;
    private final ItemSkuMapper itemSkuMapper;
    private final InventoryLocationMapper inventoryLocationMapper;
    private final InventoryService inventoryService;

    /**
     * 解析模版行：仓库名称、物料编码、货位、数量
     */
    public List<Map<String, Object>> preview(List<Map<Integer, String>> rows) {
        List<Map<String, Object>> result = new ArrayList<>();
        if (rows == null) {
            return result;
        }
        int index = 1;
        for (Map<Integer, String> row : rows) {
            index++;
            String warehouseName = cell(row, 0);
            String itemCode = cell(row, 1);
            String stockCode = cell(row, 2);
            String quantityText = cell(row, 3);
            if (warehouseName.isEmpty() && itemCode.isEmpty() && stockCode.isEmpty() && quantityText.isEmpty()) {
                continue;
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("rowNo", index);
            item.put("warehouseName", warehouseName);
            item.put("itemCode", itemCode);
            item.put("stockCode", stockCode);
            item.put("quantity", quantityText);
            item.put("error", null);
            try {
                Warehouse warehouse = warehouseMapper.selectOne(Wrappers.<Warehouse>lambdaQuery()
                    .eq(Warehouse::getWarehouseName, warehouseName).last("limit 1"));
                if (warehouse == null) {
                    throw new BaseException("仓库不存在");
                }
                if (!WarehouseScopeUtils.contains(warehouse.getId())) {
                    throw new BaseException("无权导入该仓库");
                }
                Item material = itemMapper.selectOne(Wrappers.<Item>lambdaQuery()
                    .eq(Item::getItemCode, itemCode).last("limit 1"));
                if (material == null) {
                    throw new BaseException("物料编码不存在");
                }
                ItemSku sku = itemSkuMapper.selectOne(Wrappers.<ItemSku>lambdaQuery()
                    .eq(ItemSku::getItemId, material.getId()).last("limit 1"));
                if (sku == null) {
                    throw new BaseException("物料规格不存在");
                }
                InventoryLocation location = inventoryLocationMapper.selectOne(Wrappers.<InventoryLocation>lambdaQuery()
                    .eq(InventoryLocation::getWarehouseId, warehouse.getId())
                    .eq(InventoryLocation::getStockCode, stockCode).last("limit 1"));
                if (location == null) {
                    throw new BaseException("货位不存在或不属于该仓库");
                }
                if (location.getAreaType() != null && location.getAreaType() == 2) {
                    throw new BaseException("初始库存只能导入良品区货位");
                }
                BigDecimal quantity;
                try {
                    quantity = new BigDecimal(quantityText);
                } catch (Exception e) {
                    throw new BaseException("数量格式不正确");
                }
                if (quantity.signum() <= 0) {
                    throw new BaseException("数量必须大于0");
                }
                item.put("warehouseId", warehouse.getId());
                item.put("skuId", sku.getId());
                item.put("itemName", material.getItemName());
                item.put("itemModel", material.getItemModel());
                item.put("spec", sku.getSpec());
                item.put("length", sku.getLength());
                item.put("width", sku.getWidth());
                item.put("height", sku.getHeight());
                item.put("volume", sku.getVolume());
                item.put("netWeight", sku.getNetWeight());
                item.put("quantity", quantity);
                item.put("locationAreaType", location.getAreaType());
            } catch (BaseException e) {
                item.put("error", e.getMessage());
            }
            result.add(item);
        }
        return result;
    }

    /**
     * 确认导入
     */
    @Transactional
    public int confirm(List<Map<String, Object>> rows) {
        if (rows == null || rows.isEmpty()) {
            throw new BaseException("没有可导入的数据");
        }
        List<ReceiptOrderDetailBo> details = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            if (row.get("error") != null && !String.valueOf(row.get("error")).isEmpty()) {
                throw new BaseException("存在校验失败的数据，请修正后重新上传");
            }
            Object warehouseIdValue = row.get("warehouseId");
            Object skuIdValue = row.get("skuId");
            Object stockCodeValue = row.get("stockCode");
            Object quantityValue = row.get("quantity");
            if (warehouseIdValue == null || skuIdValue == null || stockCodeValue == null || quantityValue == null) {
                throw new BaseException("导入数据不完整");
            }
            Long warehouseId = Long.valueOf(String.valueOf(warehouseIdValue));
            if (!WarehouseScopeUtils.contains(warehouseId)) {
                throw new BaseException("无权导入该仓库");
            }
            ReceiptOrderDetailBo detail = new ReceiptOrderDetailBo();
            detail.setWarehouseId(warehouseId);
            detail.setSkuId(Long.valueOf(String.valueOf(skuIdValue)));
            detail.setStockCode(String.valueOf(stockCodeValue));
            detail.setQuantity(new BigDecimal(String.valueOf(quantityValue)));
            details.add(detail);
        }
        inventoryService.add(details);
        return details.size();
    }

    private String cell(Map<Integer, String> row, int index) {
        String value = row.get(index);
        return value == null ? "" : value.trim();
    }
}
