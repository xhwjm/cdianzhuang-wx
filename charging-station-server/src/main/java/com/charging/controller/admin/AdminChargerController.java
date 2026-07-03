package com.charging.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.charging.common.result.R;
import com.charging.entity.Charger;
import com.charging.entity.ChargerGun;
import com.charging.entity.Station;
import com.charging.service.ChargerGunService;
import com.charging.service.ChargerService;
import com.charging.service.StationService;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/charger")
@RequiredArgsConstructor
public class AdminChargerController {

    private final ChargerService chargerService;
    private final ChargerGunService chargerGunService;
    private final StationService stationService;

    @GetMapping("/list")
    public R list(@RequestParam(defaultValue = "1") Integer page,
                  @RequestParam(defaultValue = "10") Integer size,
                  @RequestParam(required = false) String keyword,
                  @RequestParam(required = false) Integer stationId) {
        LambdaQueryWrapper<Charger> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Charger::getDeleted, 0);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Charger::getName, keyword).or().like(Charger::getCode, keyword));
        }
        if (stationId != null) {
            wrapper.eq(Charger::getStationId, stationId);
        }
        wrapper.orderByDesc(Charger::getCreateTime);
        Page<Charger> result = chargerService.page(new Page<>(page, size), wrapper);
        // 填充站点名称
        List<Charger> records = result.getRecords();
        for (Charger charger : records) {
            Station station = stationService.getById(charger.getStationId());
            if (station != null) {
                charger.setStationName(station.getName());
            }
        }
        return R.ok(result);
    }

    @GetMapping("/station/list")
    public R stationList() {
        List<Station> list = stationService.list(
            new LambdaQueryWrapper<Station>().eq(Station::getStatus, 1).eq(Station::getDeleted, 0)
        );
        return R.ok(list);
    }

    @PostMapping
    public R save(@RequestBody Map<String, Object> params) {
        Charger charger = new Charger();
        charger.setStationId(Long.valueOf(params.get("stationId").toString()));
        charger.setCode((String) params.get("code"));
        charger.setName((String) params.get("name"));
        charger.setType(Integer.valueOf(params.get("type").toString()));
        charger.setPower(new java.math.BigDecimal(params.get("power").toString()));
        charger.setPrice(new java.math.BigDecimal(params.get("price").toString()));
        charger.setStatus(Integer.valueOf(params.get("status").toString()));
        charger.setCreateTime(LocalDateTime.now());
        charger.setUpdateTime(LocalDateTime.now());
        charger.setDeleted(0);
        chargerService.save(charger);
        return R.ok();
    }

    @PutMapping
    public R update(@RequestBody Map<String, Object> params) {
        Charger charger = chargerService.getById(Long.valueOf(params.get("id").toString()));
        if (charger == null) return R.error("充电桩不存在");
        charger.setStationId(Long.valueOf(params.get("stationId").toString()));
        charger.setCode((String) params.get("code"));
        charger.setName((String) params.get("name"));
        charger.setType(Integer.valueOf(params.get("type").toString()));
        charger.setPower(new java.math.BigDecimal(params.get("power").toString()));
        charger.setPrice(new java.math.BigDecimal(params.get("price").toString()));
        charger.setStatus(Integer.valueOf(params.get("status").toString()));
        charger.setUpdateTime(LocalDateTime.now());
        chargerService.updateById(charger);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R delete(@PathVariable Long id) {
        Charger charger = chargerService.getById(id);
        if (charger == null) return R.error("充电桩不存在");
        charger.setDeleted(1);
        charger.setUpdateTime(LocalDateTime.now());
        chargerService.updateById(charger);
        return R.ok();
    }

    @GetMapping("/gun/list")
    public R gunList(@RequestParam Long chargerId) {
        List<ChargerGun> list = chargerGunService.list(
            new LambdaQueryWrapper<ChargerGun>()
                .eq(ChargerGun::getChargerId, chargerId)
                .eq(ChargerGun::getDeleted, 0)
                .orderByAsc(ChargerGun::getId)
        );
        return R.ok(list);
    }

    @PostMapping("/gun")
    public R saveGun(@RequestBody Map<String, Object> params) {
        ChargerGun gun = new ChargerGun();
        gun.setChargerId(Long.valueOf(params.get("chargerId").toString()));
        gun.setCode((String) params.get("code"));
        gun.setStatus(Integer.valueOf(params.get("status").toString()));
        gun.setCreateTime(LocalDateTime.now());
        gun.setUpdateTime(LocalDateTime.now());
        gun.setDeleted(0);
        chargerGunService.save(gun);
        return R.ok();
    }

    @PutMapping("/gun")
    public R updateGun(@RequestBody Map<String, Object> params) {
        ChargerGun gun = chargerGunService.getById(Long.valueOf(params.get("id").toString()));
        if (gun == null) return R.error("充电枪不存在");
        gun.setCode((String) params.get("code"));
        gun.setStatus(Integer.valueOf(params.get("status").toString()));
        gun.setUpdateTime(LocalDateTime.now());
        chargerGunService.updateById(gun);
        return R.ok();
    }

    @DeleteMapping("/gun/{id}")
    public R deleteGun(@PathVariable Long id) {
        ChargerGun gun = chargerGunService.getById(id);
        if (gun == null) return R.error("充电枪不存在");
        gun.setDeleted(1);
        gun.setUpdateTime(LocalDateTime.now());
        chargerGunService.updateById(gun);
        return R.ok();
    }

    @GetMapping("/qrcode/{id}")
    public void qrcode(@PathVariable Long id, HttpServletResponse response) throws Exception {
        String content = "charger:" + id;
        QRCodeWriter writer = new QRCodeWriter();
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.MARGIN, 2);
        BitMatrix matrix = writer.encode(content, BarcodeFormat.QR_CODE, 300, 300, hints);
        response.setContentType("image/png");
        MatrixToImageWriter.writeToStream(matrix, "PNG", response.getOutputStream());
    }
}
