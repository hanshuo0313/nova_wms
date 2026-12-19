package com.ruoyi.wms.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.mybatis.core.page.PageQuery;
import com.ruoyi.common.mybatis.core.page.TableDataInfo;
import com.ruoyi.wms.domain.bo.ItemBo;
import com.ruoyi.wms.domain.bo.ItemSkuBo;
import com.ruoyi.wms.domain.entity.BasicSku;
import com.ruoyi.wms.domain.entity.ItemWarehouse;
import com.ruoyi.wms.domain.entity.Item;
import com.ruoyi.wms.domain.entity.ItemBrand;
import com.ruoyi.wms.domain.entity.ItemCategory;
import com.ruoyi.wms.domain.entity.Merchant;
import com.ruoyi.wms.domain.vo.ItemBrandVo;
import com.ruoyi.wms.domain.vo.ItemCategoryVo;
import com.ruoyi.wms.domain.vo.ItemSkuVo;
import com.ruoyi.wms.domain.vo.ItemVo;
import com.ruoyi.wms.domain.vo.MerchantVo;
import com.ruoyi.wms.mapper.BasicSkuMapper;
import com.ruoyi.wms.mapper.ItemBrandMapper;
import com.ruoyi.wms.mapper.ItemCategoryMapper;
import com.ruoyi.wms.mapper.ItemMapper;
import com.ruoyi.wms.utils.WarehouseScopeUtils;
import com.ruoyi.wms.mapper.MerchantMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
@Log4j2
public class ItemService {

    private final ItemMapper itemMapper;
    private final ItemSkuService itemSkuService;
    private final BasicSkuMapper basicSkuMapper;
    private final ItemCategoryMapper itemCategoryMapper;
    private final ItemBrandMapper itemBrandMapper;
    private final MerchantMapper merchantMapper;
    private final ItemWarehouseService itemWarehouseService;

    /**
     * 查询物料
     */

    public ItemVo queryById(Long id) {
        ItemVo vo = itemMapper.selectVoById(id);
        if (vo != null) {
            fillExtra(List.of(vo));
            // 编辑页安全库存水位取该商品已分配仓库关系的首个值
            if (vo.getSkuId() != null) {
                List<ItemWarehouse> relations = itemWarehouseService.listBySkuId(vo.getSkuId());
                vo.setSafetyStock(CollUtil.isEmpty(relations) ? null : relations.get(0).getSaftyStock());
            }
        }
        return vo;
    }

    /**
     * 查询物料
     *
     * @param itemIds ids
     */

    public List<ItemVo> queryById(List<Long> itemIds) {
        if (CollUtil.isEmpty(itemIds)) {
            return CollUtil.newArrayList();
        }
        LambdaQueryWrapper<Item> lambdaQueryWrapper = Wrappers.lambdaQuery();
        lambdaQueryWrapper.in(Item::getId, itemIds);
        List<ItemVo> list = itemMapper.selectVoList(lambdaQueryWrapper);
        fillExtra(list);
        return list;
    }

    /**
     * 查询物料列表
     */

    public TableDataInfo<ItemVo> queryPageList(ItemBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<Item> lqw = buildQueryWrapper(bo);
        Page<ItemVo> result = itemMapper.selectVoPage(pageQuery.build(), lqw);
        fillExtra(result.getRecords());
        return TableDataInfo.build(result);
    }

    /**
     * 查询物料列表
     */

    public List<ItemVo> queryList(ItemBo bo) {
        LambdaQueryWrapper<Item> lqw = buildQueryWrapper(bo);
        List<ItemVo> list = itemMapper.selectVoList(lqw);
        fillExtra(list);
        return list;
    }

