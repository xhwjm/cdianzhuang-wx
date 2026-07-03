package com.charging.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class StationServiceTest {

    @Autowired
    private StationService stationService;

    @Test
    void testGetStationById() {
        var station = stationService.getById(1L);
        assertNotNull(station);
        assertNotNull(station.getName());
    }

    @Test
    void testFindNearbyStations() {
        var stations = stationService.lambdaQuery().list();
        assertNotNull(stations);
    }
}
