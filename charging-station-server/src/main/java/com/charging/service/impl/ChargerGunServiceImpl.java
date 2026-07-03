package com.charging.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.charging.entity.ChargerGun;
import com.charging.mapper.ChargerGunMapper;
import com.charging.service.ChargerGunService;
import org.springframework.stereotype.Service;

@Service
public class ChargerGunServiceImpl extends ServiceImpl<ChargerGunMapper, ChargerGun> implements ChargerGunService {
}