    /**
     * 填充分类、品牌、供应商、主规格信息
     */
    private void fillExtra(List<ItemVo> itemVoList) {
        if (CollUtil.isEmpty(itemVoList)) {
            return;
        }
        // 分类
        Set<Long> categoryIds = itemVoList.stream()
            .map(ItemVo::getItemCategory)
            .filter(StrUtil::isNotBlank)
            .map(Long::valueOf)
            .collect(Collectors.toSet());
        Map<Long, ItemCategoryVo> categoryMap = CollUtil.isEmpty(categoryIds)
            ? Map.of()
            : itemCategoryMapper.selectVoList(Wrappers.<ItemCategory>lambdaQuery().in(ItemCategory::getId, categoryIds))
                .stream().collect(Collectors.toMap(ItemCategoryVo::getId, Function.identity(), (a, b) -> a));
        // 品牌
        Set<Long> brandIds = itemVoList.stream().map(ItemVo::getItemBrand).filter(java.util.Objects::nonNull).collect(Collectors.toSet());
        Map<Long, ItemBrandVo> brandMap = CollUtil.isEmpty(brandIds)
            ? Map.of()
            : itemBrandMapper.selectVoList(Wrappers.<ItemBrand>lambdaQuery().in(ItemBrand::getId, brandIds))
                .stream().collect(Collectors.toMap(ItemBrandVo::getId, Function.identity(), (a, b) -> a));
        // 供应商
        Set<Long> supplierIds = itemVoList.stream().map(ItemVo::getSupplierId).filter(java.util.Objects::nonNull).collect(Collectors.toSet());
        Map<Long, MerchantVo> supplierMap = CollUtil.isEmpty(supplierIds)
            ? Map.of()
            : merchantMapper.selectVoList(Wrappers.<Merchant>lambdaQuery().in(Merchant::getId, supplierIds))
                .stream().collect(Collectors.toMap(MerchantVo::getId, Function.identity(), (a, b) -> a));

        for (ItemVo vo : itemVoList) {
            if (StrUtil.isNotBlank(vo.getItemCategory())) {
                ItemCategoryVo categoryVo = categoryMap.get(Long.valueOf(vo.getItemCategory()));
                vo.setItemCategoryInfo(categoryVo);
                if (categoryVo != null) {
                    vo.setItemCategoryName(categoryVo.getCategoryName());
                }
            }
            if (vo.getItemBrand() != null && brandMap.containsKey(vo.getItemBrand())) {
                vo.setItemBrandName(brandMap.get(vo.getItemBrand()).getBrandName());
            }
            if (vo.getSupplierId() != null && supplierMap.containsKey(vo.getSupplierId())) {
                vo.setSupplierName(supplierMap.get(vo.getSupplierId()).getMerchantName());
            }
            List<ItemSkuVo> skuList = itemSkuService.queryByItemId(vo.getId());
            if (CollUtil.isNotEmpty(skuList)) {
                ItemSkuVo sku = skuList.get(0);
                vo.setSkuId(sku.getId());
                vo.setSkuName(sku.getSkuName());
                vo.setSkuSpec(sku.getSpec());
                vo.setLength(sku.getLength());
                vo.setWidth(sku.getWidth());
                vo.setHeight(sku.getHeight());
                vo.setVolume(sku.getVolume());
                vo.setGrossWeight(sku.getGrossWeight());
                vo.setNetWeight(sku.getNetWeight());
                vo.setCostPrice(sku.getCostPrice());
                List<ItemWarehouse> relations = itemWarehouseService.listBySkuId(sku.getId());
                BigDecimal totalSafety = BigDecimal.ZERO;
                boolean hasRelation = false;
                for (ItemWarehouse relation : relations) {
                    if (relation.getSaftyStock() != null) {
                        totalSafety = totalSafety.add(relation.getSaftyStock());
                        hasRelation = true;
                    }
                }
                vo.setSafetyStock(hasRelation ? totalSafety : null);
            }
        }
    }

    private LambdaQueryWrapper<Item> buildQueryWrapper(ItemBo bo) {
        LambdaQueryWrapper<Item> lqw = Wrappers.lambdaQuery();
        lqw.eq(StrUtil.isNotBlank(bo.getItemCode()), Item::getItemCode, bo.getItemCode());
        // 主键集合
        lqw.in(!CollUtil.isEmpty(bo.getIds()), Item::getId, bo.getIds());
        lqw.like(StrUtil.isNotBlank(bo.getItemName()), Item::getItemName, bo.getItemName());
        if (!StrUtil.isBlank(bo.getItemCategory())) {
            Long parentId = Long.valueOf(bo.getItemCategory());
            List<Long> subIdList = this.buildSubItemCategoryIdList(parentId);
            subIdList.add(parentId);
            lqw.in(Item::getItemCategory, subIdList);
        }
        lqw.eq(StrUtil.isNotBlank(bo.getUnit()), Item::getUnit, bo.getUnit());
        lqw.eq(bo.getSupplierId() != null, Item::getSupplierId, bo.getSupplierId());
        lqw.eq(StrUtil.isNotBlank(bo.getItemLevel()), Item::getItemLevel, bo.getItemLevel());
        lqw.like(StrUtil.isNotBlank(bo.getItemModel()), Item::getItemModel, bo.getItemModel());
        lqw.eq(bo.getItemBrand() != null, Item::getItemBrand, bo.getItemBrand());
        lqw.orderByDesc(Item::getId);
        return lqw;
    }

    private List<Long> buildSubItemCategoryIdList(Long parentId) {
        LambdaQueryWrapper<ItemCategory> itemTypeWrapper = new LambdaQueryWrapper<>();
        itemTypeWrapper.eq(ItemCategory::getParentId, parentId);
        return itemCategoryMapper.selectList(itemTypeWrapper).stream().map(ItemCategory::getId).collect(Collectors.toList());
    }

