package com.ruoyi.wms.service;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.wms.domain.bo.ItemWarehouseBo;
import com.ruoyi.wms.domain.entity.BasicSku;
import com.ruoyi.wms.domain.entity.ItemWarehouse;
import com.ruoyi.wms.domain.entity.Warehouse;
import com.ruoyi.wms.mapper.BasicSkuMapper;
import com.ruoyi.wms.mapper.ItemWarehouseMapper;
import com.ruoyi.wms.mapper.WarehouseMapper;
import com.ruoyi.wms.utils.WarehouseScopeUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 物料仓库权限 / 安全库存服务
 */
@RequiredArgsConstructor
@Service
public class ItemWarehouseService {

    private final ItemWarehouseMapper itemWarehouseMapper;
    private final BasicSkuMapper basicSkuMapper;
    private final WarehouseMapper warehouseMapper;

    public List<ItemWarehouse> listBySkuId(Long skuId) {
        if (skuId == null) {
            return Collections.emptyList();
        }
        return filterByWarehouseScope(itemWarehouseMapper.selectList(Wrappers.<ItemWarehouse>lambdaQuery()
            .eq(ItemWarehouse::getSkuId, skuId)
            .orderByAsc(ItemWarehouse::getId)));
    }

    public List<ItemWarehouse> listBySkuIds(Collection<Long> skuIds) {
        if (skuIds == null || skuIds.isEmpty()) {
            return Collections.emptyList();
        }
        return filterByWarehouseScope(itemWarehouseMapper.selectList(Wrappers.<ItemWarehouse>lambdaQuery()
            .in(ItemWarehouse::getSkuId, skuIds)
            .orderByAsc(ItemWarehouse::getId)));
    }

    /**
     * 仓库数据权限过滤：非全部仓库权限用户只能看到授权仓库的物料关系
     */
    private List<ItemWarehouse> filterByWarehouseScope(List<ItemWarehouse> rows) {
        if (WarehouseScopeUtils.isAllScope() || rows == null || rows.isEmpty()) {
            return rows == null ? Collections.emptyList() : rows;
        }
        Set<Long> allowed = new HashSet<>(WarehouseScopeUtils.getWarehouseIds());
        return rows.stream()
            .filter(row -> allowed.contains(row.getWarehouseId()))
            .collect(Collectors.toList());
    }

    /**
     * 保存某 SKU 的仓库权限（全量替换该 SKU 的分配关系）
     */
    @Transactional
    public int saveByBo(ItemWarehouseBo bo) {
        BasicSku sku = basicSkuMapper.selectById(bo.getSkuId());
        if (sku == null) {
            throw new ServiceException("物料规格不存在");
        }
        // 先校验仓库数据权限，防止越权新增/修改其他仓库的物料关系
        if (bo.getRows() != null) {
            Set<Long> submittedIds = new HashSet<>();
            for (ItemWarehouseBo.Row row : bo.getRows()) {
                if (row.getWarehouseId() == null) {
                    continue;
                }
                if (!WarehouseScopeUtils.contains(row.getWarehouseId())) {
                    throw new ServiceException("无权操作仓库：" + row.getWarehouseId());
                }
                if (!submittedIds.add(row.getWarehouseId())) {
                    throw new ServiceException("仓库分配存在重复仓库");
                }
            }
        }
        // 只删除当前用户有权限仓库范围内的关系；范围外关系保持原样
        if (WarehouseScopeUtils.isAllScope()) {
            itemWarehouseMapper.delete(Wrappers.<ItemWarehouse>lambdaQuery()
                .eq(ItemWarehouse::getSkuId, bo.getSkuId()));
        } else {
            itemWarehouseMapper.delete(Wrappers.<ItemWarehouse>lambdaQuery()
                .eq(ItemWarehouse::getSkuId, bo.getSkuId())
                .in(ItemWarehouse::getWarehouseId, WarehouseScopeUtils.getWarehouseIds()));
        }
        if (bo.getRows() == null || bo.getRows().isEmpty()) {
            return 0;
        }
        String user = currentUser();
        Date now = new Date();
        int count = 0;
        for (ItemWarehouseBo.Row row : bo.getRows()) {
            if (row.getWarehouseId() == null) {
                continue;
            }
            Warehouse warehouse = warehouseMapper.selectById(row.getWarehouseId());
            if (warehouse == null) {
                throw new ServiceException("仓库不存在：" + row.getWarehouseId());
            }
            ItemWarehouse entity = new ItemWarehouse();
            entity.setSkuId(sku.getId());
            entity.setItemCode(sku.getItemCode());
            entity.setWarehouseId(warehouse.getId());
            entity.setWarehouseCode(warehouse.getWarehouseCode());
            entity.setSaftyStock(row.getSaftyStock() == null ? BigDecimal.ZERO : row.getSaftyStock());
            entity.setRemark(row.getRemark());
            entity.setCreateUesr(user);
            entity.setCreateTime(now);
            entity.setUpdateUser(user);
            entity.setUpdateTime(now);
            itemWarehouseMapper.insert(entity);
            count++;
        }
        return count;
    }

    /**
     * 修改商品时，安全库存水位同步到该商品已分配的仓库关系
     */
    public void updateSafetyStockBySkuIds(Collection<Long> skuIds, BigDecimal safetyStock) {
        if (safetyStock == null || skuIds == null || skuIds.isEmpty()) {
            return;
        }
        String user = currentUser();
        Date now = new Date();
        List<ItemWarehouse> rows = listBySkuIds(skuIds);
        for (ItemWarehouse row : rows) {
            ItemWarehouse patch = new ItemWarehouse();
            patch.setId(row.getId());
            patch.setSaftyStock(safetyStock);
            patch.setUpdateUser(user);
            patch.setUpdateTime(now);
            itemWarehouseMapper.updateById(patch);
        }
    }

    public void deleteBySkuIds(Collection<Long> skuIds) {
        if (skuIds == null || skuIds.isEmpty()) {
            return;
        }
        itemWarehouseMapper.delete(Wrappers.<ItemWarehouse>lambdaQuery()
            .in(ItemWarehouse::getSkuId, skuIds));
    }

    private String currentUser() {
        try {
            Object loginId = StpUtil.getLoginIdDefaultNull();
            return loginId == null ? "system" : String.valueOf(loginId);
        } catch (Exception e) {
            return "system";
        }
    }
}
