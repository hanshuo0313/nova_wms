package com.ruoyi.wms.controller;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.wms.mapper.DashboardMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 首页看板
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/wms/dashboard")
public class DashboardController {

    private final DashboardMapper dashboardMapper;

    /**
     * 近 N 天领料出库物料 Top10（数量/频次）
     */
    @GetMapping("/outboundTop")
    public R<Map<String, Object>> outboundTop(@RequestParam(defaultValue = "30") int days,
                                              @RequestParam(defaultValue = "10") int limit) {
        Map<String, Object> data = new HashMap<>();
        data.put("byQuantity", dashboardMapper.topByQuantity(days, limit));
        data.put("byFrequency", dashboardMapper.topByFrequency(days, limit));
        R<Map<String, Object>> result = R.ok();
        result.setData(data);
        return result;
    }
}
