package com.sic.core.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Public health-check REST controller used by the HolyC client and container probes.
 *
 * @brief Health-check controller exposing /ping and /v0/ping.
 */
@RestController
public class PingController {

    /**
     * Returns a static JSON health status payload without requiring authentication.
     *
     * @brief Handle GET /ping and GET /v0/ping.
     * @return Map containing status and confirmation message.
     */
    @GetMapping({"/v0/ping", "/ping"})
    public Map<String, String> ping() {
        return Map.of(
                "status", "ok",
                "message", "The backend is working correctly!"
        );
    }
}
