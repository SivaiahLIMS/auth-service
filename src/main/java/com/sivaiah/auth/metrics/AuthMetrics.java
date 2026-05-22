package com.sivaiah.auth.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

@Component
@RequiredArgsConstructor
public class AuthMetrics {

    private final MeterRegistry registry;

    private Counter loginSuccess;
    private Counter loginFailure;
    private Counter logoutCounter;
    private Counter tokenRefresh;
    private Counter tokenBlacklisted;
    private Counter accountLocked;
    private Timer loginDuration;
    private Timer tokenGenerationDuration;
    private final AtomicInteger activeSessions = new AtomicInteger(0);

    @PostConstruct
    public void init() {
        loginSuccess         = registry.counter("lims.auth.login.success");
        loginFailure         = registry.counter("lims.auth.login.failure");
        logoutCounter        = registry.counter("lims.auth.logout");
        tokenRefresh         = registry.counter("lims.auth.token.refresh");
        tokenBlacklisted     = registry.counter("lims.auth.token.blacklisted");
        accountLocked        = registry.counter("lims.auth.account.locked");

        loginDuration = Timer.builder("lims.auth.login.duration")
                .publishPercentiles(0.5, 0.95, 0.99)
                .register(registry);

        tokenGenerationDuration = Timer.builder("lims.auth.token.generation.duration")
                .publishPercentiles(0.5, 0.95, 0.99)
                .register(registry);

        registry.gauge("lims.auth.active.sessions", activeSessions, AtomicInteger::get);
    }

    public void recordLoginSuccess(String tenantCode) {
        loginSuccess.increment();
        registry.counter("lims.auth.login.success", "tenant", tenantCode).increment();
        activeSessions.incrementAndGet();
    }

    public void recordLoginFailure(String tenantCode) {
        loginFailure.increment();
        registry.counter("lims.auth.login.failure", "tenant", tenantCode).increment();
    }

    public void recordLogout() {
        logoutCounter.increment();
        activeSessions.decrementAndGet();
    }

    public void recordTokenRefresh() { tokenRefresh.increment(); }
    public void recordTokenBlacklisted() { tokenBlacklisted.increment(); }
    public void recordAccountLocked() { accountLocked.increment(); }

    public Timer.Sample startLoginTimer() { return Timer.start(registry); }
    public void stopLoginTimer(Timer.Sample sample) { sample.stop(loginDuration); }

    public Timer.Sample startTokenGenerationTimer() { return Timer.start(registry); }
    public void stopTokenGenerationTimer(Timer.Sample sample) { sample.stop(tokenGenerationDuration); }
}
