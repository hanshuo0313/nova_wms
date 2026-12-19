package com.ruoyi.wms.service;

import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.MapstructUtils;
import com.ruoyi.common.mybatis.core.page.TableDataInfo;
import com.ruoyi.common.mybatis.core.page.PageQuery;
import com.ruoyi.common.core.utils.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ruoyi.wms.domain.bo.WarehouseBo;
import com.ruoyi.wms.domain.entity.Warehouse;
import com.ruoyi.wms.domain.vo.WarehouseVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.ruoyi.wms.domain.bo.InventoryLocationBo;
import com.ruoyi.wms.domain.vo.InventoryLocationVo;
import com.ruoyi.wms.domain.entity.InventoryLocation;
import com.ruoyi.wms.mapper.InventoryLocationMapper;
import com.ruoyi.wms.utils.WarehouseScopeUtils;
import cn.hutool.core.collection.CollUtil;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 库位管理Service业务层处理
 *
 * @author zcc
 * @date 2026-05-28
 */
@RequiredArgsConstructor
@Service
public class InventoryLocationService {

    private final InventoryLocationMapper inventoryLocationMapper;
    private final com.ruoyi.wms.mapper.InventoryMapper inventoryMapper;
    private final ItemSkuService itemSkuService;
    /**
     * 查询库位管理
     */
    public InventoryLocationVo queryById(Long id){
        return inventoryLocationMapper.selectVoById(id);
    }

