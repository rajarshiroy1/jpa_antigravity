package com.security.demo.controller;

import com.security.demo.service.DemoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/secured")
public class MethodSecurityController {

    @Autowired
    private DemoService demoService;

    @GetMapping("/admin-report")
    public Map<String, String> getAdminReport() {
        return Map.of("report", demoService.getAdminReport());
    }

    @GetMapping("/updates")
    public Map<String, String> getUpdates() {
        return Map.of("updates", demoService.getGeneralUpdates());
    }

    @GetMapping("/personal/{name}")
    public Map<String, String> getPersonal(@PathVariable("name") String name) {
        return Map.of("personal_message", demoService.getPersonalMessage(name));
    }
}
