package com.res.session4_b5.service;

import com.res.session4_b5.entity.IncidentReport;
import com.res.session4_b5.repository.IncidentReportRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
public class IncidentETLService {
    private static final Logger logger = LoggerFactory.getLogger(IncidentETLService.class);

    @Autowired
    private IncidentReportRepository incidentReportRepository;

    @Autowired
    private ConsoleAlertService consoleAlertService;

    @Transactional
    public void processIncident(String rawMessage) {
        IncidentReport incidentReport = parseMessage(rawMessage);
        IncidentReport savedIncident = incidentReportRepository.save(incidentReport);
        logger.info("Lưu sự cố vào cơ sở dữ liệu: {}", savedIncident.getOrderId());

        if (isUrgent(savedIncident)) {
            try {
                consoleAlertService.sendAlert("Đã báo cáo sự cố khẩn cấp: " + savedIncident.getDescription());
                savedIncident.setNotificationStatus("THÀNH CÔNG");
            } catch (Exception e) {
                logger.error("Không thể gửi thông báo cho sự cố: " + savedIncident.getId(), e);
                savedIncident.setNotificationStatus("THẤT BẠI");
            }
        } else {
            savedIncident.setNotificationStatus("KHÔNG YÊU CẦU");
        }
        incidentReportRepository.save(savedIncident);
        logger.info("Cập nhật sự cố trong cơ sở dữ liệu: {}", savedIncident.getOrderId());
    }

    private IncidentReport parseMessage(String rawMessage) {
        List<String> parts = Arrays.asList(rawMessage.split(","));
        return new IncidentReport(parts.get(0), parts.get(1), parts.get(2), parts.get(3), parts.get(4), "ĐANG XỬ LÝ");
    }

    private boolean isUrgent(IncidentReport incidentReport) {
        return "CAO".equalsIgnoreCase(incidentReport.getUrgency()) || "NGHIÊM TRỌNG".equalsIgnoreCase(incidentReport.getUrgency());
    }
}
