package com.fyr.finapp.adapters.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DemoAccountResetScheduler {
    private static final Logger log = LoggerFactory.getLogger(DemoAccountResetScheduler.class);

    private final DemoAccountProperties properties;
    private final DemoAccountSeeder seeder;

    public DemoAccountResetScheduler(DemoAccountProperties properties, DemoAccountSeeder seeder) {
        this.properties = properties;
        this.seeder = seeder;
    }

    @Scheduled(fixedDelayString = "${demo-account.reset-interval-ms}", initialDelayString = "${demo-account.reset-interval-ms}")
    public void resetDemoAccount() {
        if (!properties.isResetEnabled() || !seeder.canSeed()) {
            return;
        }

        log.info("Resetting demo account data for email={}", properties.getEmail());
        seeder.reset();
    }
}
