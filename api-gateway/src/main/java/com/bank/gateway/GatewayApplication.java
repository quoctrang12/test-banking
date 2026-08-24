package com.bank.gateway;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;

import jakarta.annotation.PostConstruct;
import java.util.Objects;
import java.util.TimeZone;

@Slf4j
@EnableDiscoveryClient
@SpringBootApplication
public class GatewayApplication {

    @Autowired
    private Environment env;

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }

    @PostConstruct
    public void setUp() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @EventListener(ApplicationReadyEvent.class)
    public void afterStartup() {
        log.info(">>> -------------------------------");
        log.info(">>> {} is running", Objects.requireNonNull(env.getProperty("spring.application.name")).toUpperCase());
        log.info(">>> Port    : {}", env.getProperty("server.port"));
        log.info(">>> Eureka  : {}", env.getProperty("eureka.client.service-url.defaultZone"));
        log.info(">>> -------------------------------");
    }
}
