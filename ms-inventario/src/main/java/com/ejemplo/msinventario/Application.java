package com.ejemplo.msinventario;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@org.springframework.cloud.openfeign.EnableFeignClients
@org.springframework.scheduling.annotation.EnableScheduling
@SpringBootApplication

public class Application {
    public static void main(String[] args) { SpringApplication.run(Application.class, args); }
}
