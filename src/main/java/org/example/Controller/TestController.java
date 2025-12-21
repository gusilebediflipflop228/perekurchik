package org.example.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/test")
public class TestController {

    @GetMapping("/public")
    public String publicEndpoint() {
        return "PUBLIC ENDPOINT WORKING!";
    }

    @GetMapping("/secure")
    public String secureEndpoint() {
        return "SECURE ENDPOINT WORKING! (но сейчас всё публичное)";
    }
}