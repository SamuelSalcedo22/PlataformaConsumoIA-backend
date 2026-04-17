package com.proxyai.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class ProxyAiBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProxyAiBackendApplication.class, args);
    }
}