    /**
     * 新增物料
     * <p>
     * 一个 ItemBo 的 sku 列表写入 wms_basic_sku 多行，item_id 保持一致；
     * 新商品的 item_id 取第一行自增主键（不依赖 MAX+1，避免并发重号）。
     *
     * @param bo
     */
    @Transactional
    public void insertByForm(ItemBo bo) {
        validateBoBeforeSave(bo);
        List<ItemSkuBo> skuList = bo.getSku();
        normalizeSku(skuList, bo);
        // 先插入第一行（没有规格时也插入一行占位），再用其主键作为新商品 item_id
        ItemSkuBo firstSku = CollUtil.isEmpty(skuList) ? null : skuList.get(0);
        BasicSku first = buildBasicSku(bo, firstSku, 0L);
        basicSkuMapper.insert(first);
        Long itemId = first.getId();
        BasicSku itemIdPatch = new BasicSku();
        itemIdPatch.setId(itemId);
        itemIdPatch.setItemId(itemId);
        basicSkuMapper.updateById(itemIdPatch);
        if (CollUtil.size(skuList) <= 1) {
            return;
        }
        for (int i = 1; i < skuList.size(); i++) {
            basicSkuMapper.insert(buildBasicSku(bo, skuList.get(i), itemId));
        }
    }

    /**
     * 修改物料
     * <p>
     * 商品级字段同步到该 item_id 的所有行；已有规格按 id 更新，新规格插入新行。
     *
     * @param bo
     */
    @Transactional
    public void updateByForm(ItemBo bo) {
        validateBoBeforeSave(bo);
        if (itemMapper.selectVoById(bo.getId()) == null) {
            throw new ServiceException("商品不存在");
        }
        List<BasicSku> rows = basicSkuMapper.selectList(
            Wrappers.<BasicSku>lambdaQuery().eq(BasicSku::getItemId, bo.getId()));
        // 商品级字段同步到该商品的所有 SKU 行
        for (BasicSku row : rows) {
            BasicSku patch = buildBasicSku(bo, null, bo.getId());
            patch.setId(row.getId());
            basicSkuMapper.updateById(patch);
        }
        List<ItemSkuBo> skuList = bo.getSku();
        normalizeSku(skuList, bo);
        if (CollUtil.isNotEmpty(skuList)) {
            Set<Long> rowIds = rows.stream().map(BasicSku::getId).collect(Collectors.toSet());
            for (ItemSkuBo skuBo : skuList) {
                if (skuBo.getId() != null) {
                    Assert.isTrue(rowIds.contains(skuBo.getId()), "规格不属于当前商品，无法保存");
                    BasicSku patch = new BasicSku();
                    patch.setId(skuBo.getId());
                    copySkuFields(patch, skuBo);
                    basicSkuMapper.updateById(patch);
                } else {
                    basicSkuMapper.insert(buildBasicSku(bo, skuBo, bo.getId()));
                }
            }
        } else if (rows.isEmpty()) {
            basicSkuMapper.insert(buildBasicSku(bo, null, bo.getId()));
        }
        // 商品修改仅维护商品主数据；仓库维度扩展数据（安全库存水位）由「维护」功能单独维护
    }

    /**
     * 组装 wms_basic_sku 行：商品级字段来自 ItemBo，SKU 字段来自 ItemSkuBo（可为空）
     */
    private BasicSku buildBasicSku(ItemBo bo, ItemSkuBo sku, Long itemId) {
        BasicSku row = new BasicSku();
        row.setItemId(itemId);
        row.setItemCode(bo.getItemCode());
        row.setItemName(bo.getItemName());
        row.setItemModel(bo.getItemModel());
        row.setItemCategory(bo.getItemCategory());
        row.setItemBrand(bo.getItemBrand());
        row.setItemLevel(bo.getItemLevel());
        row.setSupplierId(bo.getSupplierId());
        row.setUnit(bo.getUnit());
        row.setItemImage(bo.getItemImage());
        row.setSellingPrice(bo.getSellingPrice());
        row.setDeliveryDays(bo.getDeliveryDays());
        row.setRemark(bo.getRemark());
        if (sku != null) {
            copySkuFields(row, sku);
        }
        return row;
    }

    private void copySkuFields(BasicSku row, ItemSkuBo sku) {
        row.setSkuCode(sku.getSkuCode());
        row.setBarcode(sku.getBarcode());
        row.setSpec(sku.getSpec());
        row.setLength(sku.getLength());
        row.setWidth(sku.getWidth());
        row.setHeight(sku.getHeight());
        row.setVolume(sku.getVolume());
        row.setNetWeight(sku.getNetWeight());
    }

