package com.bank.discovery;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;

import jakarta.annotation.PostConstruct;
import java.util.Objects;
import java.util.TimeZone;

@Slf4j
@EnableEurekaServer
@SpringBootApplication
public class DiscoveryApplication {

    @Autowired
    private Environment env;

    public static void main(String[] args) {
        SpringApplication.run(DiscoveryApplication.class, args);
    }

    @PostConstruct
    public void setUp() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @EventListener(ApplicationReadyEvent.class)
    public void afterStartup() {
        String port = env.getProperty("server.port");
        log.info(">>> -------------------------------");
        log.info(">>> {} is running", Objects.requireNonNull(env.getProperty("spring.application.name")).toUpperCase());
        log.info(">>> Port      : {}", port);
        log.info(">>> Eureka UI : http://localhost:{}", port);
        log.info(">>> -------------------------------");
    }
}
