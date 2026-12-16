package com.ejemplo.msgateway.security;

import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.security.Principal;

@Configuration
public class IdentidadGateway {
    @Bean
    GlobalFilter identidadVerificada() {
        return (exchange, chain) -> exchange.getPrincipal().map(Principal::getName)
            .defaultIfEmpty("")
            .flatMap(nombre -> chain.filter(exchange.mutate().request(request -> request.headers(headers -> {
                headers.remove("X-Festa-Usuario");
                if (!nombre.isBlank()) headers.set("X-Festa-Usuario", nombre);
            })).build()));
    }
}