    /**
     * 规格名称/编码不再由页面填写：为空时补默认值；规格与体积由 ItemSkuService 统一计算
     */
    private void normalizeSku(List<ItemSkuBo> skuList, ItemBo item) {
        if (CollUtil.isEmpty(skuList)) {
            return;
        }
        for (ItemSkuBo sku : skuList) {
            if (StrUtil.isBlank(sku.getSkuName())) {
                sku.setSkuName(item.getItemName());
            }
            if (StrUtil.isBlank(sku.getSkuCode())) {
                sku.setSkuCode(item.getItemCode());
            }
            itemSkuService.normalizeSpec(sku);
        }
    }

    /**
     * 保存前的数据校验
     * <p>
     * 商品名称允许重复（不同编号、不同仓库的商品可以同名），因此不校验名称唯一性；
     * 商品编号（item_code）具有唯一性，需要校验；
     * 规格编号（sku_code/条码）允许重复，因此不做唯一性校验
     */
    private void validateBoBeforeSave(ItemBo itemBo) {
        // 统一去除编号首尾空格，避免因空格差异绕过唯一性校验
        itemBo.setItemCode(StrUtil.trim(itemBo.getItemCode()));
        validateItemCode(itemBo);
        validateItemSkuName(itemBo.getSku());
        // 商品主数据必填字段：供应商、等级、型号、长宽高、重量
        Assert.notNull(itemBo.getSupplierId(), "供应商不能为空");
        Assert.isTrue(StrUtil.isNotBlank(itemBo.getItemLevel()), "等级不能为空");
        Assert.isTrue(StrUtil.isNotBlank(itemBo.getItemModel()), "型号不能为空");
        List<ItemSkuBo> skuList = itemBo.getSku();
        Assert.isTrue(CollUtil.isNotEmpty(skuList), "规格不能为空");
        ItemSkuBo firstSku = skuList.get(0);
        Assert.notNull(firstSku.getLength(), "长度不能为空");
        Assert.notNull(firstSku.getWidth(), "宽度不能为空");
        Assert.notNull(firstSku.getHeight(), "高度不能为空");
        Assert.notNull(firstSku.getNetWeight(), "重量不能为空");
        Assert.isTrue(firstSku.getLength().signum() > 0, "长度必须大于0");
        Assert.isTrue(firstSku.getWidth().signum() > 0, "宽度必须大于0");
        Assert.isTrue(firstSku.getHeight().signum() > 0, "高度必须大于0");
        Assert.isTrue(firstSku.getNetWeight().signum() > 0, "重量必须大于0");
    }

    /**
     * 校验商品编号是否唯一（编辑时排除自身）
     */
    private void validateItemCode(ItemBo itemBo) {
        String itemCode = itemBo.getItemCode();
        if (StrUtil.isBlank(itemCode)) {
            return;
        }
        LambdaQueryWrapper<Item> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.eq(Item::getItemCode, itemCode);
        queryWrapper.ne(itemBo.getId() != null, Item::getId, itemBo.getId());
        Assert.isTrue(itemMapper.selectCount(queryWrapper) == 0, "商品编号【{}】已存在，请更换商品编号", itemCode);
    }

    /**
     * 校验仓库是否在数据权限范围内
     */
    private void validateWarehouseScope(ItemBo itemBo) {
        if (itemBo.getWarehouseId() != null) {
            Assert.isTrue(WarehouseScopeUtils.contains(itemBo.getWarehouseId()), "无权操作该仓库的商品");
        }
    }

    /**
     * 校验同一商品下的规格名称是否重复
     * <p>
     * 规格名称为空时不参与重复校验（导入或手工录入时允许存在多个未填写规格名称的规格）
     */
    private void validateItemSkuName(List<ItemSkuBo> skuVoList) {
        if (CollUtil.isEmpty(skuVoList)) {
            return;
        }
        List<String> skuNames = skuVoList.stream()
            .map(ItemSkuBo::getSkuName)
            .filter(StrUtil::isNotBlank)
            .map(String::trim)
            .collect(Collectors.toList());
        Assert.isTrue(skuNames.stream().distinct().count() == skuNames.size(), "商品规格重复");
    }



    /**
     * 批量删除物料：先校验规格是否被库存等业务引用，再删除 wms_basic_sku 中该商品的全部行
     */
    @Transactional
    public void deleteById(Long id) {
        List<Long> skuIds = itemSkuService.queryByItemId(id).stream().map(ItemSkuVo::getId).toList();
        if (CollUtil.isNotEmpty(skuIds)) {
            itemWarehouseService.deleteBySkuIds(skuIds);
            itemSkuService.deleteByIds(skuIds);
        }
        basicSkuMapper.delete(Wrappers.<BasicSku>lambdaQuery().eq(BasicSku::getItemId, id));
    }

}
