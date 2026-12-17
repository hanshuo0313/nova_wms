package com.ruoyi.wms.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.exception.base.BaseException;
import com.ruoyi.common.core.utils.MapstructUtils;
import com.ruoyi.common.mybatis.core.page.PageQuery;
import com.ruoyi.common.mybatis.core.page.TableDataInfo;
import com.ruoyi.wms.domain.bo.ItemSkuBo;
import com.ruoyi.wms.domain.entity.BasicSku;
import com.ruoyi.wms.domain.entity.Item;
import com.ruoyi.wms.domain.entity.ItemSku;
import com.ruoyi.wms.domain.vo.BaseOrderDetailVo;
import com.ruoyi.wms.domain.vo.ItemSkuMapVo;
import com.ruoyi.wms.domain.vo.ItemSkuVo;
import com.ruoyi.wms.mapper.BasicSkuMapper;
import com.ruoyi.wms.mapper.ItemMapper;
import com.ruoyi.wms.mapper.ItemSkuMapper;
import com.ruoyi.wms.utils.WarehouseScopeUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@RequiredArgsConstructor(onConstructor_ = {@Lazy})
@Service
@Slf4j
public class ItemSkuService extends ServiceImpl<ItemSkuMapper, ItemSku> {


    private final ItemSkuMapper itemSkuMapper;
    private final BasicSkuMapper basicSkuMapper;
    private final ItemMapper itemMapper;
    private final InventoryService inventoryService;

    /**
     * 查询sku信息
     */

    public ItemSkuMapVo queryItemSkuMapVo(Long id) {
        return itemSkuMapper.queryItemSkuMapVo(id);
    }

    public ItemSkuVo queryById(Long id) {
        return itemSkuMapper.selectVoById(id);
    }


    /**
     * 查询sku信息列表，用于出入库的选择组件
     */

    public TableDataInfo<ItemSkuMapVo> queryPageList(ItemSkuBo bo, PageQuery pageQuery) {
        //开始查sku（同时应用当前用户的仓库数据权限）
        IPage<ItemSkuMapVo> result = itemSkuMapper.selectByBo(pageQuery.build(), bo, java.util.Collections.emptyList());
        return TableDataInfo.build(result);
    }

    /**
     * 查询sku信息列表
     */

