package com.sangam.config;

import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.core.env.Environment;

/** Refuses to start when unsafe development adapters are enabled under the "prod" profile. */
public class DevAdapterGuard implements ApplicationListener<ApplicationEnvironmentPreparedEvent> {
    @Override
    public void onApplicationEvent(ApplicationEnvironmentPreparedEvent event) {
        check(event.getEnvironment());
    }

    public static void check(Environment env) {
        boolean prod = env.acceptsProfiles(org.springframework.core.env.Profiles.of("prod"));
        boolean mockAuth = env.getProperty("sangam.dev.mock-auth-enabled", Boolean.class, false);
        boolean mockVerify = env.getProperty("sangam.dev.mock-verification-enabled", Boolean.class, false);
        if (prod && (mockAuth || mockVerify)) {
            throw new IllegalStateException("Unsafe development adapters are enabled in the prod profile; refusing to start.");
        }
    }
}
