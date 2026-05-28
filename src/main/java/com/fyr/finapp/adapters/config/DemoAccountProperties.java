package com.fyr.finapp.adapters.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "demo-account")
public class DemoAccountProperties {
    private boolean enabled = true;
    private String email = "demo@finapp.com";
    private boolean seedEnabled = false;
    private String password;
    private boolean resetEnabled = true;
    private long resetIntervalMs = 3_600_000;
}
