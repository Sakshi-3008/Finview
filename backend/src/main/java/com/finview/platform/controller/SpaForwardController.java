package com.finview.platform.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Forwards React SPA client-side routes to index.html so browser reloads work under single-server hosting.
 */
@Controller
public class SpaForwardController {

    @GetMapping({
            "/login",
            "/dashboard",
            "/intelligence",
            "/intelligence/**",
            "/decision",
            "/decision/**",
            "/monitoring",
            "/monitoring/**",
            "/system",
            "/system/**"
    })
    public String forwardSpaRoutes() {
        return "forward:/index.html";
    }
}

