package com.ruoyi.wms.service;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.MapstructUtils;
import com.ruoyi.common.mybatis.core.page.PageQuery;
import com.ruoyi.common.mybatis.core.page.TableDataInfo;
import com.ruoyi.wms.domain.bo.ShipmentOrderDetailBo;
import com.ruoyi.wms.domain.entity.ShipmentOrderDetail;
import com.ruoyi.wms.domain.entity.ShipmentOrder;
import com.ruoyi.wms.domain.vo.ShipmentOrderDetailVo;
import com.ruoyi.wms.mapper.ShipmentOrderDetailMapper;
import com.ruoyi.wms.mapper.ShipmentOrderMapper;
import com.ruoyi.wms.mapper.WarehouseMapper;
import com.ruoyi.wms.utils.WarehouseScopeUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 出库单详情Service业务层处理
 *
 * @author zcc
 * @date 2024-08-01
 */
@RequiredArgsConstructor
@Service
public class ShipmentOrderDetailService extends ServiceImpl<ShipmentOrderDetailMapper, ShipmentOrderDetail> {

    private final ShipmentOrderDetailMapper shipmentOrderDetailMapper;
    private final ItemSkuService itemSkuService;
    private final ShipmentOrderMapper shipmentOrderMapper;
    private final WarehouseMapper warehouseMapper;

    private void fillExtra(List<ShipmentOrderDetailVo> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        itemSkuService.setItemSkuMap(list);
        java.util.Set<Long> orderIds = list.stream().map(ShipmentOrderDetailVo::getOrderId)
            .filter(java.util.Objects::nonNull).collect(java.util.stream.Collectors.toSet());
        java.util.Map<Long, ShipmentOrder> orderMap = orderIds.isEmpty()
            ? java.util.Collections.emptyMap()
            : shipmentOrderMapper.selectBatchIds(orderIds).stream()
                .collect(java.util.stream.Collectors.toMap(ShipmentOrder::getId, o -> o, (a, b) -> a));
        list.forEach(d -> {
            ShipmentOrder order = orderMap.get(d.getOrderId());
            if (order != null) {
                d.setOrderNo(order.getOrderNo());
                d.setOrderStatus(order.getOrderStatus());
                d.setOrderType(order.getShipmentType());
            }
        });
        // 填充仓库名称（导出展示用）
        java.util.Set<Long> warehouseIds = list.stream()
            .map(d -> {
                if (d.getWarehouseId() != null) {
                    return d.getWarehouseId();
                }
                ShipmentOrder order = orderMap.get(d.getOrderId());
                return order == null ? null : order.getWarehouseId();
            })
            .filter(java.util.Objects::nonNull)
            .collect(java.util.stream.Collectors.toSet());
        if (warehouseIds.isEmpty()) {
            return;
        }
        java.util.Map<Long, String> warehouseMap = warehouseMapper.selectBatchIds(warehouseIds).stream()
            .collect(java.util.stream.Collectors.toMap(com.ruoyi.wms.domain.entity.Warehouse::getId,
                com.ruoyi.wms.domain.entity.Warehouse::getWarehouseName));
        list.forEach(d -> {
            Long warehouseId = d.getWarehouseId();
            if (warehouseId == null) {
                ShipmentOrder order = orderMap.get(d.getOrderId());
                warehouseId = order == null ? null : order.getWarehouseId();
            }
            d.setWarehouseName(warehouseMap.get(warehouseId));
        });
    }

    /**
     * 查询出库单详情
     */
    public ShipmentOrderDetailVo queryById(Long id){
        return shipmentOrderDetailMapper.selectVoById(id);
    }

    /**
     * 查询出库单详情列表
     */
    public TableDataInfo<ShipmentOrderDetailVo> queryPageList(ShipmentOrderDetailBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<ShipmentOrderDetail> lqw = buildQueryWrapper(bo);
        Page<ShipmentOrderDetailVo> result = shipmentOrderDetailMapper.selectVoPage(pageQuery.build(), lqw);
        fillExtra(result.getRecords());
        return TableDataInfo.build(result);
    }

    /**
     * 查询出库单详情列表
     */
    public List<ShipmentOrderDetailVo> queryList(ShipmentOrderDetailBo bo) {
        LambdaQueryWrapper<ShipmentOrderDetail> lqw = buildQueryWrapper(bo);
        List<ShipmentOrderDetailVo> list = shipmentOrderDetailMapper.selectVoList(lqw);
        fillExtra(list);
        return list;
    }

    private LambdaQueryWrapper<ShipmentOrderDetail> buildQueryWrapper(ShipmentOrderDetailBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<ShipmentOrderDetail> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getOrderId() != null, ShipmentOrderDetail::getOrderId, bo.getOrderId());
        lqw.eq(bo.getSkuId() != null, ShipmentOrderDetail::getSkuId, bo.getSkuId());
        lqw.eq(bo.getQuantity() != null, ShipmentOrderDetail::getQuantity, bo.getQuantity());
        lqw.eq(bo.getAmount() != null, ShipmentOrderDetail::getAmount, bo.getAmount());
        lqw.eq(bo.getWarehouseId() != null, ShipmentOrderDetail::getWarehouseId, bo.getWarehouseId());
        // 仓库数据权限过滤
        List<Long> warehouseScopeIds = WarehouseScopeUtils.getWarehouseIds();
        lqw.in(CollUtil.isNotEmpty(warehouseScopeIds), ShipmentOrderDetail::getWarehouseId, warehouseScopeIds);
        return lqw;
    }

    /**
     * 新增出库单详情
     */
    public void insertByBo(ShipmentOrderDetailBo bo) {
        ShipmentOrderDetail add = MapstructUtils.convert(bo, ShipmentOrderDetail.class);
        shipmentOrderDetailMapper.insert(add);
    }

    /**
     * 修改出库单详情
     */
    public void updateByBo(ShipmentOrderDetailBo bo) {
        ShipmentOrderDetail update = MapstructUtils.convert(bo, ShipmentOrderDetail.class);
        shipmentOrderDetailMapper.updateById(update);
    }

    /**
     * 批量删除出库单详情
     */
    public void deleteByIds(Collection<Long> ids) {
        shipmentOrderDetailMapper.deleteBatchIds(ids);
    }

    @Transactional
    public void saveDetails(List<ShipmentOrderDetail> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        saveOrUpdateBatch(list);
    }

    public List<ShipmentOrderDetailVo> queryByShipmentOrderId(Long shipmentOrderId) {
        ShipmentOrderDetailBo bo = new ShipmentOrderDetailBo();
        bo.setOrderId(shipmentOrderId);
        List<ShipmentOrderDetailVo> details = queryList(bo);
        itemSkuService.setItemSkuMap(details);
        return details;
    }
}
