package com.sic.core.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class PingController {
    @GetMapping({"/v0/ping", "/ping"})
    public Map<String, String> ping() {
        return Map.of(
          "status", "ok",
          "message", "The backend is working correctly!"
        );
    }
}
