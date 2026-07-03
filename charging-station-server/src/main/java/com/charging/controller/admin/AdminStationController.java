package com.charging.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.charging.common.result.R;
import com.charging.entity.Station;
import com.charging.service.StationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "管理端 - 充电站管理")
@RestController
@RequestMapping("/admin/station")
@RequiredArgsConstructor
public class AdminStationController {

    private final StationService stationService;

    @Operation(summary = "站点列表")
    @GetMapping("/list")
    public R<Page<Station>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword) {
        Page<Station> p = stationService.lambdaQuery()
                .like(keyword != null, Station::getName, keyword)
                .orderByDesc(Station::getCreateTime)
                .page(new Page<>(page, size));
        return R.ok(p);
    }

    @Operation(summary = "新增站点")
    @PostMapping
    public R<Void> save(@RequestBody Station station) {
        stationService.save(station);
        return R.ok();
    }

    @Operation(summary = "编辑站点")
    @PutMapping
    public R<Void> update(@RequestBody Station station) {
        stationService.updateById(station);
        return R.ok();
    }

    @Operation(summary = "删除站点")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        stationService.removeById(id);
        return R.ok();
    }
}
