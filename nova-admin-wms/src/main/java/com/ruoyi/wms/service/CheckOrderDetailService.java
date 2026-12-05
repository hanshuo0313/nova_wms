package com.ruoyi.wms.service;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.MapstructUtils;
import com.ruoyi.common.mybatis.core.page.PageQuery;
import com.ruoyi.common.mybatis.core.page.TableDataInfo;
import com.ruoyi.wms.domain.bo.CheckOrderDetailBo;
import com.ruoyi.wms.domain.entity.CheckOrderDetail;
import com.ruoyi.wms.domain.entity.CheckOrder;
import com.ruoyi.wms.domain.vo.CheckOrderDetailVo;
import com.ruoyi.wms.mapper.CheckOrderDetailMapper;
import com.ruoyi.wms.mapper.CheckOrderMapper;
import com.ruoyi.wms.mapper.WarehouseMapper;
import com.ruoyi.wms.utils.WarehouseScopeUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 库存盘点单据详情Service业务层处理
 *
 * @author zcc
 * @date 2024-08-13
 */
@RequiredArgsConstructor
@Service
public class CheckOrderDetailService extends ServiceImpl<CheckOrderDetailMapper, CheckOrderDetail> {

    private final CheckOrderDetailMapper checkOrderDetailMapper;
    private final ItemSkuService itemSkuService;
    private final CheckOrderMapper checkOrderMapper;
    private final WarehouseMapper warehouseMapper;

    private void fillExtra(List<CheckOrderDetailVo> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        itemSkuService.setItemSkuMap(list);
        java.util.Set<Long> orderIds = list.stream().map(CheckOrderDetailVo::getOrderId)
            .filter(java.util.Objects::nonNull).collect(java.util.stream.Collectors.toSet());
        java.util.Map<Long, CheckOrder> orderMap = orderIds.isEmpty()
            ? java.util.Collections.emptyMap()
            : checkOrderMapper.selectBatchIds(orderIds).stream()
                .collect(java.util.stream.Collectors.toMap(CheckOrder::getId, o -> o, (a, b) -> a));
        list.forEach(d -> {
            CheckOrder order = orderMap.get(d.getOrderId());
            if (order != null) {
                d.setOrderNo(order.getOrderNo());
                d.setOrderStatus(order.getOrderStatus());
                d.setOrderType(order.getCheckType());
            }
        });
        // 填充仓库名称（导出展示用）
        java.util.Set<Long> warehouseIds = list.stream()
            .map(d -> {
                if (d.getWarehouseId() != null) {
                    return d.getWarehouseId();
                }
                CheckOrder order = orderMap.get(d.getOrderId());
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
                CheckOrder order = orderMap.get(d.getOrderId());
                warehouseId = order == null ? null : order.getWarehouseId();
            }
            d.setWarehouseName(warehouseMap.get(warehouseId));
        });
    }

    /**
     * 查询库存盘点单据详情
     */
    public CheckOrderDetailVo queryById(Long id){
        return checkOrderDetailMapper.selectVoById(id);
    }

    /**
     * 查询库存盘点单据详情列表
     */
    public TableDataInfo<CheckOrderDetailVo> queryPageList(CheckOrderDetailBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<CheckOrderDetail> lqw = buildQueryWrapper(bo);
        Page<CheckOrderDetailVo> result = checkOrderDetailMapper.selectVoPage(pageQuery.build(), lqw);
        if (CollUtil.isEmpty(result.getRecords())) {
            return TableDataInfo.build(result);
        }
        fillExtra(result.getRecords());
        return TableDataInfo.build(result);
    }

    /**
     * 查询库存盘点单据详情列表
     */
    public List<CheckOrderDetailVo> queryList(CheckOrderDetailBo bo) {
        LambdaQueryWrapper<CheckOrderDetail> lqw = buildQueryWrapper(bo);
        List<CheckOrderDetailVo> list = checkOrderDetailMapper.selectVoList(lqw);
        fillExtra(list);
        return list;
    }

    private LambdaQueryWrapper<CheckOrderDetail> buildQueryWrapper(CheckOrderDetailBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<CheckOrderDetail> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getOrderId() != null, CheckOrderDetail::getOrderId, bo.getOrderId());
        lqw.eq(bo.getSkuId() != null, CheckOrderDetail::getSkuId, bo.getSkuId());
        lqw.eq(bo.getQuantity() != null, CheckOrderDetail::getQuantity, bo.getQuantity());
        lqw.eq(bo.getCheckQuantity() != null, CheckOrderDetail::getCheckQuantity, bo.getCheckQuantity());
        lqw.eq(bo.getWarehouseId() != null, CheckOrderDetail::getWarehouseId, bo.getWarehouseId());
        // 仓库数据权限过滤
        List<Long> warehouseScopeIds = WarehouseScopeUtils.getWarehouseIds();
        lqw.in(CollUtil.isNotEmpty(warehouseScopeIds), CheckOrderDetail::getWarehouseId, warehouseScopeIds);
        lqw.apply(bo.getHaveProfitAndLoss() != null && bo.getHaveProfitAndLoss(), "quantity != check_quantity");
        return lqw;
    }

    /**
     * 新增库存盘点单据详情
     */
    public void insertByBo(CheckOrderDetailBo bo) {
        CheckOrderDetail add = MapstructUtils.convert(bo, CheckOrderDetail.class);
        checkOrderDetailMapper.insert(add);
    }

    /**
     * 修改库存盘点单据详情
     */
    public void updateByBo(CheckOrderDetailBo bo) {
        CheckOrderDetail update = MapstructUtils.convert(bo, CheckOrderDetail.class);
        checkOrderDetailMapper.updateById(update);
    }

    /**
     * 批量删除库存盘点单据详情
     */
    public void deleteByIds(Collection<Long> ids) {
        checkOrderDetailMapper.deleteBatchIds(ids);
    }

    @Transactional
    public void saveDetails(List<CheckOrderDetail> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        saveOrUpdateBatch(list);
    }

    public List<CheckOrderDetailVo> queryByCheckOrderId(Long checkOrderId) {
        CheckOrderDetailBo bo = new CheckOrderDetailBo();
        bo.setOrderId(checkOrderId);
        List<CheckOrderDetailVo> details = queryList(bo);
        itemSkuService.setItemSkuMap(details);
        return details;
    }
}