    /**
     * 查询库位管理列表
     */
    public TableDataInfo<InventoryLocationVo> queryPageList(InventoryLocationBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<InventoryLocation> lqw = buildQueryWrapper(bo);
        Page<InventoryLocationVo> result = inventoryLocationMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询库位管理列表
     */
    public List<InventoryLocationVo> queryList(InventoryLocationBo bo) {
        LambdaQueryWrapper<InventoryLocation> lqw = buildQueryWrapper(bo);
        return inventoryLocationMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<InventoryLocation> buildQueryWrapper(InventoryLocationBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<InventoryLocation> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getWarehouseId() != null, InventoryLocation::getWarehouseId, bo.getWarehouseId());
        lqw.eq(StringUtils.isNotBlank(bo.getStockCode()), InventoryLocation::getStockCode, bo.getStockCode());
        lqw.like(StringUtils.isNotBlank(bo.getStockCode()), InventoryLocation::getStockCode, bo.getStockCode());
        lqw.eq(StringUtils.isNotBlank(bo.getShelfNo()), InventoryLocation::getShelfNo, bo.getShelfNo());
        lqw.eq(StringUtils.isNotBlank(bo.getColNo()), InventoryLocation::getColNo, bo.getColNo());
        lqw.eq(StringUtils.isNotBlank(bo.getLayerNo()), InventoryLocation::getLayerNo, bo.getLayerNo());
        lqw.eq(bo.getStatus() != null, InventoryLocation::getStatus, bo.getStatus());
        lqw.eq(bo.getAreaType() != null, InventoryLocation::getAreaType, bo.getAreaType());
        // 仓库数据权限过滤
        List<Long> warehouseScopeIds = WarehouseScopeUtils.getWarehouseIds();
        lqw.in(CollUtil.isNotEmpty(warehouseScopeIds), InventoryLocation::getWarehouseId, warehouseScopeIds);
        lqw.orderByAsc(InventoryLocation::getStockCode);
        return lqw;
    }

    /**
     * 依据库位编码解析 货架-列-层（如 CS01-02-03 → cs01 / 02 / 03），并计算容积
     */
    private void normalize(InventoryLocation location) {
        String code = location.getStockCode();
        if (StringUtils.isNotBlank(code)) {
            String[] parts = code.split("-");
            if (StringUtils.isBlank(location.getShelfNo()) && parts.length > 0) {
                location.setShelfNo(parts[0]);
            }
            if (StringUtils.isBlank(location.getColNo()) && parts.length > 1) {
                location.setColNo(parts[1]);
            }
            if (StringUtils.isBlank(location.getLayerNo()) && parts.length > 2) {
                location.setLayerNo(parts[2]);
            }
        }
        if (location.getLength() != null && location.getWidth() != null && location.getHeight() != null) {
            // 最大体积始终由长宽高实时换算：单位 cm，结果 m³，保留 3 位小数
            location.setVolume(location.getLength()
                .multiply(location.getWidth())
                .multiply(location.getHeight())
                .divide(new java.math.BigDecimal("1000000"), 3, java.math.RoundingMode.HALF_UP));
        }
        // 先计算最大体积，再为新增/未维护可用体积的货位初始化可用体积
        if (location.getAvailableVolume() == null) {
            location.setAvailableVolume(location.getVolume());
        }
    }

    /**
     * 入库推荐库位：空闲库位中优先容积最小且能容纳物料体积的库位
     */
    public List<InventoryLocationVo> recommend(Long warehouseId, java.math.BigDecimal volume, Integer limit) {
        return recommend(warehouseId, null, null, volume, limit);
    }

    /**
     * 入库推荐库位：可用体积足够时，优先推荐已存放同 SKU 的货位，其次推荐可用体积最小的空闲货位
     */
    public List<InventoryLocationVo> recommend(Long warehouseId, Long skuId, java.math.BigDecimal quantity,
                                               java.math.BigDecimal volume, Integer limit) {
        java.math.BigDecimal required = volume;
        if (skuId != null && quantity != null && quantity.signum() > 0) {
            com.ruoyi.wms.domain.entity.ItemSku sku = itemSkuService.getById(skuId);
            if (sku != null && sku.getVolume() != null) {
                required = sku.getVolume().multiply(quantity);
            }
        }
        List<InventoryLocation> locations = inventoryLocationMapper.selectList(Wrappers.<InventoryLocation>lambdaQuery()
            .eq(warehouseId != null, InventoryLocation::getWarehouseId, warehouseId)
            .and(w -> w.isNull(InventoryLocation::getAreaType).or().eq(InventoryLocation::getAreaType, 1)));
        java.util.Map<String, Boolean> sameSkuMap = new java.util.HashMap<>();
        if (skuId != null && warehouseId != null) {
            for (InventoryLocation location : locations) {
                Long count = inventoryMapper.selectCount(Wrappers.<com.ruoyi.wms.domain.entity.Inventory>lambdaQuery()
                    .eq(com.ruoyi.wms.domain.entity.Inventory::getWarehouseId, warehouseId)
                    .eq(com.ruoyi.wms.domain.entity.Inventory::getSkuId, skuId)
                    .eq(com.ruoyi.wms.domain.entity.Inventory::getStockCode, location.getStockCode())
                    .gt(com.ruoyi.wms.domain.entity.Inventory::getQuantity, java.math.BigDecimal.ZERO));
                sameSkuMap.put(location.getStockCode(), count != null && count > 0);
            }
        }
        java.math.BigDecimal finalRequired = required;
        List<InventoryLocation> candidates = locations.stream()
            .filter(l -> {
                java.math.BigDecimal available = l.getAvailableVolume() != null ? l.getAvailableVolume() : l.getVolume();
                return available == null || finalRequired == null || available.compareTo(finalRequired) >= 0;
            })
            .sorted((a, b) -> {
                boolean sameA = sameSkuMap.getOrDefault(a.getStockCode(), false);
                boolean sameB = sameSkuMap.getOrDefault(b.getStockCode(), false);
                if (sameA != sameB) {
                    return sameA ? -1 : 1;
                }
                java.math.BigDecimal avA = a.getAvailableVolume() != null ? a.getAvailableVolume() : a.getVolume();
                java.math.BigDecimal avB = b.getAvailableVolume() != null ? b.getAvailableVolume() : b.getVolume();
                if (avA == null) {
                    return 1;
                }
                if (avB == null) {
                    return -1;
                }
                return avA.compareTo(avB);
            })
            .limit(limit == null || limit <= 0 ? 20 : limit)
            .collect(java.util.stream.Collectors.toList());
        return MapstructUtils.convert(candidates, InventoryLocationVo.class);
    }

    /**
     * 按体积拆分上架货位：优先指定货位，其次同 SKU 货位，容量不足时分配到多个良品区货位
     */
    public List<java.util.Map<String, Object>> splitLocation(Long warehouseId, Long skuId,
                                                             java.math.BigDecimal quantity,
                                                             String preferredStockCode) {
        List<java.util.Map<String, Object>> result = new java.util.ArrayList<>();
        if (warehouseId == null || skuId == null || quantity == null || quantity.signum() <= 0) {
            return result;
        }
        com.ruoyi.wms.domain.entity.ItemSku sku = itemSkuService.getById(skuId);
        java.math.BigDecimal unitVolume = sku == null ? null : sku.getVolume();
        List<InventoryLocation> locations = inventoryLocationMapper.selectList(Wrappers.<InventoryLocation>lambdaQuery()
            .eq(InventoryLocation::getWarehouseId, warehouseId)
            .and(w -> w.isNull(InventoryLocation::getAreaType).or().eq(InventoryLocation::getAreaType, 1)));
        java.util.Map<String, Boolean> sameSkuMap = new java.util.HashMap<>();
        for (InventoryLocation location : locations) {
            Long count = inventoryMapper.selectCount(Wrappers.<com.ruoyi.wms.domain.entity.Inventory>lambdaQuery()
                .eq(com.ruoyi.wms.domain.entity.Inventory::getWarehouseId, warehouseId)
                .eq(com.ruoyi.wms.domain.entity.Inventory::getSkuId, skuId)
                .eq(com.ruoyi.wms.domain.entity.Inventory::getStockCode, location.getStockCode())
                .gt(com.ruoyi.wms.domain.entity.Inventory::getQuantity, java.math.BigDecimal.ZERO));
            sameSkuMap.put(location.getStockCode(), count != null && count > 0);
        }
        locations.sort((a, b) -> {
            boolean prefA = preferredStockCode != null && preferredStockCode.equals(a.getStockCode());
            boolean prefB = preferredStockCode != null && preferredStockCode.equals(b.getStockCode());
            if (prefA != prefB) {
                return prefA ? -1 : 1;
            }
            boolean sameA = sameSkuMap.getOrDefault(a.getStockCode(), false);
            boolean sameB = sameSkuMap.getOrDefault(b.getStockCode(), false);
            if (sameA != sameB) {
                return sameA ? -1 : 1;
            }
            java.math.BigDecimal avA = a.getAvailableVolume() != null ? a.getAvailableVolume() : a.getVolume();
            java.math.BigDecimal avB = b.getAvailableVolume() != null ? b.getAvailableVolume() : b.getVolume();
            if (avA == null) return 1;
            if (avB == null) return -1;
            return avB.compareTo(avA);
        });
        java.math.BigDecimal remaining = quantity;
        for (InventoryLocation location : locations) {
            if (remaining.signum() <= 0) {
                break;
            }
            java.math.BigDecimal available = location.getAvailableVolume() != null
                ? location.getAvailableVolume() : location.getVolume();
            java.math.BigDecimal capacity;
            if (available == null || unitVolume == null || unitVolume.signum() <= 0) {
                capacity = remaining;
            } else {
                capacity = available.divide(unitVolume, 2, java.math.RoundingMode.DOWN);
            }
            if (capacity.signum() <= 0) {
                continue;
            }
            java.math.BigDecimal assign = capacity.min(remaining);
            java.util.Map<String, Object> allocation = new java.util.LinkedHashMap<>();
            allocation.put("stockCode", location.getStockCode());
            allocation.put("quantity", assign);
            allocation.put("availableVolume", available);
            result.add(allocation);
            remaining = remaining.subtract(assign);
        }
        if (remaining.signum() > 0) {
            if (result.isEmpty()) {
                java.util.Map<String, Object> allocation = new java.util.LinkedHashMap<>();
                allocation.put("stockCode", preferredStockCode);
                allocation.put("quantity", remaining);
                result.add(allocation);
            } else {
                java.util.Map<String, Object> first = result.get(0);
                first.put("quantity", ((java.math.BigDecimal) first.get("quantity")).add(remaining));
            }
        }
        return result;
    }

    /**
     * 新增库位管理
     */
    public void insertByBo(InventoryLocationBo bo) {
        // 校验同一仓库下库位编号是否已存在
        boolean exists = inventoryLocationMapper.exists(
            Wrappers.<InventoryLocation>lambdaQuery()
                .eq(InventoryLocation::getWarehouseId, bo.getWarehouseId())
                .eq(InventoryLocation::getStockCode, bo.getStockCode())
        );
        if (exists) {
            throw new ServiceException("该仓库下库位编号【" + bo.getStockCode() + "】已存在，不允许重复添加");
        }
        InventoryLocation add = MapstructUtils.convert(bo, InventoryLocation.class);
        normalize(add);
        inventoryLocationMapper.insert(add);
    }

    /**
     * 修改库位管理
     */
    public void updateByBo(InventoryLocationBo bo) {
        InventoryLocation existing = inventoryLocationMapper.selectById(bo.getId());
        if (existing == null) {
            throw new ServiceException("库位不存在");
        }
        // 货位在非空闲状态时不允许编辑
        if (existing.getStatus() == null || existing.getStatus() != 1) {
            throw new ServiceException("货位在非空闲状态时不可编辑");
        }
        InventoryLocation update = MapstructUtils.convert(bo, InventoryLocation.class);
        normalize(update);
        // 空闲货位可编辑，编辑后可用体积恢复为最大体积
        update.setAvailableVolume(update.getVolume());
        inventoryLocationMapper.updateById(update);
    }

    /**
     * 批量删除库位管理
     */
    public void deleteByIds(Collection<Long> ids) {
        inventoryLocationMapper.deleteBatchIds(ids);
    }
}