    public List<ItemSkuVo> queryList(ItemSkuBo bo) {
        LambdaQueryWrapper<ItemSku> lqw = buildQueryWrapper(bo);
        return itemSkuMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<ItemSku> buildQueryWrapper(ItemSkuBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<ItemSku> lqw = Wrappers.lambdaQuery();
        lqw.like(StrUtil.isNotBlank(bo.getSkuName()), ItemSku::getSkuName, bo.getSkuName());
        lqw.eq(bo.getItemId() != null, ItemSku::getItemId, bo.getItemId());
        lqw.eq(StrUtil.isNotBlank(bo.getBarcode()), ItemSku::getBarcode, bo.getBarcode());
        lqw.orderByDesc(ItemSku::getItemId);
        return lqw;
    }

    /**
     * 新增sku信息（写入 wms_basic_sku，商品级字段从商品主数据复制）
     */
    public Boolean insertByBo(ItemSkuBo bo) {
        Item item = bo.getItemId() == null ? null : itemMapper.selectById(bo.getItemId());
        if (item == null) {
            throw new ServiceException("商品不存在");
        }
        normalizeSpec(bo);
        return basicSkuMapper.insert(buildBasicSku(item, bo)) > 0;
    }

    /**
     * 修改sku信息（按 id 更新 wms_basic_sku）
     */
    public Boolean updateByBo(ItemSkuBo bo) {
        if (bo.getId() == null || basicSkuMapper.selectById(bo.getId()) == null) {
            return false;
        }
        normalizeSpec(bo);
        BasicSku update = new BasicSku();
        update.setId(bo.getId());
        update.setSkuCode(bo.getSkuCode());
        update.setBarcode(bo.getBarcode());
        update.setSpec(bo.getSpec());
        update.setLength(bo.getLength());
        update.setWidth(bo.getWidth());
        update.setHeight(bo.getHeight());
        update.setVolume(bo.getVolume());
        update.setNetWeight(bo.getNetWeight());
        return basicSkuMapper.updateById(update) > 0;
    }

    public void deleteById(Long id) {
        validateIdBeforeDelete(id);
        basicSkuMapper.deleteById(id);
    }

    private void validateIdBeforeDelete(Long id) {
        // 只有一个不能删除
        ItemSku itemSku = itemSkuMapper.selectById(id);

        if(queryByItemId(itemSku.getItemId()).size() <= 1){
            throw new ServiceException("删除失败", HttpStatus.CONFLICT,"至少包含一个商品规格！");
        }
        // 校验库存是否已关联
        if (inventoryService.existsBySkuIds(List.of(id))) {
            throw new ServiceException("删除失败", HttpStatus.CONFLICT,"该规格已有业务关联，无法删除！");
        }
    }

    private void validateSkuIdsBeforeDelete(Collection<Long> skuIds) {
        if (inventoryService.existsBySkuIds(skuIds)) {
            throw new ServiceException("删除失败", HttpStatus.CONFLICT,"该商品已有业务关联，无法删除！");
        }
    }
    /**
     * 批量删除sku信息
     */

    public void deleteByIds(Collection<Long> ids) {
        // 校验库存是否已关联
        validateSkuIdsBeforeDelete(ids);
        // 删除
        basicSkuMapper.deleteBatchIds(ids);
    }

    /**
     * 批量保存商品sku：已有 id 的按 id 更新，没有 id 的插入 wms_basic_sku
     * @param sku    商品sku
     */
    @Transactional
    public void saveOrUpdateBatchByBo(List<ItemSkuBo> sku) {
        if (CollUtil.isEmpty(sku)) {
            return;
        }
        for (ItemSkuBo bo : sku) {
            if (bo.getId() != null) {
                updateByBo(bo);
                continue;
            }
            Item item = bo.getItemId() == null ? null : itemMapper.selectById(bo.getItemId());
            if (item == null) {
                throw new ServiceException("商品不存在");
            }
            normalizeSpec(bo);
            basicSkuMapper.insert(buildBasicSku(item, bo));
        }
    }

    /**
     * 由商品主数据 + SKU 数据组装 wms_basic_sku 行
     */
    private BasicSku buildBasicSku(Item item, ItemSkuBo bo) {
        BasicSku row = new BasicSku();
        row.setItemId(item.getId());
        row.setItemCode(item.getItemCode());
        row.setItemName(item.getItemName());
        row.setItemCategory(item.getItemCategory());
        row.setItemBrand(item.getItemBrand());
        row.setItemLevel(item.getItemLevel());
        row.setSupplierId(item.getSupplierId());
        row.setUnit(item.getUnit());
        row.setItemImage(item.getItemImage());
        row.setSellingPrice(item.getSellingPrice());
        row.setDeliveryDays(item.getDeliveryDays());
        row.setSafetyStock(item.getSafetyStock());
        row.setRemark(item.getRemark());
        row.setSkuCode(StrUtil.isBlank(bo.getSkuCode()) ? item.getItemCode() : bo.getSkuCode());
        row.setBarcode(bo.getBarcode());
        row.setSpec(bo.getSpec());
        row.setLength(bo.getLength());
        row.setWidth(bo.getWidth());
        row.setHeight(bo.getHeight());
        row.setVolume(bo.getVolume());
        row.setNetWeight(bo.getNetWeight());
        return row;
    }

    /**
     * 规格统一为 长*宽*高（m），体积=长*宽*高（m³）
     */
    public void normalizeSpec(ItemSkuBo bo) {
        String spec = bo.getSpec();
        if (spec != null && !spec.trim().isEmpty()) {
            String[] parts = spec.trim().split("\\*");
            if (parts.length >= 3) {
                try {
                    bo.setLength(new java.math.BigDecimal(parts[0].trim()));
                    bo.setWidth(new java.math.BigDecimal(parts[1].trim()));
                    bo.setHeight(new java.math.BigDecimal(parts[2].trim()));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        if ((bo.getSpec() == null || bo.getSpec().trim().isEmpty())
            && bo.getLength() != null && bo.getWidth() != null && bo.getHeight() != null) {
            bo.setSpec(bo.getLength().stripTrailingZeros().toPlainString() + "*"
                + bo.getWidth().stripTrailingZeros().toPlainString() + "*"
                + bo.getHeight().stripTrailingZeros().toPlainString());
        }
        if (bo.getLength() != null && bo.getWidth() != null && bo.getHeight() != null) {
            // 长宽高单位 cm，体积换算为 m³
            bo.setVolume(bo.getLength().multiply(bo.getWidth()).multiply(bo.getHeight())
                .divide(new java.math.BigDecimal("1000000"), 3, java.math.RoundingMode.HALF_UP));
        }
    }

    public void setItemId(List<ItemSkuBo> itemSkuList,Long itemId) {
        for (ItemSkuBo itemSkuBo : itemSkuList) {
            //if (StrUtil.isBlank(itemSkuBo.getBarcode())) {
                itemSkuBo.setItemId(itemId);
            //}
        }
    }

    /**
     * 查询sku列表
     *
     * @param id 商品id
     */

    public List<ItemSkuVo> queryByItemId(Long id) {
        LambdaQueryWrapper<ItemSku> lqw = Wrappers.lambdaQuery();
        lqw.eq(ItemSku::getItemId, id);
        lqw.orderByAsc(ItemSku::getId);
        return itemSkuMapper.selectVoList(lqw);
    }

    public Map<Long, ItemSkuMapVo> queryItemSkuMapVosByIds(Set<Long> skuIds){
        return itemSkuMapper.queryItemSkuMapVos(skuIds).stream()
            .collect(Collectors.toMap(ItemSkuMapVo::getSkuId, Function.identity()));
    }

    public void setItemSkuMap(List<? extends BaseOrderDetailVo> details){
        if (CollUtil.isNotEmpty(details)) {
            Set<Long> skuIds = details
                .stream()
                .map(BaseOrderDetailVo::getSkuId)
                .collect(Collectors.toSet());

            Map<Long, ItemSkuMapVo> itemSkuMap = this.queryItemSkuMapVosByIds(skuIds);

            details.forEach(detail -> {
                    ItemSkuMapVo vo = itemSkuMap.get(detail.getSkuId());
                    if (vo != null) {
                        detail.setItemSku(vo.getItemSku());
                        detail.setItem(vo.getItem());
                    }
            });
        }
    }
}
