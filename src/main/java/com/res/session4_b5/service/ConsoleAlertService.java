package com.res.session4_b5.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ConsoleAlertService {
    private static final Logger logger = LoggerFactory.getLogger(ConsoleAlertService.class);

    public void sendAlert(String message) {
        if (message.contains("hỏng phanh")) {
            throw new RuntimeException("Lỗi giả lập thiết bị cảnh báo");
        }
        logger.info("CẢNH BÁO CONSOLE: {}", message);
    }
}
