package com.bank.common.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.jwt")
public class JwtProperties {

    private String secret;

    private long accessTtlMinutes = 60;

    private long refreshTtlDays = 7;

    @NestedConfigurationProperty
    private Denylist denylist = new Denylist();

    @Getter
    @Setter
    public static class Denylist {

        private boolean enabled = true;

        private boolean failOpen = false;

        private String keyPrefix = "cb:auth:denylist:";
    }
}
