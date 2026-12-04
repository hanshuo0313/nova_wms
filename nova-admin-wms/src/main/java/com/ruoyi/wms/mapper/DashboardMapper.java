package com.ruoyi.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 首页看板统计
 */
@Mapper
public interface DashboardMapper {

    @Select("SELECT i.item_code AS itemCode, i.item_name AS itemName, " +
        "SUM(d.quantity) AS quantity, COUNT(DISTINCT o.id) AS frequency " +
        "FROM wms_shipment_order_detail d " +
        "JOIN wms_shipment_order o ON o.id = d.order_id " +
        "JOIN wms_item_sku s ON s.id = d.sku_id " +
        "JOIN wms_item i ON i.id = s.item_id " +
        "WHERE o.shipment_type = 1 AND o.order_status = 1 " +
        "AND o.create_time >= DATE_SUB(NOW(), INTERVAL #{days} DAY) " +
        "GROUP BY i.id, i.item_code, i.item_name " +
        "ORDER BY SUM(d.quantity) DESC LIMIT #{limit}")
    List<Map<String, Object>> topByQuantity(@Param("days") int days, @Param("limit") int limit);

    @Select("SELECT i.item_code AS itemCode, i.item_name AS itemName, " +
        "SUM(d.quantity) AS quantity, COUNT(DISTINCT o.id) AS frequency " +
        "FROM wms_shipment_order_detail d " +
        "JOIN wms_shipment_order o ON o.id = d.order_id " +
        "JOIN wms_item_sku s ON s.id = d.sku_id " +
        "JOIN wms_item i ON i.id = s.item_id " +
        "WHERE o.shipment_type = 1 AND o.order_status = 1 " +
        "AND o.create_time >= DATE_SUB(NOW(), INTERVAL #{days} DAY) " +
        "GROUP BY i.id, i.item_code, i.item_name " +
        "ORDER BY COUNT(DISTINCT o.id) DESC LIMIT #{limit}")
    List<Map<String, Object>> topByFrequency(@Param("days") int days, @Param("limit") int limit);
}
