package com.ruoyi.wms.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaMode;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.wms.domain.bo.ItemWarehouseBo;
import com.ruoyi.wms.domain.entity.ItemWarehouse;
import com.ruoyi.wms.service.ItemWarehouseService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 物料仓库权限分配
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/wms/itemWarehouse")
public class ItemWarehouseController {

    private final ItemWarehouseService itemWarehouseService;

    @SaCheckPermission(value = {"wms:item:warehouse", "wms:item:maintain"}, mode = SaMode.OR)
    @GetMapping("/list")
    public R<List<ItemWarehouse>> list(@RequestParam Long skuId) {
        return R.ok(itemWarehouseService.listBySkuId(skuId));
    }

    @SaCheckPermission(value = {"wms:item:warehouse", "wms:item:maintain"}, mode = SaMode.OR)
    @Log(title = "物料仓库维护", businessType = BusinessType.UPDATE)
    @PostMapping("/save")
    public R<Integer> save(@RequestBody ItemWarehouseBo bo) {
        return R.ok(itemWarehouseService.saveByBo(bo));
    }
}
