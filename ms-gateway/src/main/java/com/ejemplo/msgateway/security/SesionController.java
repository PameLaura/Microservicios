package com.ejemplo.msgateway.security;

import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SesionController {
    @GetMapping("/sesion")
    public Map<String,String> sesion(Authentication auth) {
        boolean admin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return Map.of("usuario", auth.getName(), "rol", admin ? "ADMIN" : "CLIENTE");
    }
}
