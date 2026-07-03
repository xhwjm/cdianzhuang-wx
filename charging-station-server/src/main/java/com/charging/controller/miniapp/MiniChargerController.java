package com.charging.controller.miniapp;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.charging.common.result.R;
import com.charging.entity.Charger;
import com.charging.entity.ChargerGun;
import com.charging.entity.Station;
import com.charging.service.ChargerGunService;
import com.charging.service.ChargerService;
import com.charging.service.StationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "小程序端 - 充电桩接口")
@RestController
@RequestMapping("/miniapp/charger")
@RequiredArgsConstructor
public class MiniChargerController {

    private final ChargerService chargerService;
    private final ChargerGunService chargerGunService;
    private final StationService stationService;

    @Operation(summary = "充电桩详情")
    @GetMapping("/{id}")
    public R<Map<String, Object>> detail(@PathVariable Long id) {
        Charger charger = chargerService.getById(id);
        if (charger == null || charger.getDeleted() == 1) {
            return R.error("充电桩不存在");
        }

        Station station = stationService.getById(charger.getStationId());

        List<ChargerGun> guns = chargerGunService.list(
            new LambdaQueryWrapper<ChargerGun>()
                .eq(ChargerGun::getChargerId, id)
                .eq(ChargerGun::getDeleted, 0)
                .orderByAsc(ChargerGun::getId)
        );

        Map<String, Object> result = new HashMap<>();
        result.put("id", charger.getId());
        result.put("stationId", charger.getStationId());
        result.put("code", charger.getCode());
        result.put("name", charger.getName());
        result.put("type", charger.getType());
        result.put("power", charger.getPower());
        result.put("price", charger.getPrice());
        result.put("status", charger.getStatus());
        result.put("stationName", station != null ? station.getName() : "");
        result.put("guns", guns);
        return R.ok(result);
    }
}
