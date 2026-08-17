package com.res.session4_b5.controller;

import com.res.session4_b5.service.IncidentETLService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    @Autowired
    private IncidentETLService incidentETLService;

    @PostMapping("/process")
    public String processIncident(@RequestBody String rawMessage) {
        incidentETLService.processIncident(rawMessage);
        return "Bắt đầu xử lý sự cố.";
    }
}
