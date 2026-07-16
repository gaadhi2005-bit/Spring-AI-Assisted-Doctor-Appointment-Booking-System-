package com.example.Firstproject.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/")
    public String home() { return "index"; }

    @GetMapping("/register")
    public String register() { return "register"; }

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/symptoms")
    public String symptoms() { return "symptoms"; }

    @GetMapping("/doctors")
    public String doctors() { return "doctors"; }

    @GetMapping("/dashboard")
    public String dashboard() { return "dashboard"; }

    @GetMapping("/doctor-setup")
    public String doctorSetup() { return "doctor-setup"; }
}
