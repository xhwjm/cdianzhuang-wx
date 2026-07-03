package com.charging.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.charging.entity.AiChatLog;
import com.charging.mapper.AiChatLogMapper;
import com.charging.service.AiChatLogService;
import org.springframework.stereotype.Service;

@Service
public class AiChatLogServiceImpl extends ServiceImpl<AiChatLogMapper, AiChatLog> implements AiChatLogService {
}
