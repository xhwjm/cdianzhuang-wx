package com.charging.controller.miniapp;

import com.charging.common.result.R;
import com.charging.entity.Charger;
import com.charging.entity.Station;
import com.charging.service.ChargerService;
import com.charging.service.StationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "小程序端 - 充电站接口")
@RestController
@RequestMapping("/miniapp/station")
@RequiredArgsConstructor
public class MiniStationController {

    private final StationService stationService;
    private final ChargerService chargerService;

    @Operation(summary = "附近站点")
    @GetMapping("/nearby")
    public R<List<Map<String, Object>>> nearby(
            @RequestParam Double longitude,
            @RequestParam Double latitude,
            @RequestParam(defaultValue = "10") Double radius) {
        List<Station> list = stationService.lambdaQuery()
                .eq(Station::getStatus, 1)
                .list();

        List<Map<String, Object>> result = list.stream()
                .map(station -> {
                    double distance = calculateDistance(
                            latitude, longitude,
                            station.getLatitude().doubleValue(), station.getLongitude().doubleValue()
                    );
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", station.getId());
                    map.put("name", station.getName());
                    map.put("address", station.getAddress());
                    map.put("longitude", station.getLongitude());
                    map.put("latitude", station.getLatitude());
                    map.put("image", station.getImage());
                    map.put("chargerCount", station.getChargerCount());
                    map.put("status", station.getStatus());
                    map.put("distance", Math.round(distance * 100.0) / 100.0);
                    return map;
                })
                .filter(item -> (Double) item.get("distance") <= radius)
                .sorted(Comparator.comparingDouble(item -> (Double) item.get("distance")))
                .toList();

        return R.ok(result);
    }

    @Operation(summary = "站点详情")
    @GetMapping("/{id}")
    public R<Map<String, Object>> detail(@PathVariable Long id) {
        Station station = stationService.getById(id);
        if (station == null) {
            return R.error("站点不存在");
        }

        List<Charger> chargers = chargerService.lambdaQuery()
                .eq(Charger::getStationId, id)
                .eq(Charger::getDeleted, 0)
                .list();

        Map<String, Object> result = new HashMap<>();
        result.put("station", station);
        result.put("pileList", chargers);
        return R.ok(result);
    }

    /**
     * 使用 Haversine 公式计算两点间距离（单位：公里）
     */
    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371.0; // 地球半径（公里）
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}
